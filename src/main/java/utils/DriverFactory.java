package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Thread-safe WebDriver factory backed by ThreadLocal for parallel TestNG execution.
 * Uses Selenium 4's built-in Selenium Manager to resolve browser drivers automatically.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverFactory() {
    }

    /**
     * Initializes a WebDriver instance for the current thread using configured browser and headless mode.
     */
    public static void initDriver() {
        if (DRIVER_THREAD_LOCAL.get() != null) {
            return;
        }

        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");
        int pageLoadSeconds = ConfigReader.getInt("page.load.timeout.seconds");

        LOG.info("Initializing WebDriver [browser={}, headless={}] on thread {}",
                browser, headless, Thread.currentThread().getId());

        WebDriver driver;
        switch (browser) {
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                driver = new FirefoxDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080", "--disable-gpu");
                }
                driver = new EdgeDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--remote-allow-origins=*", "--no-sandbox", "--disable-dev-shm-usage");
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080", "--disable-gpu");
                }
                driver = new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Supported values: chrome, firefox, edge");
        }

        if (!headless) {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadSeconds));
        DRIVER_THREAD_LOCAL.set(driver);
    }

    /**
     * Returns the WebDriver bound to the current thread.
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver is not initialized for current thread.");
        }
        return driver;
    }

    /**
     * Returns true if a WebDriver instance is currently bound to this thread.
     */
    public static boolean hasDriver() {
        return DRIVER_THREAD_LOCAL.get() != null;
    }

    /**
     * Quits the current thread's WebDriver and clears the ThreadLocal reference.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                LOG.warn("Error while quitting WebDriver: {}", e.getMessage());
            } finally {
                DRIVER_THREAD_LOCAL.remove();
            }
        }
    }
}
