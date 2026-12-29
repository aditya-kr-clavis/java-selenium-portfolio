package com.portfolio.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.portfolio.driver.DriverFactory;
import java.util.Arrays;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Writes target/report.html and adds a screenshot when a UI test fails. */
public class ReportListener implements ITestListener {
    private final ExtentReports report = new ExtentReports();

    public ReportListener() {
        report.attachReporter(new ExtentSparkReporter("target/report.html"));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        entry(result).pass("Passed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest entry = entry(result);
        if (result.getThrowable() == null) {
            entry.skip("Skipped");
        } else {
            entry.skip(result.getThrowable());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest entry = entry(result);
        entry.fail(result.getThrowable());
        WebDriver driver = DriverFactory.current();
        if (driver != null) {
            try {
                String image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                entry.addScreenCaptureFromBase64String(image, "Screen at failure");
            } catch (RuntimeException e) {
                entry.info("Could not take a screenshot: " + e.getMessage());
            }
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        report.flush();
    }

    private synchronized ExtentTest entry(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName();
        if (result.getParameters().length > 0) {
            name += " " + Arrays.toString(result.getParameters());
        }
        ExtentTest test = report.createTest(name);
        test.getModel().setStartTime(new java.util.Date(result.getStartMillis()));
        test.getModel().setEndTime(new java.util.Date(result.getEndMillis()));
        return test;
    }
}
