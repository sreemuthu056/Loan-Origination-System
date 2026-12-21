package com.loan.utility;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.loan.dao.CoreBankingDAO;
import com.loan.dao.CustomerDAO;
import com.loan.dao.DisbursementDAO;
import com.loan.dao.HistoryDAO;
import com.loan.dao.LoanApplicationDAO;
import com.loan.model.Customer;
import com.loan.model.Disbursement;
import com.loan.model.LoanApplication;
import com.loan.model.LoanStatus;
import com.loan.util.DBUtil;
import com.loan.util.ValidationUtil;

public class CoreDataPush {

	private final LoanApplicationDAO appDao = new LoanApplicationDAO();
	private final CustomerDAO customerDao = new CustomerDAO();
	private final DisbursementDAO disbursementDao = new DisbursementDAO();
	private final CoreBankingDAO coreDao = new CoreBankingDAO();
	private final HistoryDAO historyDao = new HistoryDAO();

	private ScheduledExecutorService scheduler;


	private static final int SKIPPED = 0; 
	private static final int PUSHED = 1; 
	private static final int ALREADY_THERE = 2; 


	public synchronized String runOnce() {
		int pushed = 0, alreadyThere = 0, failed = 0;
		try {
			List<LoanApplication> waiting = appDao.findByStatus(LoanStatus.DISBURSED);
			for (LoanApplication a : waiting) {
				try {
					int result = pushOne(a.getApplicationId());
					if (result == PUSHED)
						pushed++;
					else if (result == ALREADY_THERE)
						alreadyThere++;
				} catch (Exception e) {
					
					failed++;
					System.out.println("[CoreDataPush] application " + a.getApplicationId() + " failed, will retry: "
							+ e.getMessage());
				}
			}
			return "Checked " + waiting.size() + " disbursed case(s): " + pushed + " pushed, " + alreadyThere
					+ " already in core table, " + failed + " failed.";
		} catch (SQLException e) {
			return "FAILED: " + e.getMessage();
		}
	}


	private int pushOne(int applicationId) throws SQLException {
		try (Connection con = DBUtil.getConnection()) {
			con.setAutoCommit(false);
			try {
			
				LoanApplication a = appDao.findById(con, applicationId, true);
				if (a == null || a.getStatus() != LoanStatus.DISBURSED || !a.getStatus().canMoveTo(LoanStatus.EXIT)) {
					con.rollback();
					return SKIPPED;
				}

				Customer c = customerDao.findById(a.getCustomerId());
				Disbursement d = disbursementDao.findByApplication(con, applicationId);
				if (c == null || d == null)
					throw new IllegalStateException("Customer or disbursement record missing");

				boolean inserted = coreDao.insertIfAbsent(con, c.getCustomerId(), applicationId, c.getName(),
						c.getAddress(), c.getDateOfBirth(), c.getKycDetails(), a.getRequestedAmount(), 
						d.getAmount(), 
						d.getDisbursedAt());

				if (appDao.updateStatus(con, applicationId, LoanStatus.DISBURSED, LoanStatus.EXIT) != 1)
					throw new IllegalStateException("Could not move to EXIT");

				historyDao.insert(con, applicationId, "CORE_PUSH", "DISBURSED", "EXIT", "CORE_PUSH",
						inserted ? "Pushed to NG_CORE_BANKING" : "Already in NG_CORE_BANKING; moved to EXIT",
						ValidationUtil.businessNow());

				con.commit(); 
				return inserted ? PUSHED : ALREADY_THERE;
			} catch (SQLException | RuntimeException e) {
				con.rollback(); 
				throw e;
			}
		}
	}


	public synchronized void start(int everySeconds) {
		stop();
		scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
			Thread t = new Thread(r, "core-data-push");
			t.setDaemon(true);
			return t;
		});
		
		scheduler.scheduleWithFixedDelay(() -> {
			try {
				String msg = runOnce();
				if (!msg.contains(" 0 pushed, 0 already in core table, 0 failed"))
					System.out.println("\n[CoreDataPush] " + msg); // stay quiet when idle
			} catch (Throwable t) {
				System.out.println("\n[CoreDataPush] unexpected error: " + t);
			}
		}, 0, everySeconds, TimeUnit.SECONDS);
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
}