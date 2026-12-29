package com.portfolio.listeners;

import com.portfolio.config.Config;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Saves each test result in PostgreSQL for Grafana. Does nothing when results.db.url is empty. */
public class ResultsDbListener implements ITestListener {
    private static final String SQL =
            "INSERT INTO test_results (run_id, test_name, status, duration_ms) VALUES (?, ?, ?, ?)";
    private final String runId = LocalDateTime.now().toString();

    @Override
    public void onTestSuccess(ITestResult result) {
        save(result, "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        save(result, "FAIL");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        save(result, "SKIP");
    }

    private void save(ITestResult result, String status) {
        String url = Config.get("results.db.url");
        if (url.isEmpty()) {
            return;
        }
        try (Connection db = DriverManager.getConnection(
                     url, Config.get("results.db.user"), Config.get("results.db.password"));
             PreparedStatement insert = db.prepareStatement(SQL)) {
            insert.setString(1, runId);
            insert.setString(2, result.getMethod().getMethodName());
            insert.setString(3, status);
            insert.setLong(4, result.getEndMillis() - result.getStartMillis());
            insert.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Could not save the test result: " + e.getMessage());
        }
    }
}