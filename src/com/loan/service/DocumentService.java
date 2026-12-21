package com.loan.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.loan.model.Customer;
import com.loan.model.LoanApplication;
import com.loan.util.FormatUtil;

public class DocumentService {

	private static final String FOLDER = "documents";


	public String generateApplicationForm(LoanApplication a, Customer c) throws IOException {
		Files.createDirectories(Paths.get(FOLDER));
		Path file = Paths.get(FOLDER, "ApplicationForm_" + a.getApplicationNumber() + ".txt");

		StringBuilder sb = new StringBuilder();
		sb.append("================ LOAN APPLICATION FORM ================\n");
		sb.append("Application No   : ").append(a.getApplicationNumber()).append("\n");
		sb.append("Product          : ").append(a.getProduct()).append("\n\n");
		sb.append("--- Applicant ---\n");
		sb.append("Customer ID      : ").append(c.getCustomerId()).append("\n");
		sb.append("Name             : ").append(c.getName()).append("\n");
		sb.append("Date of birth    : ").append(c.getDateOfBirth()).append("\n");
		sb.append("Mobile           : ").append(c.getMobile()).append("\n");
		sb.append("Address          : ").append(c.getAddress()).append("\n");
		sb.append("KYC              : ").append(c.getKycDetails()).append("\n\n");
		sb.append("--- Loan ---\n");
		sb.append("Approved amount  : INR ").append(FormatUtil.inr(a.getRequestedAmount())).append("\n");
		sb.append("Tenure           : ").append(a.getTenureMonths()).append(" months\n");
		sb.append("Interest rate    : ").append(a.getAnnualInterestRate()).append("% p.a.\n");
		sb.append("EMI              : INR ").append(FormatUtil.inr(a.getProposedEmi())).append("\n");
		sb.append("FOIR             : ").append(a.getFoirPercentage()).append("%\n\n");
		sb.append("--- Approval ---\n");
		sb.append("Reviewer         : ").append(a.getReviewerCode()).append("\n");
		sb.append("Decision date    : ").append(a.getDecidedAt()).append("\n");
		sb.append("Remarks          : ").append(a.getDecisionReason()).append("\n");
		sb.append("=======================================================\n");

		Files.write(file, sb.toString().getBytes(StandardCharsets.UTF_8));
		return file.toAbsolutePath().toString();
	}
}
