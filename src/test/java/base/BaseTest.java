package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import pages.LoginPage;
import pages.RegisterPage;
import utils.DataGenerator;
import utils.DataGenerator.CustomerData;
import utils.DriverFactory;

/**
 * Base class for UI tests handling ThreadLocal WebDriver lifecycle
 * and isolated per-test customer auto-registration.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        new LoginPage(getDriver()).open();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Registers a brand-new unique customer so the current test executes
     * in isolation without relying on shared ParaBank demo state.
     */
    protected CustomerData autoRegisterFreshCustomer() {
        CustomerData customer = DataGenerator.createUniqueCustomer();
        log.info("Auto-registering isolated test customer: {}", customer.username());
        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.registerCustomer(customer);
        return customer;
    }
}
