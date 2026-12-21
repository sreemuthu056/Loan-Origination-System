package com.loan.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Disbursement {
	private int disbursementId;
	private int applicationId;
	private String reference;
	private BigDecimal amount;
	private LocalDateTime disbursedAt;

	public int getDisbursementId() {
		return disbursementId;
	}

	public void setDisbursementId(int disbursementId) {
		this.disbursementId = disbursementId;
	}

	public int getApplicationId() {
		return applicationId;
	}

	public void setApplicationId(int applicationId) {
		this.applicationId = applicationId;
	}

	public String getReference() {
		return reference;
	}

	public void setReference(String reference) {
		this.reference = reference;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public LocalDateTime getDisbursedAt() {
		return disbursedAt;
	}

	public void setDisbursedAt(LocalDateTime disbursedAt) {
		this.disbursedAt = disbursedAt;
	}

}
