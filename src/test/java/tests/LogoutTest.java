package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountsOverviewPage;
import pages.LoginPage;

/**
 * Automated UI tests for ParaBank Logout and session termination enforcement.
 */
public class LogoutTest extends BaseTest {

    /**
     * Logs out an authenticated customer and verifies direct navigation to protected
     * banking URLs is blocked without an active session.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Verify Logout terminates session and blocks direct access to protected pages")
    public void testLogoutAndVerifyProtectedPagesBlocked() {
        autoRegisterFreshCustomer();

        LoginPage loginPage = new LoginPage(getDriver()).logout();
        Assert.assertTrue(loginPage.isLoginPanelVisible(),
                "Login panel should be visible after logging out.");
        Assert.assertFalse(loginPage.isLoggedIn(),
                "Log Out link should not be present after logging out.");

        String[] protectedPaths = {"/overview.htm", "/transfer.htm", "/billpay.htm", "/requestloan.htm"};
        for (String path : protectedPaths) {
            loginPage.navigateToPath(path);
            Assert.assertFalse(loginPage.isLoggedIn(),
                    "Protected page " + path + " must not retain an authenticated session after logout.");
            Assert.assertFalse(new AccountsOverviewPage(getDriver()).isAccountsTableDisplayed(),
                    "Protected account data must not be accessible on " + path + " after logout.");
        }
    }
}
