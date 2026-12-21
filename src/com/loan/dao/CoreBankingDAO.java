package com.loan.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class CoreBankingDAO {


	public boolean insertIfAbsent(Connection con, int customerId, int applicationId, String customerName,
			String address, LocalDate dob, String kyc, BigDecimal approvedAmount, BigDecimal disbursedAmount,
			LocalDateTime disbursedDate) throws SQLException {

		String sql = "INSERT IGNORE INTO ng_core_banking (customer_id, application_id, "
				+ "customer_name, address, dob, kyc_details, approved_amount, "
				+ "disbursed_amount, disbursed_date) VALUES (?,?,?,?,?,?,?,?,?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, customerId);
			ps.setInt(2, applicationId);
			ps.setString(3, customerName);
			ps.setString(4, address);
			ps.setDate(5, Date.valueOf(dob));
			ps.setString(6, kyc);
			ps.setBigDecimal(7, approvedAmount);
			ps.setBigDecimal(8, disbursedAmount);
			ps.setTimestamp(9, Timestamp.valueOf(disbursedDate));
			return ps.executeUpdate() == 1;
		}
	}
}