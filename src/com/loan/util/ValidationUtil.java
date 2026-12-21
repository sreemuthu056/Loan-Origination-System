package com.loan.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ValidationUtil {


	private static LocalDate businessDate = LocalDate.now();

	public static LocalDate getBusinessDate() {
		return businessDate;
	}

	public static void setBusinessDate(LocalDate d) {
		businessDate = d;
	}

	public static boolean isValidMobile(String mobile) {
		return mobile != null && mobile.matches("\\d{10}");
	}

	public static boolean isFutureDob(LocalDate dob) {
		return dob.isAfter(businessDate);
	}


	public static int calculateAge(LocalDate dob) {
		return Period.between(dob, businessDate).getYears();
	}

	public static boolean isAgeEligible(LocalDate dob) {
		int age = calculateAge(dob);
		return age >= 21 && age <= 60;
	}

	public static LocalDateTime businessNow() {
		return LocalDateTime.of(businessDate, LocalTime.now());
	}
}
