package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServletExtentReportListener implements ITestListener {

    private static ExtentReports extent;
    private static final Map<String, ExtentTest> TEST_MAP = new ConcurrentHashMap<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportFile = new File("target/extent-reports/testng-extent-report.html");
            if (reportFile.getParentFile() != null) {
                reportFile.getParentFile().mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(reportFile);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Library Mini — TestNG Servlet Report");
            spark.config().setReportName("SOF309 TestNG Servlet Execution Report");
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Library Mini — SOF309");
            extent.setSystemInfo("Framework", "TestNG 7.10.2 + Mockito 5.14.2");
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
        return extent;
    }

    @Override
    public void onTestStart(ITestResult result) {
        String desc = result.getMethod().getDescription();
        String title = (desc != null && !desc.isEmpty())
                ? desc
                : result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        ExtentTest test = getExtent().createTest(title);
        String[] groups = result.getMethod().getGroups();
        if (groups != null && groups.length > 0) {
            test.assignCategory(groups);
            test.log(Status.INFO, "Groups: " + Arrays.toString(groups));
        }
        TEST_MAP.put(keyOf(result), test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = TEST_MAP.get(keyOf(result));
        if (test != null) {
            test.log(Status.PASS, "Test passed: " + result.getMethod().getMethodName());
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TEST_MAP.get(keyOf(result));
        if (test != null) {
            test.log(Status.FAIL, result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = TEST_MAP.get(keyOf(result));
        if (test != null) {
            test.log(Status.SKIP, "Test skipped");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        synchronized (ServletExtentReportListener.class) {
            if (extent != null) {
                extent.flush();
            }
        }
    }

    private String keyOf(ITestResult result) {
        return result.getTestClass().getName() + "#" + result.getMethod().getMethodName() + "#" + result.getStartMillis();
    }
}
