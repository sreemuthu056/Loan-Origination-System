package com.loan.utility;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.loan.dao.CustomerDAO;
import com.loan.dao.LoanApplicationDAO;
import com.loan.dao.UtilityDAO;
import com.loan.model.Customer;
import com.loan.model.LoanApplication;
import com.loan.model.LoanStatus;
import com.loan.util.DBUtil;
import com.loan.util.FormatUtil;
import com.loan.util.ValidationUtil;

public class OverdueReviewUtility {

	private static final String ALERT_TYPE = "REVIEW_OVERDUE";
	private static final int OVERDUE_AFTER_DAYS = 2; 

	private final LoanApplicationDAO appDao = new LoanApplicationDAO();
	private final CustomerDAO customerDao = new CustomerDAO();
	private final UtilityDAO utilityDao = new UtilityDAO();

	private ScheduledExecutorService scheduler;


	public synchronized String runNow() {
		LocalDateTime started = ValidationUtil.businessNow();
		int processed = 0;
		int created = 0;
		try {
			LocalDate today = ValidationUtil.getBusinessDate();

			
			List<LoanApplication> pending = appDao.findByStatus(LoanStatus.UNDER_REVIEW);
			processed = pending.size();

			
			List<LoanApplication> overdue = new ArrayList<>();
			for (LoanApplication a : pending)
				if (daysWaiting(a, today) > OVERDUE_AFTER_DAYS)
					overdue.add(a);

			
			try (Connection con = DBUtil.getConnection()) {
				con.setAutoCommit(false);
				try {
					for (LoanApplication a : overdue)
						if (utilityDao.insertAlertIfAbsent(con, a.getApplicationId(), ALERT_TYPE, started))
							created++;
					con.commit();
				} catch (SQLException | RuntimeException e) {
					con.rollback();
					created = 0;
					throw e;
				}
			}

			
			String file = writeCsv(pending, today);

			utilityDao.logRun(started, ValidationUtil.businessNow(), "SUCCESS", processed, created, null);
			return "SUCCESS: " + processed + " pending, " + overdue.size() + " overdue, " + created
					+ " new alert(s). CSV: " + file;

		} catch (Exception e) {
			try {
				utilityDao.logRun(started, ValidationUtil.businessNow(), "FAILED", processed, created,
						e.getClass().getSimpleName() + ": " + e.getMessage());
			} catch (SQLException ignored) {
				/* nothing more we can do */ }
			return "FAILED: " + e.getMessage();
		}
	}

	private long daysWaiting(LoanApplication a, LocalDate today) {
		return ChronoUnit.DAYS.between(a.getSubmittedAt().toLocalDate(), today);
	}


	private String writeCsv(List<LoanApplication> pending, LocalDate today) throws IOException, SQLException {
		Files.createDirectories(Paths.get("exports"));
		Path file = Paths.get("exports", "pending_reviews_" + today.toString().replace("-", "") + ".csv");

		StringBuilder sb = new StringBuilder();
		sb.append("ApplicationNumber,Customer,Product,RequestedAmount,SubmittedAt,DaysWaiting,OverdueFlag\n");
		for (LoanApplication a : pending) {
			Customer c = customerDao.findById(a.getCustomerId());
			long days = daysWaiting(a, today);
			sb.append(csv(a.getApplicationNumber())).append(',').append(csv(c == null ? "" : c.getName())).append(',')
					.append(csv(a.getProduct())).append(',').append(csv(FormatUtil.inr(a.getRequestedAmount())))
					.append(',').append(csv(a.getSubmittedAt().toString())).append(',').append(days).append(',')
					.append(days > OVERDUE_AFTER_DAYS ? "Yes" : "No").append('\n');
		}
		Files.write(file, sb.toString().getBytes(StandardCharsets.UTF_8));
		return file.toAbsolutePath().toString();
	}


	private String csv(String s) {
		if (s == null)
			return "";
		return "\"" + s.replace("\"", "\"\"") + "\"";
	}

	
	public synchronized void start(List<LocalTime> times) {
		stop();
		scheduler = Executors.newScheduledThreadPool(times.size(), r -> {
			Thread t = new Thread(r, "overdue-review-utility");
			t.setDaemon(true); 
			return t;
		});
		for (LocalTime time : times) {
			scheduler.scheduleAtFixedRate(() -> {
			
				try {
					System.out.println("\n[Scheduled run] " + runNow());
				} catch (Throwable t) {
					System.out.println("\n[Scheduled run] unexpected error: " + t);
				}
			}, initialDelayMillis(time), TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
		}
	}

	public synchronized void stop() {
		if (scheduler != null) {
			scheduler.shutdownNow();
			scheduler = null;
		}
	}

	public synchronized boolean isRunning() {
		return scheduler != null;
	}


	private long initialDelayMillis(LocalTime time) {
		LocalDateTime now = LocalDateTime.now(); 
		LocalDateTime next = now.toLocalDate().atTime(time);
		if (!next.isAfter(now))
			next = next.plusDays(1);
		return Duration.between(now, next).toMillis();
	}
}