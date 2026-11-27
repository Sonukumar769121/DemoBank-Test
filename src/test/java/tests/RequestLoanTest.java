package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.RequestLoanPage;
import utils.ConfigReader;

/**
 * Automated UI tests for ParaBank Request Loan module (Approved and Denied paths).
 */
public class RequestLoanTest extends BaseTest {

    /**
     * Applies for a small loan covered by available funds and down payment,
     * verifying the loan status is Approved and a new loan account ID is created.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Verify eligible loan application is Approved with a new loan account ID")
    public void testRequestLoanApproved() {
        autoRegisterFreshCustomer();

        RequestLoanPage loanPage = new RequestLoanPage(getDriver())
                .goToRequestLoan()
                .applyForLoan(
                        ConfigReader.get("loan.approved.amount"),
                        ConfigReader.get("loan.approved.downpayment"));

        String status = loanPage.getLoanStatus();
        Assert.assertEquals(status.toLowerCase(), "approved",
                "Expected loan status 'Approved' for configured low loan amount, got: " + status);
        String loanAccountId = loanPage.getNewLoanAccountId();
        Assert.assertTrue(loanAccountId.matches("\\d+"),
                "Approved loan should generate a numeric loan account ID, got: " + loanAccountId);
    }

    /**
     * Applies for an excessive loan with minimal down payment and verifies the status is Denied.
     */
    @Test(groups = {"negative", "regression"},
            description = "Verify excessive loan application with insufficient funds is Denied")
    public void testRequestLoanDenied() {
        autoRegisterFreshCustomer();

        RequestLoanPage loanPage = new RequestLoanPage(getDriver())
                .goToRequestLoan()
                .applyForLoan(
                        ConfigReader.get("loan.denied.amount"),
                        ConfigReader.get("loan.denied.downpayment"));

        String status = loanPage.getLoanStatus();
        Assert.assertEquals(status.toLowerCase(), "denied",
                "Expected loan status 'Denied' for excessive loan amount, got: " + status);
        Assert.assertTrue(loanPage.isLoanDenialMessageVisible(),
                "Denial explanation message should be displayed when loan is denied.");
    }
}
