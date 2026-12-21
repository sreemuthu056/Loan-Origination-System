

-- name: R1_REGISTER
SELECT a.application_number, c.name AS customer, a.product, a.requested_amount,
       a.proposed_emi, a.status, a.submitted_at
FROM loan_application a
JOIN customer c ON c.customer_id = a.customer_id
WHERE (? IS NULL OR a.product = ?)
  AND (? IS NULL OR a.status = ?)
ORDER BY a.application_id;

-- name: R2A_PIPELINE_PRODUCT_STATUS
SELECT product, status, COUNT(*) AS application_count, SUM(requested_amount) AS total_requested
FROM loan_application
GROUP BY product, status
ORDER BY product, status;

-- name: R2B_PIPELINE_BRANCH_PRODUCT
SELECT branch_code, branch_name, product, COUNT(*) AS application_count,
       SUM(requested_amount) AS total_requested
FROM loan_application
GROUP BY branch_code, branch_name, product
ORDER BY branch_code, product;

-- name: R3A_DISBURSEMENT_DAILY
SELECT DATE(d.disbursed_at) AS disbursed_date, COUNT(*) AS disbursement_count,
       SUM(d.amount) AS total_amount
FROM disbursement d
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY DATE(d.disbursed_at)
ORDER BY disbursed_date;

-- name: R3B_DISBURSEMENT_MONTHLY
SELECT DATE_FORMAT(d.disbursed_at, '%Y-%m') AS disbursed_month, COUNT(*) AS disbursement_count,
       SUM(d.amount) AS total_amount
FROM disbursement d
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY DATE_FORMAT(d.disbursed_at, '%Y-%m')
ORDER BY disbursed_month;

-- name: R3C_DISBURSEMENT_QUARTERLY
-- name: R3C_DISBURSEMENT_QUARTERLY
SELECT CONCAT(YEAR(d.disbursed_at), '-Q', QUARTER(d.disbursed_at)) AS disbursed_quarter,
       COUNT(*) AS disbursement_count, SUM(d.amount) AS total_amount
FROM disbursement d
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY CONCAT(YEAR(d.disbursed_at), '-Q', QUARTER(d.disbursed_at))
ORDER BY disbursed_quarter;

-- name: R3D_DISBURSEMENT_BRANCH
SELECT a.branch_code, a.branch_name, COUNT(*) AS disbursement_count, SUM(d.amount) AS total_amount
FROM disbursement d
JOIN loan_application a ON a.application_id = d.application_id
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY a.branch_code, a.branch_name
ORDER BY a.branch_code;

-- name: R4_OVERDUE_REVIEWS
SELECT a.application_number, c.name AS customer, a.requested_amount,
       DATEDIFF(?, DATE(a.submitted_at)) AS days_waiting
FROM loan_application a
JOIN customer c ON c.customer_id = a.customer_id
WHERE a.status = 'UNDER_REVIEW'
  AND DATEDIFF(?, DATE(a.submitted_at)) > 2
ORDER BY days_waiting DESC;

-- name: R5_NO_DISBURSEMENT
SELECT c.customer_id, c.name, c.mobile
FROM customer c
WHERE EXISTS (SELECT 1 FROM loan_application a WHERE a.customer_id = c.customer_id)
  AND NOT EXISTS (SELECT 1 FROM loan_application a2
                  JOIN disbursement d ON d.application_id = a2.application_id
                  WHERE a2.customer_id = c.customer_id)
ORDER BY c.customer_id;

-- name: R6_REPEAT_APPLICANTS
SELECT c.customer_id, c.name, COUNT(*) AS application_count,
       SUM(a.requested_amount) AS total_requested
FROM customer c
JOIN loan_application a ON a.customer_id = c.customer_id
GROUP BY c.customer_id, c.name
HAVING COUNT(*) > 1
ORDER BY application_count DESC;