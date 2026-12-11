package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class BaseSeleniumSupport {

    private static final AtomicInteger SEQ = new AtomicInteger(0);
    private static ExtentReports extent;
    private static Tomcat fallbackTomcat;
    private static boolean serverChecked = false;

    protected WebDriver driver;
    protected ExtentTest extentTest;
    protected String baseUrl;

    @RegisterExtension
    final AfterTestExecutionCallback screenshotAndReportCallback = context -> {
        Throwable failure = context.getExecutionException().orElse(null);
        String methodName = context.getRequiredTestMethod().getName();
        String statusLabel = (failure == null) ? "PASS" : "FAIL";
        String relativeScreenshot = takeScreenshot(methodName + "_" + statusLabel);

        if (extentTest != null) {
            if (failure == null) {
                if (relativeScreenshot != null) {
                    extentTest.pass("Kiểm thử giao diện thành công",
                            MediaEntityBuilder.createScreenCaptureFromPath(relativeScreenshot).build());
                } else {
                    extentTest.log(Status.PASS, "Kiểm thử giao diện thành công");
                }
            } else {
                if (relativeScreenshot != null) {
                    extentTest.fail(failure,
                            MediaEntityBuilder.createScreenCaptureFromPath(relativeScreenshot).build());
                } else {
                    extentTest.fail(failure);
                }
            }
        }
        flushReport();
    };

    @BeforeAll
    static synchronized void initGlobalResources() throws Exception {
        if (extent == null) {
            File reportFile = new File("target/extent-reports/selenium-extent-report.html");
            if (reportFile.getParentFile() != null) {
                reportFile.getParentFile().mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(reportFile);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Library Mini — Selenium POM Report");
            spark.config().setReportName("SOF309 Selenium WebDriver E2E Report");
            spark.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Library Mini — SOF309");
            extent.setSystemInfo("Pattern", "Selenium 4.27.0 + Page Object Model");
            extent.setSystemInfo("Java", System.getProperty("java.version"));

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                flushReport();
                if (fallbackTomcat != null) {
                    try {
                        fallbackTomcat.stop();
                        fallbackTomcat.destroy();
                    } catch (Exception ignored) {
                    }
                }
            }));
        }

        String configuredBaseUrl = System.getProperty("baseUrl", "http://localhost:8080");
        if (!serverChecked) {
            serverChecked = true;
            if (!isServerReachable(configuredBaseUrl + "/login")) {
                int port = URI.create(configuredBaseUrl).getPort();
                if (port <= 0) {
                    port = 8080;
                }
                fallbackTomcat = AppServer.createAndStart(port);
            }
        }
    }

    @BeforeEach
    void setUpDriver(TestInfo testInfo) {
        baseUrl = System.getProperty("baseUrl", "http://localhost:8080");

        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"))
                || "true".equalsIgnoreCase(System.getenv("CI"))
                || "true".equalsIgnoreCase(System.getenv("GITHUB_ACTIONS"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1440,900");
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));

        synchronized (BaseSeleniumSupport.class) {
            extentTest = extent.createTest(testInfo.getDisplayName());
            extentTest.assignCategory(getClass().getSimpleName());
        }
    }

    @AfterEach
    void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void logStepWithScreenshot(String stepDescription, String screenshotTag) {
        String relPath = takeScreenshot(screenshotTag);
        if (extentTest != null) {
            if (relPath != null) {
                extentTest.info(stepDescription,
                        MediaEntityBuilder.createScreenCaptureFromPath(relPath).build());
            } else {
                extentTest.info(stepDescription);
            }
        }
    }

    protected String uniqueUsername() {
        long ts = System.currentTimeMillis() % 100_000_000L;
        return "u_" + ts + "_" + SEQ.incrementAndGet();
    }

    protected String uniqueBookCode() {
        long fiveDigits = (System.currentTimeMillis() / 10) % 100_000L;
        int seq = SEQ.incrementAndGet() % 10;
        return String.format("BK-%05d%d", fiveDigits, seq);
    }

    private String takeScreenshot(String namePrefix) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return null;
        }
        try {
            Path dir = Path.of("target", "screenshots");
            Files.createDirectories(dir);
            String safeName = namePrefix.replaceAll("[^a-zA-Z0-9_-]", "_")
                    + "_" + System.currentTimeMillis() + ".png";
            Path target = dir.resolve(safeName);
            File src = screenshotDriver.getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return "../screenshots/" + safeName;
        } catch (IOException e) {
            return null;
        }
    }

    private static synchronized void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    private static boolean isServerReachable(String url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(url).toURL().openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            return code >= 200 && code < 500;
        } catch (Exception e) {
            return false;
        }
    }
}
