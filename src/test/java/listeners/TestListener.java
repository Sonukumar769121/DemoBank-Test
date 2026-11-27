package listeners;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.DriverFactory;
import utils.ExtentReportManager;
import utils.ScreenshotUtil;

/**
 * TestNG listener integrating Log4j2, failure screenshots, and ExtentReports.
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ISuite suite) {
        LOG.info("Starting TestNG Suite: {}", suite.getName());
        ExtentReportManager.getExtent();
    }

    @Override
    public void onFinish(ISuite suite) {
        LOG.info("Finished TestNG Suite: {}", suite.getName());
        ExtentReportManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        LOG.info("START TEST: {}", name);
        ExtentReportManager.startTest(name, desc != null ? desc : "");
        ExtentReportManager.getTest().assignCategory(result.getMethod().getGroups());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS TEST: {}", result.getMethod().getMethodName());
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.PASS, "Test passed successfully.");
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String name = result.getMethod().getMethodName();
        LOG.error("FAIL TEST: {} | Cause: {}", name,
                result.getThrowable() != null ? result.getThrowable().getMessage() : "Unknown");

        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.FAIL, result.getThrowable());

            if (DriverFactory.hasDriver()) {
                String path = ScreenshotUtil.captureScreenshot(DriverFactory.getDriver(), name);
                String base64 = ScreenshotUtil.captureBase64(DriverFactory.getDriver());
                if (base64 != null) {
                    ExtentReportManager.getTest().fail("Failure Screenshot",
                            MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
                }
                if (path != null) {
                    ExtentReportManager.getTest().info("Saved screenshot at: " + path);
                }
            }
        }
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP TEST: {}", result.getMethod().getMethodName());
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.SKIP,
                    result.getThrowable() != null ? result.getThrowable().getMessage() : "Test skipped / retried.");
        }
        ExtentReportManager.removeTest();
    }
}
