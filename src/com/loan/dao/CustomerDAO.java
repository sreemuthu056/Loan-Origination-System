package com.loan.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.loan.model.Customer;
import com.loan.util.DBUtil;

public class CustomerDAO {

	public int insert(Customer c) throws SQLException {
		String sql = "INSERT INTO customer (name, date_of_birth, mobile, address, kyc_details) " + "VALUES (?,?,?,?,?)";
		try (Connection con = DBUtil.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, c.getName());
			ps.setDate(2, Date.valueOf(c.getDateOfBirth()));
			ps.setString(3, c.getMobile());
			ps.setString(4, c.getAddress());
			ps.setString(5, c.getKycDetails());
			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next())
					return rs.getInt(1); // the new customer_id
			}
		}
		return -1;
	}

	public Customer findById(int id) throws SQLException {
		String sql = "SELECT * FROM customer WHERE customer_id = ?";
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? map(rs) : null;
			}
		}
	}

	public List<Customer> search(String keyword) throws SQLException {
		String sql = "SELECT * FROM customer WHERE name LIKE ? OR mobile = ?";
		List<Customer> list = new ArrayList<>();
		try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, "%" + keyword + "%");
			ps.setString(2, keyword);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					list.add(map(rs));
			}
		}
		return list;
	}


	private Customer map(ResultSet rs) throws SQLException {
		Customer c = new Customer();
		c.setCustomerId(rs.getInt("customer_id"));
		c.setName(rs.getString("name"));
		c.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
		c.setMobile(rs.getString("mobile"));
		c.setAddress(rs.getString("address"));
		c.setKycDetails(rs.getString("kyc_details"));
		return c;
	}
}
