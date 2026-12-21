package com.loan.dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.loan.model.LoanApplication;
import com.loan.model.LoanStatus;
import com.loan.util.DBUtil;

public class LoanApplicationDAO {



	public void insert(Connection con, LoanApplication a) throws SQLException {
		String sql = "INSERT INTO loan_application (application_number, customer_id, product, "
				+ "branch_code, branch_name, requested_amount, tenure_months, monthly_income, "
				+ "existing_monthly_obligations, status, created_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
		try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, "TMP-" + System.nanoTime()); // placeholder, replaced below
			ps.setInt(2, a.getCustomerId());
			ps.setString(3, a.getProduct());
			ps.setString(4, a.getBranchCode());
			ps.setString(5, a.getBranchName());
			ps.setBigDecimal(6, a.getRequestedAmount());
			ps.setInt(7, a.getTenureMonths());
			ps.setBigDecimal(8, a.getMonthlyIncome());
			ps.setBigDecimal(9, a.getExistingObligations());
			ps.setString(10, a.getStatus().name());
			ps.setTimestamp(11, Timestamp.valueOf(a.getCreatedAt()));
			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (!rs.next())
					throw new SQLException("No application id generated");
				int id = rs.getInt(1);
				String number = String.format("APP%s%05d", a.getCreatedAt().toLocalDate().toString().replace("-", ""),
						id);
				try (PreparedStatement ps2 = con.prepareStatement(
						"UPDATE loan_application SET application_number = ? WHERE application_id = ?")) {
					ps2.setString(1, number);
					ps2.setInt(2, id);
					ps2.executeUpdate();
				}
				a.setApplicationId(id);
				a.setApplicationNumber(number);
			}
		}
	}


	public int updateDraft(Connection con, LoanApplication a) throws SQLException {
		String sql = "UPDATE loan_application SET requested_amount=?, tenure_months=?, "
				+ "monthly_income=?, existing_monthly_obligations=? " + "WHERE application_id=? AND status='DRAFT'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setBigDecimal(1, a.getRequestedAmount());
			ps.setInt(2, a.getTenureMonths());
			ps.setBigDecimal(3, a.getMonthlyIncome());
			ps.setBigDecimal(4, a.getExistingObligations());
			ps.setInt(5, a.getApplicationId());
			return ps.executeUpdate();
		}
	}


	public int updateAssessment(Connection con, LoanApplication a) throws SQLException {
		String sql = "UPDATE loan_application SET annual_interest_rate=?, proposed_emi=?, "
				+ "foir_percentage=?, eligible=?, eligibility_reasons=?, status=?, "
				+ "submitted_at=?, decided_at=?, decision_reason=? " + "WHERE application_id=? AND status='DRAFT'";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setBigDecimal(1, a.getAnnualInterestRate());
			ps.setBigDecimal(2, a.getProposedEmi());
			ps.setBigDecimal(3, a.getFoirPercentage());
			ps.setBoolean(4, a.getEligible());
			ps.setString(5, a.getEligibilityReasons());
			ps.setString(6, a.getStatus().name());
			ps.setTimestamp(7, Timestamp.valueOf(a.getSubmittedAt()));
			ps.setTimestamp(8, a.getDecidedAt() == null ? null : Timestamp.valueOf(a.getDecidedAt()));
			ps.setString(9, a.getDecisionReason());
			ps.setInt(10, a.getApplicationId());
			return ps.executeUpdate();
		}
	}


	public LoanApplication findById(Connection con, int id, boolean lock) throws SQLException {
		String sql = "SELECT * FROM loan_application WHERE application_id = ?" + (lock ? " FOR UPDATE" : "");
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}

	public LoanApplication findById(int id) throws SQLException {
		try (Connection con = DBUtil.getConnection()) {
			return findById(con, id, false);
		}
	}

	public List<LoanApplication> findByCustomer(int customerId) throws SQLException {
		String sql = "SELECT * FROM loan_application WHERE customer_id = ? ORDER BY application_id";
		List<LoanApplication> list = new ArrayList<>();
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, customerId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					list.add(map(rs));
			}
		}
		return list;
	}


	public int countActive(Connection con, int customerId, String product) throws SQLException {
		String sql = "SELECT COUNT(*) FROM loan_application WHERE customer_id=? AND product=? "
				+ "AND status IN ('DRAFT','UNDER_REVIEW','APPROVED')";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, customerId);
			ps.setString(2, product);
			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				return rs.getInt(1);
			}
		}
	}


	public int updateDecision(Connection con, int id, LoanStatus from, LoanStatus to, LocalDateTime at, String reviewer,
			String reason) throws SQLException {
		String sql = "UPDATE loan_application SET status=?, decided_at=?, reviewer_code=?, "
				+ "decision_reason=? WHERE application_id=? AND status=?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, to.name());
			ps.setTimestamp(2, Timestamp.valueOf(at));
			ps.setString(3, reviewer);
			ps.setString(4, reason);
			ps.setInt(5, id);
			ps.setString(6, from.name());
			return ps.executeUpdate();
		}
	}


	public int updateStatus(Connection con, int id, LoanStatus from, LoanStatus to) throws SQLException {
		String sql = "UPDATE loan_application SET status=? WHERE application_id=? AND status=?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, to.name());
			ps.setInt(2, id);
			ps.setString(3, from.name());
			return ps.executeUpdate();
		}
	}

	public List<LoanApplication> findByStatus(LoanStatus status) throws SQLException {
		String sql = "SELECT * FROM loan_application WHERE status = ? ORDER BY application_id";
		List<LoanApplication> list = new ArrayList<>();
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, status.name());
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					list.add(map(rs));
			}
		}
		return list;
	}


	private LoanApplication map(ResultSet rs) throws SQLException {
		LoanApplication a = new LoanApplication();
		a.setApplicationId(rs.getInt("application_id"));
		a.setApplicationNumber(rs.getString("application_number"));
		a.setCustomerId(rs.getInt("customer_id"));
		a.setProduct(rs.getString("product"));
		a.setBranchCode(rs.getString("branch_code"));
		a.setBranchName(rs.getString("branch_name"));
		a.setRequestedAmount(rs.getBigDecimal("requested_amount"));
		a.setTenureMonths(rs.getInt("tenure_months"));
		a.setMonthlyIncome(rs.getBigDecimal("monthly_income"));
		a.setExistingObligations(rs.getBigDecimal("existing_monthly_obligations"));
		a.setAnnualInterestRate(rs.getBigDecimal("annual_interest_rate"));
		a.setProposedEmi(rs.getBigDecimal("proposed_emi"));
		a.setFoirPercentage(rs.getBigDecimal("foir_percentage"));
		boolean el = rs.getBoolean("eligible");
		a.setEligible(rs.wasNull() ? null : el); // wasNull() detects a SQL NULL
		a.setEligibilityReasons(rs.getString("eligibility_reasons"));
		a.setStatus(LoanStatus.valueOf(rs.getString("status")));
		a.setCreatedAt(toLdt(rs.getTimestamp("created_at")));
		a.setSubmittedAt(toLdt(rs.getTimestamp("submitted_at")));
		a.setDecidedAt(toLdt(rs.getTimestamp("decided_at")));
		a.setReviewerCode(rs.getString("reviewer_code"));
		a.setDecisionReason(rs.getString("decision_reason"));
		return a;
	}

	private LocalDateTime toLdt(Timestamp t) {
		return t == null ? null : t.toLocalDateTime();
	}
}
