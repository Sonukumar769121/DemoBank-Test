package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AccountsOverviewPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.DataGenerator.CustomerData;

/**
 * Automated UI tests for ParaBank Login module (valid and data-driven invalid flows).
 */
public class LoginTest extends BaseTest {

    @DataProvider(name = "invalidLoginCredentials")
    public Object[][] invalidLoginCredentials() {
        return new Object[][]{
                {ConfigReader.get("default.invalid.username"), ConfigReader.get("default.invalid.password"),
                        "non-existent user and invalid password"},
                {ConfigReader.get("default.username"), ConfigReader.get("default.invalid.password"),
                        "valid username with wrong password"},
                {"", "", "empty username and empty password"}
        };
    }

    /**
     * Verifies valid login by registering an isolated user, logging out,
     * and signing back in via the Login panel.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Verify valid login redirects to Accounts Overview")
    public void testValidLogin() {
        CustomerData customer = autoRegisterFreshCustomer();
        LoginPage loginPage = new LoginPage(getDriver()).logout();

        AccountsOverviewPage overviewPage = loginPage.loginExpectingSuccess(
                customer.username(), customer.password());

        Assert.assertTrue(overviewPage.isAccountsTableDisplayed(),
                "Accounts Overview table should be visible after valid login.");
        Assert.assertTrue(overviewPage.isLoggedIn(),
                "Log Out link should be visible after valid login.");
    }

    /**
     * Data-driven negative login test verifying error handling for invalid and empty credentials.
     */
    @Test(dataProvider = "invalidLoginCredentials",
            groups = {"negative", "regression"},
            description = "Verify login fails gracefully for invalid and empty credential combinations")
    public void testInvalidLoginDataDriven(String username, String password, String scenario) {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.loginExpectingFailure(username, password);

        Assert.assertFalse(loginPage.isLoggedIn(),
                "User must not be logged in for scenario: " + scenario);
        String error = loginPage.getErrorMessage();
        Assert.assertFalse(error.isEmpty(),
                "Error message should be displayed for invalid login scenario: " + scenario);
    }
}
