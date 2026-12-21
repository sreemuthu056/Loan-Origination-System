package com.loan.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.loan.dao.CustomerDAO;
import com.loan.dao.DisbursementDAO;
import com.loan.dao.HistoryDAO;
import com.loan.dao.LoanApplicationDAO;
import com.loan.dao.ProductConfigDAO;
import com.loan.model.Customer;
import com.loan.model.Disbursement;
import com.loan.model.LoanApplication;
import com.loan.model.LoanStatus;
import com.loan.model.ProductConfig;
import com.loan.util.DBUtil;
import com.loan.util.FormatUtil;
import com.loan.util.ValidationUtil;

public class LoanService {

	private static final BigDecimal MAX_FOIR = new BigDecimal("50");

	private final LoanApplicationDAO appDao = new LoanApplicationDAO();
	private final CustomerDAO customerDao = new CustomerDAO();
	private final ProductConfigDAO productDao = new ProductConfigDAO();
	private final HistoryDAO historyDao = new HistoryDAO();
    private final DisbursementDAO disbursementDao = new DisbursementDAO();
    private final DocumentService documentService = new DocumentService();
   
    private static boolean simulateFailure = false;
    public static void setSimulateFailure(boolean v) { simulateFailure = v; }
    public static boolean isSimulateFailure() { return simulateFailure; }

	
	public LoanApplication createDraft(int customerId, String product, BigDecimal amount, int tenure, BigDecimal income,
			BigDecimal obligations, String branchCode, String branchName, String userCode) throws SQLException {

		product = product.trim().toUpperCase();
		checkBasicInputs(amount, tenure, income, obligations);

		if (customerDao.findById(customerId) == null)
			throw new IllegalArgumentException("Customer " + customerId + " not found");
		if (productDao.findByName(product) == null)
			throw new IllegalArgumentException("Unknown product: " + product + " (use PERSONAL or EDUCATION)");

		LoanApplication a = new LoanApplication();
		a.setCustomerId(customerId);
		a.setProduct(product);
		a.setBranchCode(branchCode);
		a.setBranchName(branchName);
		a.setRequestedAmount(amount);
		a.setTenureMonths(tenure);
		a.setMonthlyIncome(income);
		a.setExistingObligations(obligations);
		a.setStatus(LoanStatus.DRAFT);
		a.setCreatedAt(ValidationUtil.businessNow());

		try (Connection con = DBUtil.getConnection()) {
			con.setAutoCommit(false);
			try {
				
				if (appDao.countActive(con, customerId, product) > 0)
					throw new IllegalStateException("Customer already has an active " + product
							+ " application (DRAFT / UNDER_REVIEW / APPROVED)");

				appDao.insert(con, a);
				historyDao.insert(con, a.getApplicationId(), "CREATE_DRAFT", null, "DRAFT", userCode, "Draft created",
						a.getCreatedAt());
				con.commit();
			} catch (SQLException | RuntimeException e) {
				con.rollback();
				throw e;
			}
		}
		return a;
	}


	public void editDraft(int applicationId, BigDecimal amount, int tenure, BigDecimal income, BigDecimal obligations,
			String userCode) throws SQLException {

		checkBasicInputs(amount, tenure, income, obligations);

		try (Connection con = DBUtil.getConnection()) {
			con.setAutoCommit(false);
			try {
				LoanApplication a = appDao.findById(con, applicationId, true);
				if (a == null)
					throw new IllegalArgumentException("Application not found");
				if (a.getStatus() != LoanStatus.DRAFT)
					throw new IllegalStateException(
							"Only DRAFT applications can be edited (this one is " + a.getStatus() + ")");

				a.setRequestedAmount(amount);
				a.setTenureMonths(tenure);
				a.setMonthlyIncome(income);
				a.setExistingObligations(obligations);
				if (appDao.updateDraft(con, a) != 1)
					throw new IllegalStateException("Update failed");

				historyDao.insert(con, applicationId, "EDIT_DRAFT", "DRAFT", "DRAFT", userCode, "Draft edited",
						ValidationUtil.businessNow());
				con.commit();
			} catch (SQLException | RuntimeException e) {
				con.rollback();
				throw e;
			}
		}
	}


	public LoanApplication submit(int applicationId, String userCode) throws SQLException {
		try (Connection con = DBUtil.getConnection()) {
			con.setAutoCommit(false);
			try {
				LoanApplication a = appDao.findById(con, applicationId, true); // lock the row
				if (a == null)
					throw new IllegalArgumentException("Application not found");
				if (!a.getStatus().canMoveTo(LoanStatus.UNDER_REVIEW))
					throw new IllegalStateException("Cannot submit: application is " + a.getStatus());

				ProductConfig cfg = productDao.findByName(a.getProduct());
				Customer c = customerDao.findById(a.getCustomerId());
				List<String> failed = new ArrayList<>();

				
				LocalDate dob = c.getDateOfBirth();
				if (ValidationUtil.isFutureDob(dob)) {
					failed.add("Date of birth is in the future");
				} else if (!ValidationUtil.isAgeEligible(dob)) {
					failed.add("Age must be 21 to 60 completed years (is " + ValidationUtil.calculateAge(dob) + ")");
				}
				if (!ValidationUtil.isValidMobile(c.getMobile()))
					failed.add("Mobile must be exactly 10 digits");

				
				BigDecimal amt = a.getRequestedAmount();
				if (amt.compareTo(cfg.getMinAmount()) < 0 || amt.compareTo(cfg.getMaxAmount()) > 0)
					failed.add("Amount must be between " + FormatUtil.inr(cfg.getMinAmount()) + " and "
							+ FormatUtil.inr(cfg.getMaxAmount()));
				if (a.getTenureMonths() < cfg.getMinTenure() || a.getTenureMonths() > cfg.getMaxTenure())
					failed.add(
							"Tenure must be between " + cfg.getMinTenure() + " and " + cfg.getMaxTenure() + " months");
				if (a.getMonthlyIncome().compareTo(cfg.getMinIncome()) < 0)
					failed.add("Monthly income must be at least " + FormatUtil.inr(cfg.getMinIncome()));

				
				BigDecimal emi = EmiCalculator.calculateEmi(amt, cfg.getAnnualRate(), a.getTenureMonths());
				BigDecimal foir = EmiCalculator.calculateFoir(a.getExistingObligations(), emi, a.getMonthlyIncome());
				if (foir.compareTo(MAX_FOIR) > 0)
					failed.add("FOIR " + foir + "% exceeds the " + MAX_FOIR + "% limit");

				
				boolean eligible = failed.isEmpty();
				LoanStatus newStatus = eligible ? LoanStatus.UNDER_REVIEW : LoanStatus.REJECTED;
				LocalDateTime now = ValidationUtil.businessNow();

				a.setAnnualInterestRate(cfg.getAnnualRate());
				a.setProposedEmi(emi);
				a.setFoirPercentage(foir);
				a.setEligible(eligible);
				a.setEligibilityReasons(eligible ? "All rules passed" : String.join("; ", failed));
				a.setStatus(newStatus);
				a.setSubmittedAt(now);
				if (!eligible) {
					a.setDecidedAt(now);
					a.setDecisionReason(String.join("; ", failed));
				}

				if (appDao.updateAssessment(con, a) != 1)
					throw new IllegalStateException("Submission failed: application is no longer DRAFT");

				historyDao.insert(con, a.getApplicationId(), "SUBMIT", "DRAFT", newStatus.name(), userCode,
						a.getEligibilityReasons(), now);

				con.commit(); 
				return a;
			} catch (SQLException | RuntimeException e) {
				con.rollback(); 
				throw e;
			}
		}
	}


	public LoanApplication get(int id) throws SQLException {
		return appDao.findById(id);
	}

	public List<LoanApplication> byCustomer(int customerId) throws SQLException {
		return appDao.findByCustomer(customerId);
	}

	public List<String> history(int id) throws SQLException {
		return historyDao.findByApplication(id);
	}


	private void checkBasicInputs(BigDecimal amount, int tenure, BigDecimal income, BigDecimal obligations) {
		if (amount == null || amount.signum() <= 0)
			throw new IllegalArgumentException("Loan amount must be positive");
		if (tenure <= 0)
			throw new IllegalArgumentException("Tenure must be a positive whole number of months");
		if (income == null || income.signum() <= 0)
			throw new IllegalArgumentException("Monthly income must be positive");
		if (obligations == null || obligations.signum() < 0)
			throw new IllegalArgumentException("Obligations cannot be negative");
	}

    public List<LoanApplication> pendingReviews() throws SQLException {
        return appDao.findByStatus(LoanStatus.UNDER_REVIEW);
    }

 
  
    public String approve(int applicationId, String reviewerCode) throws Exception {
        requireText(reviewerCode, "Reviewer code is required");
        LoanApplication a = decide(applicationId, LoanStatus.APPROVED, reviewerCode,
                "Credit approved", "APPROVE");
        Customer c = customerDao.findById(a.getCustomerId());
       
        return documentService.generateApplicationForm(a, c);
    }

 
    public void reject(int applicationId, String reviewerCode, String reason) throws SQLException {
        requireText(reviewerCode, "Reviewer code is required");
        requireText(reason, "Rejection reason is required");
        decide(applicationId, LoanStatus.REJECTED, reviewerCode, reason.trim(), "REJECT");
    }

    
    private LoanApplication decide(int id, LoanStatus target, String reviewer,
                                   String reason, String action) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                LoanApplication a = appDao.findById(con, id, true);
                if (a == null) throw new IllegalArgumentException("Application not found");

                LoanStatus old = a.getStatus();
                if (!old.canMoveTo(target))
                    throw new IllegalStateException("Invalid transition: " + old + " -> " + target);

                LocalDateTime now = ValidationUtil.businessNow();
                if (appDao.updateDecision(con, id, old, target, now, reviewer, reason) != 1)
                    throw new IllegalStateException("Decision failed: status changed by someone else");

                historyDao.insert(con, id, action, old.name(), target.name(), reviewer, reason, now);
                con.commit();

                a.setStatus(target);
                a.setDecidedAt(now);
                a.setReviewerCode(reviewer);
                a.setDecisionReason(reason);
                return a;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    
    public Disbursement disburse(int applicationId, String reference, String userCode) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                LoanApplication a = appDao.findById(con, applicationId, true);
                if (a == null) throw new IllegalArgumentException("Application not found");

              
                Disbursement existing = disbursementDao.findByApplication(con, applicationId);
                if (existing != null)
                    throw new IllegalStateException("Already disbursed. Reference "
                            + existing.getReference() + ", amount " + FormatUtil.inr(existing.getAmount())
                            + ", on " + existing.getDisbursedAt());

                if (a.getStatus() != LoanStatus.APPROVED)
                    throw new IllegalStateException("Only APPROVED applications can be disbursed (this one is "
                            + a.getStatus() + ")");

                if (reference == null || reference.trim().isEmpty()) {
                    reference = "DSB" + ValidationUtil.getBusinessDate().toString().replace("-", "")
                            + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                }
                reference = reference.trim();

                LocalDateTime now = ValidationUtil.businessNow();
                BigDecimal amount = a.getRequestedAmount();     

                try {
                    disbursementDao.insert(con, applicationId, reference, amount, now);
                } catch (java.sql.SQLIntegrityConstraintViolationException e) {
                    throw new IllegalArgumentException("Disbursement reference '" + reference
                            + "' is already used");
                }

                
                if (simulateFailure)
                    throw new RuntimeException("Simulated failure after disbursement insert");

                if (appDao.updateStatus(con, applicationId, LoanStatus.APPROVED, LoanStatus.DISBURSED) != 1)
                    throw new IllegalStateException("Status update failed");

                historyDao.insert(con, applicationId, "DISBURSE", "APPROVED", "DISBURSED",
                        userCode, "Reference " + reference, now);

                con.commit();

                Disbursement d = new Disbursement();
                d.setApplicationId(applicationId);
                d.setReference(reference);
                d.setAmount(amount);
                d.setDisbursedAt(now);
                return d;
            } catch (SQLException | RuntimeException e) {
                con.rollback();   
                throw e;
            }
        }
    }

    public Disbursement getDisbursement(int applicationId) throws SQLException {
        return disbursementDao.findByApplication(applicationId);
    }

    private void requireText(String s, String message) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(message);
    }
}