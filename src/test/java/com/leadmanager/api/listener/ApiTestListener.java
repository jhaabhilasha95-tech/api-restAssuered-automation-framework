package com.leadmanager.api.listener;

import com.leadmanager.api.reporting.ExtentReportManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestResult;

public class ApiTestListener implements ISuiteListener, IInvokedMethodListener {

    private static final Logger log = LoggerFactory.getLogger(ApiTestListener.class);

    @Override
    public void onStart(ISuite suite) {
        log.info("Suite started: {}", suite.getName());
        ExtentReportManager.initReport();
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("Suite finished: {}", suite.getName());
        ExtentReportManager.flushReport();
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        if (method.isTestMethod()) {
            String testName = method.getTestMethod().getMethodName();
            String testClass = testResult.getTestClass().getRealClass().getSimpleName();
            String description = testResult.getMethod().getDescription();
            ExtentReportManager.startTest(testClass + " :: " + testName, description);
            ExtentReportManager.getTest().assignCategory(testClass);
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        if (!method.isTestMethod()) {
            return;
        }
        int status = testResult.getStatus();
        Throwable throwable = testResult.getThrowable();
        String comment = throwable == null ? "Test passed"
                : (throwable.getMessage() != null ? throwable.getMessage() : throwable.toString());
        ExtentReportManager.updateResultInReport(status, comment);
    }
}
