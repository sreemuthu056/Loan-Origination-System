package com.loan.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
	private static final String URL  = System.getenv().getOrDefault("DB_URL",
	        "jdbc:mysql://localhost:3306/loan_origination");
	private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
	private static final String PASS = System.getenv().getOrDefault("DB_PASS", "");

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USER, PASS);

	}

}
