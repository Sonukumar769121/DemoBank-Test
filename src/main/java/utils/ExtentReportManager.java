package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Thread-safe ExtentReports singleton and ThreadLocal test logger.
 */
public final class ExtentReportManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST_THREAD_LOCAL = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            String reportPath = ConfigReader.get("report.path");
            Path parent = Paths.get(reportPath).getParent();
            if (parent != null) {
                try {
                    Files.createDirectories(parent);
                } catch (Exception ignored) {
                }
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("ParaBank QA Automation Report");
            spark.config().setReportName("ParaBank UI & API Regression");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "ParaBank Demo");
            extent.setSystemInfo("Browser", ConfigReader.get("browser"));
            extent.setSystemInfo("Headless", ConfigReader.get("headless"));
        }
        return extent;
    }

    public static void startTest(String testName, String description) {
        ExtentTest test = getExtent().createTest(testName, description);
        TEST_THREAD_LOCAL.set(test);
    }

    public static ExtentTest getTest() {
        return TEST_THREAD_LOCAL.get();
    }

    public static void removeTest() {
        TEST_THREAD_LOCAL.remove();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
