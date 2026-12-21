package com.loan.model;

import java.time.LocalDate;

public class Customer {
	private int customerId;
	private String name;
	private LocalDate dateOfBirth;
	private String mobile;
	private String address;
	private String kycDetails;

	public Customer() {
	}

	public Customer(String name, LocalDate dateOfBirth, String mobile, String address, String kycDetails) {
		this.name = name;
		this.dateOfBirth = dateOfBirth;
		this.mobile = mobile;
		this.address = address;
		this.kycDetails = kycDetails;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public LocalDate getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(LocalDate d) {
		this.dateOfBirth = d;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getKycDetails() {
		return kycDetails;
	}

	public void setKycDetails(String k) {
		this.kycDetails = k;
	}

	@Override
	public String toString() {
		return customerId + " | " + name + " | " + dateOfBirth + " | " + mobile;
	}
}
