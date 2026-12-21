package com.loan.console;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.loan.model.Customer;
import com.loan.model.LoanApplication;
import com.loan.service.CustomerService;
import com.loan.service.LoanService;
import com.loan.service.ReportService;
import com.loan.util.FormatUtil;
import com.loan.util.ValidationUtil;
import com.loan.utility.CoreDataPush;
import com.loan.utility.OverdueReviewUtility;

public class MainMenu {
	private static final Scanner sc = new Scanner(System.in);
	private static final CustomerService customerService = new CustomerService();
	private static final LoanService loanService = new LoanService();
	private static final String USER_CODE = "USER01";
	private static final ReportService reportService = new ReportService();
	private static final OverdueReviewUtility overdueUtility = new OverdueReviewUtility();
	private static final CoreDataPush corePush = new CoreDataPush();

	public static void main(String[] args) {
		while (true) {
			System.out.println(
					"\n=== LOAN ORIGINATION SYSTEM ===  (business date: " + ValidationUtil.getBusinessDate() + ")");
			System.out.println("1. Register customer");
			System.out.println("2. Search customer");
			System.out.println("3. Create DRAFT application");
			System.out.println("4. Edit DRAFT application");
			System.out.println("5. Submit application");
			System.out.println("6. View application + history");
			System.out.println("7. List a customer's applications");
			System.out.println("8. List pending reviews");
			System.out.println("9. Approve application (credit approval)");
			System.out.println("10. Reject application");
			System.out.println("11. Disburse application");
			System.out.println("12. Toggle simulated failure (testing)");
			System.out.println("13. Reports");
			System.out.println("14. Start overdue-review scheduler");
			System.out.println("15. Run overdue-review utility now");
			System.out.println("16. Stop overdue-review scheduler");
			System.out.println("17. Start CoreDataPush (continuous)");
			System.out.println("18. Run CoreDataPush now");
			System.out.println("19. Stop CoreDataPush");
			System.out.println("20. Change business date");
			System.out.println("0. Exit");

			System.out.print("Choice: ");
			String choice = sc.nextLine().trim();

			try {
				switch (choice) {
				case "1":
					registerCustomer();
					break;
				case "2":
					searchCustomer();
					break;
				case "3":
					createDraft();
					break;
				case "4":
					editDraft();
					break;
				case "5":
					submit();
					break;
				case "6":
					view();
					break;
				case "7":
					listByCustomer();
					break;
				case "8":
					pending();
					break;
				case "9":
					approve();
					break;
				case "10":
					reject();
					break;
				case "11":
					disburse();
					break;
				case "12":
					toggleFailure();
					break;
				case "13":
					reports();
					break;
				case "14":
					startScheduler();
					break;
				case "15":
					System.out.println(overdueUtility.runNow());
					break;
				case "16":
					overdueUtility.stop();
					System.out.println("Scheduler stopped.");
					break;
				case "17":
					corePush.start(10);
					System.out.println("CoreDataPush started (checks every 10 seconds).");
					break;
				case "18":
					System.out.println(corePush.runOnce());
					break;
				case "19":
					corePush.stop();
					System.out.println("CoreDataPush stopped.");
					break;
				case "20":
					changeBusinessDate();
					break;
				case "0":
					System.out.println("Bye");
					return;
				default:
					System.out.println("Invalid choice");
				}
			} catch (Exception e) {
				System.out.println("Error: " + e.getMessage());
			}
		}
	}


	private static int readInt(String prompt) {
		System.out.print(prompt);
		return Integer.parseInt(sc.nextLine().trim());
	}

	private static BigDecimal readMoney(String prompt) {
		System.out.print(prompt);
		String raw = sc.nextLine().trim().replace(",", ""); // allow 1,00,000
		return new BigDecimal(raw);
	}

	private static String readText(String prompt) {
		System.out.print(prompt);
		return sc.nextLine();
	}


	private static void registerCustomer() throws Exception {
		String name = readText("Name: ");
		LocalDate dob = LocalDate.parse(readText("DOB (yyyy-mm-dd): "));
		String mobile = readText("Mobile: ");
		String addr = readText("Address: ");
		String kyc = readText("KYC details: ");
		int id = customerService.register(new Customer(name, dob, mobile, addr, kyc));
		System.out.println("Customer created with ID " + id);
	}

	private static void searchCustomer() throws Exception {
		List<Customer> list = customerService.search(readText("Enter name or mobile: ").trim());
		if (list.isEmpty())
			System.out.println("No customers found");
		else
			list.forEach(System.out::println);
	}


	private static void createDraft() throws Exception {
		int custId = readInt("Customer ID: ");
		String product = readText("Product (PERSONAL / EDUCATION): ");
		BigDecimal amount = readMoney("Requested amount: ");
		int tenure = readInt("Tenure (months): ");
		BigDecimal income = readMoney("Monthly net income: ");
		BigDecimal obligations = readMoney("Existing monthly obligations: ");
		String branchCode = readText("Branch code: ");
		String branchName = readText("Branch name: ");

		LoanApplication a = loanService.createDraft(custId, product, amount, tenure, income, obligations, branchCode,
				branchName, USER_CODE);
		System.out.println("Draft created: " + a.getApplicationNumber() + " (id " + a.getApplicationId() + ")");
	}

	private static void editDraft() throws Exception {
		int id = readInt("Application ID: ");
		BigDecimal amount = readMoney("New requested amount: ");
		int tenure = readInt("New tenure (months): ");
		BigDecimal income = readMoney("New monthly net income: ");
		BigDecimal obligations = readMoney("New existing obligations: ");
		loanService.editDraft(id, amount, tenure, income, obligations, USER_CODE);
		System.out.println("Draft updated.");
	}

	private static void submit() throws Exception {
		LoanApplication a = loanService.submit(readInt("Application ID: "), USER_CODE);
		System.out.println("Result status : " + a.getStatus());
		System.out.println("EMI           : " + FormatUtil.inr(a.getProposedEmi()));
		System.out.println("FOIR          : " + a.getFoirPercentage() + "%");
		System.out.println("Assessment    : " + a.getEligibilityReasons());
	}

	private static void view() throws Exception {
		int id = readInt("Application ID: ");
		LoanApplication a = loanService.get(id);
		if (a == null) {
			System.out.println("Not found");
			return;
		}
		show(a);
		System.out.println("--- History ---");
		loanService.history(id).forEach(System.out::println);
		com.loan.model.Disbursement d = loanService.getDisbursement(id);
		if (d != null) {
			System.out.println("--- Disbursement ---");
			System.out.println("Reference : " + d.getReference());
			System.out.println("Amount    : " + FormatUtil.inr(d.getAmount()));
			System.out.println("Date      : " + d.getDisbursedAt());
		}
	}

	private static void listByCustomer() throws Exception {
		List<LoanApplication> list = loanService.byCustomer(readInt("Customer ID: "));
		if (list.isEmpty())
			System.out.println("No applications");
		for (LoanApplication a : list)
			System.out.println(a.getApplicationId() + " | " + a.getApplicationNumber() + " | " + a.getProduct() + " | "
					+ FormatUtil.inr(a.getRequestedAmount()) + " | " + a.getStatus());
	}

	private static void show(LoanApplication a) {
		System.out.println("Application No : " + a.getApplicationNumber());
		System.out.println("Customer ID    : " + a.getCustomerId());
		System.out.println("Product        : " + a.getProduct());
		System.out.println("Amount         : " + FormatUtil.inr(a.getRequestedAmount()));
		System.out.println("Tenure         : " + a.getTenureMonths() + " months");
		System.out.println("Income         : " + FormatUtil.inr(a.getMonthlyIncome()));
		System.out.println("Obligations    : " + FormatUtil.inr(a.getExistingObligations()));
		System.out.println("Status         : " + a.getStatus());
		if (a.getProposedEmi() != null) {
			System.out.println("EMI            : " + FormatUtil.inr(a.getProposedEmi()));
			System.out.println("FOIR           : " + a.getFoirPercentage() + "%");
			System.out.println("Assessment     : " + a.getEligibilityReasons());
		}
	}

	private static void changeBusinessDate() {
		ValidationUtil.setBusinessDate(LocalDate.parse(readText("New business date (yyyy-mm-dd): ")));
		System.out.println("Business date is now " + ValidationUtil.getBusinessDate());
	}

	private static void pending() throws Exception {
		List<LoanApplication> list = loanService.pendingReviews();
		if (list.isEmpty())
			System.out.println("No applications awaiting review");
		for (LoanApplication a : list)
			System.out.println(a.getApplicationId() + " | " + a.getApplicationNumber() + " | " + a.getProduct() + " | "
					+ FormatUtil.inr(a.getRequestedAmount()) + " | EMI " + FormatUtil.inr(a.getProposedEmi())
					+ " | submitted " + a.getSubmittedAt());
	}

	private static void approve() throws Exception {
		int id = readInt("Application ID: ");
		String reviewer = readText("Reviewer code: ");
		String path = loanService.approve(id, reviewer);
		System.out.println("Application APPROVED.");
		System.out.println("Application Form generated: " + path);
	}

	private static void reject() throws Exception {
		int id = readInt("Application ID: ");
		String reviewer = readText("Reviewer code: ");
		String reason = readText("Rejection reason: ");
		loanService.reject(id, reviewer, reason);
		System.out.println("Application REJECTED.");
	}

	private static void disburse() throws Exception {
		int id = readInt("Application ID: ");
		String ref = readText("Reference (leave blank to auto-generate): ");
		com.loan.model.Disbursement d = loanService.disburse(id, ref, USER_CODE);
		LoanApplication a = loanService.get(id);
		com.loan.model.Customer c = customerService.findById(a.getCustomerId());
		System.out.println("===== DISBURSEMENT CONFIRMATION =====");
		System.out.println("Application No : " + a.getApplicationNumber());
		System.out.println("Customer       : " + (c == null ? a.getCustomerId() : c.getName()));
		System.out.println("Amount         : INR " + FormatUtil.inr(d.getAmount()));
		System.out.println("Reference      : " + d.getReference());
		System.out.println("Date           : " + d.getDisbursedAt());
	}

	private static void toggleFailure() {
		LoanService.setSimulateFailure(!LoanService.isSimulateFailure());
		System.out.println("Simulated failure is now " + (LoanService.isSimulateFailure() ? "ON" : "OFF"));
	}

	// Returns null when the user just presses Enter (meaning "no filter")
	private static String optional(String prompt) {
		String s = readText(prompt).trim();
		return s.isEmpty() ? null : s.toUpperCase();
	}

	private static void reports() throws Exception {
		System.out.println("\n--- REPORTS ---");
		System.out.println("1. Application register (filter by product / status)");
		System.out.println("2. Product pipeline (by product+status, then branch+product)");
		System.out.println("3. Disbursement: daily");
		System.out.println("4. Disbursement: monthly");
		System.out.println("5. Disbursement: quarterly");
		System.out.println("6. Disbursement: branch wise");
		System.out.println("7. Overdue reviews");
		System.out.println("8. Customers without disbursement");
		System.out.println("9. Repeat applicants");
		String choice = readText("Report: ").trim();

		switch (choice) {
		case "1": {
			String product = optional("Product (Enter for all): ");
			String status = optional("Status (Enter for all): ");
			reportService.run("R1_REGISTER", product, product, status, status);
			break;
		}
		case "2":
			reportService.run("R2A_PIPELINE_PRODUCT_STATUS");
			System.out.println();
			reportService.run("R2B_PIPELINE_BRANCH_PRODUCT");
			break;
		case "3":
		case "4":
		case "5":
		case "6": {
			LocalDate from = LocalDate.parse(readText("From date (yyyy-mm-dd): ").trim());
			LocalDate to = LocalDate.parse(readText("To date (yyyy-mm-dd): ").trim());
			String name = choice.equals("3") ? "R3A_DISBURSEMENT_DAILY"
					: choice.equals("4") ? "R3B_DISBURSEMENT_MONTHLY"
							: choice.equals("5") ? "R3C_DISBURSEMENT_QUARTERLY" : "R3D_DISBURSEMENT_BRANCH";
			reportService.run(name, from, to);
			break;
		}
		case "7": {
			LocalDate today = ValidationUtil.getBusinessDate();
			reportService.run("R4_OVERDUE_REVIEWS", today, today);
			break;
		}
		case "8":
			reportService.run("R5_NO_DISBURSEMENT");
			break;
		case "9":
			reportService.run("R6_REPEAT_APPLICANTS");
			break;
		default:
			System.out.println("Invalid report choice");
		}
	}

	private static void startScheduler() {
		String in = readText("Run time(s) in HH:mm, comma separated (e.g. 09:00,17:00): ").trim();
		if (in.isEmpty())
			in = "09:00";
		List<LocalTime> times = new ArrayList<>();
		for (String part : in.split(","))
			times.add(LocalTime.parse(part.trim())); // must be two-digit, like 09:00
		overdueUtility.start(times);
		System.out.println("Scheduler started for " + times + ". It runs while this program is open.");
	}
}