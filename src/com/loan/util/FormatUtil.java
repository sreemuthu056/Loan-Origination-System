package com.loan.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FormatUtil {
	public static String inr(BigDecimal amount) {
		String s = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
		String[] parts = s.split("\\.");
		String intPart = parts[0];
		if (intPart.length() > 3) {
			String last3 = intPart.substring(intPart.length() - 3);
			String rest = intPart.substring(0, intPart.length() - 3);
			rest = rest.replaceAll("(\\d)(?=(\\d{2})+$)", "$1,");
			intPart = rest + "," + last3;
		}
		return intPart + "." + parts[1];
	}
}