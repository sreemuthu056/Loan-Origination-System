CREATE DATABASE IF NOT EXISTS loan_origination;
USE loan_origination;

CREATE TABLE customer (
    customer_id   INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    mobile        CHAR(10) NOT NULL UNIQUE,
    address       VARCHAR(255),
    kyc_details   VARCHAR(100)
);

-- Configurable product rules (the business can change these anytime)
CREATE TABLE product_config (
    product        VARCHAR(20) PRIMARY KEY,
    min_amount     DECIMAL(14,2) NOT NULL,
    max_amount     DECIMAL(14,2) NOT NULL,
    min_tenure     INT NOT NULL,
    max_tenure     INT NOT NULL,
    min_income     DECIMAL(14,2) NOT NULL,
    annual_rate    DECIMAL(5,2)  NOT NULL
);
INSERT INTO product_config VALUES
 ('PERSONAL',  50000,  500000, 12, 60, 20000, 12.00),
 ('EDUCATION', 100000, 1000000, 12, 84, 15000, 10.00);

CREATE TABLE loan_application (
    application_id     INT AUTO_INCREMENT PRIMARY KEY,
    application_number VARCHAR(30) NOT NULL UNIQUE,
    customer_id        INT NOT NULL,
    product            VARCHAR(20) NOT NULL,
    branch_code        VARCHAR(10),
    branch_name        VARCHAR(50),
    requested_amount   DECIMAL(14,2) NOT NULL,
    tenure_months      INT NOT NULL,
    monthly_income     DECIMAL(14,2) NOT NULL,
    existing_monthly_obligations DECIMAL(14,2) NOT NULL DEFAULT 0,
    annual_interest_rate DECIMAL(5,2),
    proposed_emi       DECIMAL(14,2),
    foir_percentage    DECIMAL(6,2),
    eligible           BOOLEAN,
    eligibility_reasons VARCHAR(1000),
    status             VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at         DATETIME NOT NULL,
    submitted_at       DATETIME,
    decided_at         DATETIME,
    reviewer_code      VARCHAR(20),
    decision_reason    VARCHAR(500),
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    FOREIGN KEY (product) REFERENCES product_config(product),
    CHECK (status IN ('DRAFT','UNDER_REVIEW','APPROVED','REJECTED','DISBURSED','EXIT'))
);

CREATE TABLE disbursement (
    disbursement_id INT AUTO_INCREMENT PRIMARY KEY,
    application_id  INT NOT NULL UNIQUE,          -- one disbursement per application
    reference       VARCHAR(40) NOT NULL UNIQUE,  -- globally unique reference
    amount          DECIMAL(14,2) NOT NULL,
    disbursed_at    DATETIME NOT NULL,
    FOREIGN KEY (application_id) REFERENCES loan_application(application_id)
);

CREATE TABLE application_history (
    history_id     INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    action         VARCHAR(30) NOT NULL,
    old_status     VARCHAR(20),
    new_status     VARCHAR(20),
    performed_by   VARCHAR(20),
    performed_at   DATETIME NOT NULL,
    remarks        VARCHAR(500),
    FOREIGN KEY (application_id) REFERENCES loan_application(application_id)
);

CREATE TABLE system_alerts (
    alert_id       INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    alert_type     VARCHAR(30) NOT NULL,
    created_at     DATETIME NOT NULL,
    UNIQUE (application_id, alert_type),          -- no duplicate alerts
    FOREIGN KEY (application_id) REFERENCES loan_application(application_id)
);

CREATE TABLE utility_run (
    run_id INT AUTO_INCREMENT PRIMARY KEY,
    started_at DATETIME, completed_at DATETIME,
    result VARCHAR(20), applications_processed INT,
    alerts_created INT, error_message VARCHAR(500)
);

CREATE TABLE ng_core_banking (
    customer_id INT NOT NULL,
    application_id INT NOT NULL UNIQUE,           -- no duplicate pushes
    customer_name VARCHAR(100), address VARCHAR(255),
    dob DATE, kyc_details VARCHAR(100),
    approved_amount DECIMAL(14,2), disbursed_amount DECIMAL(14,2),
    disbursed_date DATETIME
);