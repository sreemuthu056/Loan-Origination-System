package com.loan.model;

import java.math.BigDecimal;

public class ProductConfig {
	private String product;
	private BigDecimal minAmount;
	private BigDecimal maxAmount;
	private int minTenure;
	private int maxTenure;
	private BigDecimal minIncome;
	private BigDecimal annualRate;

	public String getProduct() {
		return product;
	}

	public void setProduct(String product) {
		this.product = product;
	}

	public BigDecimal getMinAmount() {
		return minAmount;
	}

	public void setMinAmount(BigDecimal minAmount) {
		this.minAmount = minAmount;
	}

	public BigDecimal getMaxAmount() {
		return maxAmount;
	}

	public void setMaxAmount(BigDecimal maxAmount) {
		this.maxAmount = maxAmount;
	}

	public int getMinTenure() {
		return minTenure;
	}

	public void setMinTenure(int minTenure) {
		this.minTenure = minTenure;
	}

	public int getMaxTenure() {
		return maxTenure;
	}

	public void setMaxTenure(int maxTenure) {
		this.maxTenure = maxTenure;
	}

	public BigDecimal getMinIncome() {
		return minIncome;
	}

	public void setMinIncome(BigDecimal minIncome) {
		this.minIncome = minIncome;
	}

	public BigDecimal getAnnualRate() {
		return annualRate;
	}

	public void setAnnualRate(BigDecimal annualRate) {
		this.annualRate = annualRate;
	}

}
