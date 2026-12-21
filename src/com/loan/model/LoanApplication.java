package com.loan.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LoanApplication {
	private int applicationId;
	private String applicationNumber;
	private int customerId;
	private String product;
	private String branchCode;
	private String branchName;
	private BigDecimal requestedAmount;
	private int tenureMonths;
	private BigDecimal monthlyIncome;
	private BigDecimal existingObligations;
	private BigDecimal annualInterestRate;
	private BigDecimal proposedEmi;
	private BigDecimal foirPercentage;
	private Boolean eligible; // Boolean (capital B) because it can be null before submission
	private String eligibilityReasons;
	private LoanStatus status;
	private LocalDateTime createdAt;
	private LocalDateTime submittedAt;
	private LocalDateTime decidedAt;
	private String reviewerCode;
	private String decisionReason;

	public int getApplicationId() {
		return applicationId;
	}

	public void setApplicationId(int applicationId) {
		this.applicationId = applicationId;
	}

	public String getApplicationNumber() {
		return applicationNumber;
	}

	public void setApplicationNumber(String applicationNumber) {
		this.applicationNumber = applicationNumber;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getProduct() {
		return product;
	}

	public void setProduct(String product) {
		this.product = product;
	}

	public String getBranchCode() {
		return branchCode;
	}

	public void setBranchCode(String branchCode) {
		this.branchCode = branchCode;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}

	public BigDecimal getRequestedAmount() {
		return requestedAmount;
	}

	public void setRequestedAmount(BigDecimal requestedAmount) {
		this.requestedAmount = requestedAmount;
	}

	public int getTenureMonths() {
		return tenureMonths;
	}

	public void setTenureMonths(int tenureMonths) {
		this.tenureMonths = tenureMonths;
	}

	public BigDecimal getMonthlyIncome() {
		return monthlyIncome;
	}

	public void setMonthlyIncome(BigDecimal monthlyIncome) {
		this.monthlyIncome = monthlyIncome;
	}

	public BigDecimal getExistingObligations() {
		return existingObligations;
	}

	public void setExistingObligations(BigDecimal existingObligations) {
		this.existingObligations = existingObligations;
	}

	public BigDecimal getAnnualInterestRate() {
		return annualInterestRate;
	}

	public void setAnnualInterestRate(BigDecimal annualInterestRate) {
		this.annualInterestRate = annualInterestRate;
	}

	public BigDecimal getProposedEmi() {
		return proposedEmi;
	}

	public void setProposedEmi(BigDecimal proposedEmi) {
		this.proposedEmi = proposedEmi;
	}

	public BigDecimal getFoirPercentage() {
		return foirPercentage;
	}

	public void setFoirPercentage(BigDecimal foirPercentage) {
		this.foirPercentage = foirPercentage;
	}

	public Boolean getEligible() {
		return eligible;
	}

	public void setEligible(Boolean eligible) {
		this.eligible = eligible;
	}

	public String getEligibilityReasons() {
		return eligibilityReasons;
	}

	public void setEligibilityReasons(String eligibilityReasons) {
		this.eligibilityReasons = eligibilityReasons;
	}

	public LoanStatus getStatus() {
		return status;
	}

	public void setStatus(LoanStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getSubmittedAt() {
		return submittedAt;
	}

	public void setSubmittedAt(LocalDateTime submittedAt) {
		this.submittedAt = submittedAt;
	}

	public LocalDateTime getDecidedAt() {
		return decidedAt;
	}

	public void setDecidedAt(LocalDateTime decidedAt) {
		this.decidedAt = decidedAt;
	}

	public String getReviewerCode() {
		return reviewerCode;
	}

	public void setReviewerCode(String reviewerCode) {
		this.reviewerCode = reviewerCode;
	}

	public String getDecisionReason() {
		return decisionReason;
	}

	public void setDecisionReason(String decisionReason) {
		this.decisionReason = decisionReason;
	}
}
