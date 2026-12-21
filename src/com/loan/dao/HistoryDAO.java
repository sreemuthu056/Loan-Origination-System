package com.loan.dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.loan.util.DBUtil;

public class HistoryDAO {


	public void insert(Connection con, int applicationId, String action, String oldStatus, String newStatus,
			String performedBy, String remarks, LocalDateTime at) throws SQLException {
		String sql = "INSERT INTO application_history "
				+ "(application_id, action, old_status, new_status, performed_by, performed_at, remarks) "
				+ "VALUES (?,?,?,?,?,?,?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, applicationId);
			ps.setString(2, action);
			ps.setString(3, oldStatus);
			ps.setString(4, newStatus);
			ps.setString(5, performedBy);
			ps.setTimestamp(6, Timestamp.valueOf(at));
			ps.setString(7, remarks);
			ps.executeUpdate();
		}
	}

	public List<String> findByApplication(int applicationId) throws SQLException {
		String sql = "SELECT * FROM application_history WHERE application_id = ? ORDER BY history_id";
		List<String> rows = new ArrayList<>();
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, applicationId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					rows.add(rs.getTimestamp("performed_at").toLocalDateTime() + " | " + rs.getString("action") + " | "
							+ rs.getString("old_status") + " -> " + rs.getString("new_status") + " | by "
							+ rs.getString("performed_by") + " | " + rs.getString("remarks"));
				}
			}
		}
		return rows;
	}
}