package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.RegisterPage;
import utils.DataGenerator;
import utils.DataGenerator.CustomerData;

/**
 * Automated UI tests for ParaBank Customer Registration module.
 */
public class RegisterTest extends BaseTest {

    /**
     * Verifies that a new customer can register using a unique timestamp-based username
     * and is automatically signed in after registration.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Register a new customer with a unique timestamp-based username")
    public void testRegisterUniqueUser() {
        CustomerData customer = DataGenerator.createUniqueCustomer();
        log.info("Registering customer with unique username: {}", customer.username());

        RegisterPage registerPage = new RegisterPage(getDriver()).open();
        registerPage.registerCustomer(customer);

        Assert.assertFalse(registerPage.isUsernameErrorVisible(),
                "Username collision error should not appear for timestamp-based username: " + customer.username());
        Assert.assertEquals(registerPage.getWelcomeTitle(), "Welcome " + customer.username(),
                "Welcome heading did not match registered username.");
        Assert.assertTrue(registerPage.getConfirmationMessage().contains("Your account was created successfully"),
                "Unexpected registration confirmation text: " + registerPage.getConfirmationMessage());
        Assert.assertTrue(registerPage.isLoggedIn(),
                "User should be logged in automatically after successful registration.");
    }
}
