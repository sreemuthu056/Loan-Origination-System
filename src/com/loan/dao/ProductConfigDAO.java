package com.loan.dao;

import java.sql.*;
import com.loan.model.ProductConfig;
import com.loan.util.DBUtil;

public class ProductConfigDAO {

	public ProductConfig findByName(String product) throws SQLException {
		String sql = "SELECT * FROM product_config WHERE product = ?";
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, product);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next())
					return null;
				ProductConfig p = new ProductConfig();
				p.setProduct(rs.getString("product"));
				p.setMinAmount(rs.getBigDecimal("min_amount"));
				p.setMaxAmount(rs.getBigDecimal("max_amount"));
				p.setMinTenure(rs.getInt("min_tenure"));
				p.setMaxTenure(rs.getInt("max_tenure"));
				p.setMinIncome(rs.getBigDecimal("min_income"));
				p.setAnnualRate(rs.getBigDecimal("annual_rate"));
				return p;
			}
		}
	}
}
