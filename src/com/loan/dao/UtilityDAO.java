package com.loan.dao;

import java.sql.*;
import java.time.LocalDateTime;
import com.loan.util.DBUtil;

public class UtilityDAO {


	public boolean insertAlertIfAbsent(Connection con, int applicationId, String alertType, LocalDateTime at)
			throws SQLException {
		String sql = "INSERT IGNORE INTO system_alerts (application_id, alert_type, created_at) " + "VALUES (?,?,?)";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, applicationId);
			ps.setString(2, alertType);
			ps.setTimestamp(3, Timestamp.valueOf(at));
			return ps.executeUpdate() == 1;
		}
	}

	
	public void logRun(LocalDateTime started, LocalDateTime completed, String result, int processed, int alertsCreated,
			String error) throws SQLException {
		String sql = "INSERT INTO utility_run (started_at, completed_at, result, "
				+ "applications_processed, alerts_created, error_message) VALUES (?,?,?,?,?,?)";
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setTimestamp(1, Timestamp.valueOf(started));
			ps.setTimestamp(2, Timestamp.valueOf(completed));
			ps.setString(3, result);
			ps.setInt(4, processed);
			ps.setInt(5, alertsCreated);
			ps.setString(6, error == null ? null : (error.length() > 500 ? error.substring(0, 500) : error));
			ps.executeUpdate();
		}
	}
}