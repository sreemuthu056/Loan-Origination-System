package com.loan.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import com.loan.util.DBUtil;
import com.loan.util.FormatUtil;

public class ReportService {


	private Map<String, String> loadQueries() throws IOException {
		Map<String, String> map = new LinkedHashMap<>();
		String name = null;
		StringBuilder sb = new StringBuilder();
		for (String line : Files.readAllLines(Paths.get("sql", "reports.sql"))) {
			if (line.startsWith("-- name:")) {
				if (name != null)
					map.put(name, clean(sb));
				name = line.substring("-- name:".length()).trim();
				sb.setLength(0);
			} else if (name != null) {
				sb.append(line).append("\n");
			}
		}
		if (name != null)
			map.put(name, clean(sb));
		return map;
	}


	private String clean(StringBuilder sb) {
		return sb.toString().trim().replaceAll(";\\s*$", "");
	}


	public void run(String name, Object... params) throws IOException, SQLException {
		String sql = loadQueries().get(name);
		if (sql == null)
			throw new IllegalArgumentException("Query not found in reports.sql: " + name);

		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			for (int i = 0; i < params.length; i++)
				ps.setObject(i + 1, params[i]);

			try (ResultSet rs = ps.executeQuery()) {
				ResultSetMetaData md = rs.getMetaData();
				int cols = md.getColumnCount();

				StringBuilder head = new StringBuilder();
				for (int i = 1; i <= cols; i++)
					head.append(i > 1 ? " | " : "").append(md.getColumnLabel(i));
				System.out.println(head);
				System.out.println("-".repeat(head.length()));

				int rows = 0;
				while (rs.next()) {
					StringBuilder line = new StringBuilder();
					for (int i = 1; i <= cols; i++) {
						Object v = rs.getObject(i);
						String text;
						if (v == null)
							text = "-";
						else if (v instanceof BigDecimal)
							text = FormatUtil.inr((BigDecimal) v);
						else
							text = v.toString();
						line.append(i > 1 ? " | " : "").append(text);
					}
					System.out.println(line);
					rows++;
				}
				if (rows == 0)
					System.out.println("(no rows)");
			}
		}
	}
}