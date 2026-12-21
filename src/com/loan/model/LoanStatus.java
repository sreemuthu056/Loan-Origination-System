package com.loan.model;

public enum LoanStatus {
	DRAFT, UNDER_REVIEW, APPROVED, REJECTED, DISBURSED, EXIT;


	public boolean canMoveTo(LoanStatus next) {
		switch (this) {
		case DRAFT:
			return next == UNDER_REVIEW || next == REJECTED;
		case UNDER_REVIEW:
			return next == APPROVED || next == REJECTED;
		case APPROVED:
			return next == DISBURSED;
		case DISBURSED:
			return next == EXIT;
		default:
			return false; 
		}
	}

	public boolean isActive() {
		return this == DRAFT || this == UNDER_REVIEW || this == APPROVED;
	}
}
