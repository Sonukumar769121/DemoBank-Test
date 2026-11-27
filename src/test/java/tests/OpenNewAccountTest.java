package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountsOverviewPage;
import pages.OpenNewAccountPage;

import java.util.List;

/**
 * Automated UI tests for ParaBank Open New Account module.
 */
public class OpenNewAccountTest extends BaseTest {

    /**
     * Opens both a Savings and a Checking account for a newly registered customer
     * and verifies each generated account ID appears on Accounts Overview.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Open Savings and Checking accounts and verify generated account IDs")
    public void testOpenSavingsAndCheckingAccounts() {
        autoRegisterFreshCustomer();

        OpenNewAccountPage openAccountPage = new OpenNewAccountPage(getDriver()).goToOpenNewAccount();
        String savingsId = openAccountPage.openAccount("SAVINGS");

        Assert.assertEquals(openAccountPage.getResultTitle(), "Account Opened!",
                "Expected 'Account Opened!' confirmation after opening Savings account.");
        Assert.assertTrue(savingsId.matches("\\d+"),
                "Generated Savings account ID should be numeric, got: " + savingsId);

        openAccountPage = openAccountPage.goToOpenNewAccount();
        String checkingId = openAccountPage.openAccount("CHECKING");

        Assert.assertEquals(openAccountPage.getResultTitle(), "Account Opened!",
                "Expected 'Account Opened!' confirmation after opening Checking account.");
        Assert.assertTrue(checkingId.matches("\\d+"),
                "Generated Checking account ID should be numeric, got: " + checkingId);
        Assert.assertNotEquals(checkingId, savingsId,
                "Newly opened Checking account ID should differ from Savings account ID.");

        AccountsOverviewPage overviewPage = openAccountPage.goToAccountsOverview();
        List<String> accountIds = overviewPage.getAccountIds();
        Assert.assertTrue(accountIds.contains(savingsId),
                "Accounts Overview should list new Savings account ID: " + savingsId);
        Assert.assertTrue(accountIds.contains(checkingId),
                "Accounts Overview should list new Checking account ID: " + checkingId);
    }
}
