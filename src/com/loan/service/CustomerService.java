package com.loan.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

import com.loan.dao.CustomerDAO;
import com.loan.model.Customer;
import com.loan.util.ValidationUtil;

public class CustomerService {
	private final CustomerDAO dao = new CustomerDAO();

	public int register(Customer c) throws SQLException {
		List<String> errors = new ArrayList<>();
		if (c.getName() == null || c.getName().trim().isEmpty())
			errors.add("Name is required");
		if (!ValidationUtil.isValidMobile(c.getMobile()))
			errors.add("Mobile must be exactly 10 digits");
		if (ValidationUtil.isFutureDob(c.getDateOfBirth()))
			errors.add("Date of birth cannot be in the future");
		if (!errors.isEmpty())
			throw new IllegalArgumentException(String.join("; ", errors));

		try {
			return dao.insert(c);
		} catch (SQLIntegrityConstraintViolationException e) {
			throw new IllegalArgumentException("Mobile number already registered");
		}
	}

	public List<Customer> search(String keyword) throws SQLException {
		return dao.search(keyword);
	}

	public Customer findById(int id) throws SQLException {
		return dao.findById(id);
	}
}
