package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountsOverviewPage;
import pages.OpenNewAccountPage;
import pages.TransferFundsPage;

import java.math.BigDecimal;
import java.util.List;

/**
 * Automated UI tests for ParaBank Transfer Funds module.
 */
public class TransferFundsTest extends BaseTest {

    /**
     * Transfers funds between two accounts owned by an isolated customer
     * and validates confirmation details as well as updated account balances.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Transfer funds between accounts and verify confirmation and balance updates")
    public void testTransferFundsAndVerifyBalances() {
        autoRegisterFreshCustomer();

        OpenNewAccountPage openAccountPage = new OpenNewAccountPage(getDriver()).goToOpenNewAccount();
        String destinationAccountId = openAccountPage.openAccount("SAVINGS");

        AccountsOverviewPage overviewPage = openAccountPage.goToAccountsOverview();
        List<String> accounts = overviewPage.getAccountIds();
        Assert.assertTrue(accounts.size() >= 2,
                "Customer must have at least two accounts to perform an internal transfer.");

        String sourceAccountId = accounts.stream()
                .filter(id -> !id.equals(destinationAccountId))
                .findFirst()
                .orElseThrow();

        BigDecimal sourceBalanceBefore = overviewPage.getAccountBalance(sourceAccountId);
        BigDecimal destBalanceBefore = overviewPage.getAccountBalance(destinationAccountId);
        BigDecimal transferAmount = new BigDecimal("25.00");

        TransferFundsPage transferPage = overviewPage.goToTransferFunds()
                .transfer("25.00", sourceAccountId, destinationAccountId);

        Assert.assertTrue(transferPage.isTransferComplete(),
                "Transfer completion container should be displayed.");
        Assert.assertEquals(transferPage.getResultTitle(), "Transfer Complete!",
                "Unexpected transfer result title.");
        Assert.assertEquals(transferPage.getFromAccountResult(), sourceAccountId,
                "Confirmation source account ID mismatch.");
        Assert.assertEquals(transferPage.getToAccountResult(), destinationAccountId,
                "Confirmation destination account ID mismatch.");
        Assert.assertTrue(transferPage.getTransferredAmountText().contains("25"),
                "Confirmation amount text did not reflect transferred amount: "
                        + transferPage.getTransferredAmountText());

        AccountsOverviewPage postTransferOverview = transferPage.goToAccountsOverview();
        BigDecimal sourceBalanceAfter = postTransferOverview.getAccountBalance(sourceAccountId);
        BigDecimal destBalanceAfter = postTransferOverview.getAccountBalance(destinationAccountId);

        Assert.assertEquals(sourceBalanceAfter.compareTo(sourceBalanceBefore.subtract(transferAmount)), 0,
                String.format("Source account %s balance expected %s after transfer, but was %s",
                        sourceAccountId, sourceBalanceBefore.subtract(transferAmount), sourceBalanceAfter));
        Assert.assertEquals(destBalanceAfter.compareTo(destBalanceBefore.add(transferAmount)), 0,
                String.format("Destination account %s balance expected %s after transfer, but was %s",
                        destinationAccountId, destBalanceBefore.add(transferAmount), destBalanceAfter));
    }
}
