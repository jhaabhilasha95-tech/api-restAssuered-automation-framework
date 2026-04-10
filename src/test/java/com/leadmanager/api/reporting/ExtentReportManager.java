package com.leadmanager.api.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.leadmanager.api.config.ApiConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;

import java.io.File;

public final class ExtentReportManager {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportManager.class);

    private static final String REPORT_DIR = System.getProperty("user.dir") + File.separator + "TestReport";
    private static final String REPORT_FILE = REPORT_DIR + File.separator + "api-report.html";

    private static ExtentReports extentReports;
    private static ExtentTest extentTest;

    private ExtentReportManager() {}

    public static synchronized ExtentReports initReport() {
        if (extentReports == null) {
            new File(REPORT_DIR).mkdirs();

            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_FILE);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Lead Manager — API Test Report");
            spark.config().setReportName("Lead Manager API Tests");
            spark.config().setEncoding("utf-8");

            extentReports = new ExtentReports();
            extentReports.attachReporter(spark);
            extentReports.setSystemInfo("Application", "Lead Manager API");
            extentReports.setSystemInfo("Base URL", ApiConfig.baseUrl());
            extentReports.setSystemInfo("Stack", "REST Assured + TestNG");

            log.info("Extent report initialised at: {}", REPORT_FILE);
        }
        return extentReports;
    }

    public static synchronized void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
            extentReports = null;
            extentTest = null;
            log.info("Extent report flushed to: {}", REPORT_FILE);
        }
    }

    public static synchronized void startTest(String testName, String description) {
        extentTest = extentReports.createTest(testName, description);
    }

    public static ExtentTest getTest() {
        return extentTest;
    }

    public static synchronized void updateResultInReport(int testngStatus, String comment) {
        Status status = mapStatus(testngStatus);
        comment = comment == null ? "" : comment;
        getTest().log(status, comment);
    }

    private static Status mapStatus(int testngStatus) {
        switch (testngStatus) {
            case ITestResult.SUCCESS:
                return Status.PASS;
            case ITestResult.FAILURE:
                return Status.FAIL;
            default:
                return Status.SKIP;
        }
    }
}
