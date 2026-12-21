package com.loan.dao;

import java.sql.*;
import java.time.LocalDateTime;
import com.loan.model.Disbursement;
import com.loan.util.DBUtil;

public class DisbursementDAO {

	public void insert(Connection con, int applicationId, String reference, java.math.BigDecimal amount,
			LocalDateTime at) throws SQLException {
		String sql = "INSERT INTO disbursement (application_id, reference, amount, disbursed_at) VALUES (?,?,?,?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, applicationId);
			ps.setString(2, reference);
			ps.setBigDecimal(3, amount);
			ps.setTimestamp(4, Timestamp.valueOf(at));
			ps.executeUpdate();
		}
	}


	public Disbursement findByApplication(Connection con, int applicationId) throws SQLException {
		String sql = "SELECT * FROM disbursement WHERE application_id = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, applicationId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}


	public Disbursement findByApplication(int applicationId) throws SQLException {
		try (Connection con = DBUtil.getConnection()) {
			return findByApplication(con, applicationId);
		}
	}

	private Disbursement map(ResultSet rs) throws SQLException {
		Disbursement d = new Disbursement();
		d.setDisbursementId(rs.getInt("disbursement_id"));
		d.setApplicationId(rs.getInt("application_id"));
		d.setReference(rs.getString("reference"));
		d.setAmount(rs.getBigDecimal("amount"));
		d.setDisbursedAt(rs.getTimestamp("disbursed_at").toLocalDateTime());
		return d;
	}
}