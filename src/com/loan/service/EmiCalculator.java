package com.loan.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class EmiCalculator {
	private static final MathContext MC = new MathContext(20);


	public static BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRate, int months) {
		BigDecimal r = annualRate.divide(BigDecimal.valueOf(1200), MC); // rate/12/100
		BigDecimal pow = BigDecimal.ONE.add(r).pow(months, MC); // (1+r)^n
		BigDecimal emi = principal.multiply(r).multiply(pow).divide(pow.subtract(BigDecimal.ONE), MC);
		return emi.setScale(2, RoundingMode.HALF_UP);
	}


	public static BigDecimal calculateFoir(BigDecimal obligations, BigDecimal emi, BigDecimal income) {
		return obligations.add(emi).multiply(BigDecimal.valueOf(100)).divide(income, 2, RoundingMode.HALF_UP);
	}

	public static void main(String[] args) { // quick self-test
		BigDecimal emi = calculateEmi(new BigDecimal("100000"), new BigDecimal("12"), 12);
		System.out.println("EMI  = " + emi); 
		System.out.println("FOIR = " + calculateFoir(new BigDecimal("5000"), emi, new BigDecimal("30000"))); 
																												
		System.out.println("FOIR = " + calculateFoir(new BigDecimal("7000"), emi, new BigDecimal("30000"))); 
																												
	}
}
