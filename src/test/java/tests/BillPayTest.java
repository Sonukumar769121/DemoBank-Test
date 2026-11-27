package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.BillPayPage;
import utils.DataGenerator;
import utils.DataGenerator.PayeeData;

import java.util.List;

/**
 * Automated UI tests for ParaBank Bill Pay positive and validation error scenarios.
 */
public class BillPayTest extends BaseTest {

    @DataProvider(name = "invalidBillPayAmounts")
    public Object[][] invalidBillPayAmounts() {
        return new Object[][]{
                {"abc", "non-numeric amount"},
                {"-50", "negative amount"}
        };
    }

    /**
     * Submits a valid bill payment and verifies the Bill Payment Complete confirmation.
     */
    @Test(groups = {"smoke", "regression"},
            description = "Verify valid bill payment succeeds with confirmation")
    public void testBillPayValidData() {
        autoRegisterFreshCustomer();
        PayeeData validPayee = DataGenerator.createSamplePayee("99887766", "15.00");

        BillPayPage billPayPage = new BillPayPage(getDriver())
                .goToBillPay()
                .sendPaymentExpectingSuccess(validPayee);

        Assert.assertTrue(billPayPage.isPaymentSuccessful(),
                "Bill payment confirmation should be displayed for valid payee data.");
        Assert.assertEquals(billPayPage.getResultTitle(), "Bill Payment Complete",
                "Unexpected Bill Pay confirmation heading.");
    }

    /**
     * Submits an empty Bill Pay form and verifies required-field validation errors are displayed.
     */
    @Test(groups = {"negative", "regression"},
            description = "Verify Bill Pay displays validation errors when submitted empty")
    public void testBillPayEmptyFormValidation() {
        autoRegisterFreshCustomer();

        BillPayPage billPayPage = new BillPayPage(getDriver())
                .goToBillPay()
                .submitEmptyFormExpectingErrors();

        Assert.assertFalse(billPayPage.isPaymentSuccessful(),
                "Empty Bill Pay submission must not succeed.");
        List<String> errors = billPayPage.getVisibleValidationErrors();
        Assert.assertFalse(errors.isEmpty(),
                "Expected required-field validation errors when submitting empty Bill Pay form.");
    }

    /**
     * Submits mismatched account and verify-account numbers and verifies validation error occurs.
     */
    @Test(groups = {"negative", "regression"},
            description = "Verify Bill Pay rejects mismatched payee account numbers")
    public void testBillPayMismatchedAccountNumbers() {
        autoRegisterFreshCustomer();
        PayeeData mismatchedPayee = new PayeeData(
                "City Water",
                "200 Main St",
                "Boston",
                "MA",
                "02108",
                "6175550199",
                "123456",
                "654321",
                "20.00"
        );

        BillPayPage billPayPage = new BillPayPage(getDriver())
                .goToBillPay()
                .sendPaymentExpectingValidationErrors(mismatchedPayee);

        Assert.assertFalse(billPayPage.isPaymentSuccessful(),
                "Bill Pay must not succeed when payee account numbers do not match.");
        List<String> errors = billPayPage.getVisibleValidationErrors();
        Assert.assertFalse(errors.isEmpty(),
                "Expected account mismatch validation error message.");
        Assert.assertTrue(errors.stream().anyMatch(msg -> msg.toLowerCase().contains("match")),
                "Expected validation error mentioning account mismatch, got: " + errors);
    }

    /**
     * Submits invalid bill payment amounts (non-numeric, negative) and verifies rejection.
     */
    @Test(dataProvider = "invalidBillPayAmounts",
            groups = {"negative", "regression"},
            description = "Verify Bill Pay rejects non-numeric and negative amounts")
    public void testBillPayInvalidAmounts(String amount, String scenario) {
        autoRegisterFreshCustomer();
        PayeeData invalidAmountPayee = DataGenerator.createSamplePayee("11223344", amount);

        BillPayPage billPayPage = new BillPayPage(getDriver())
                .goToBillPay()
                .sendPaymentExpectingValidationErrors(invalidAmountPayee);

        Assert.assertFalse(billPayPage.isPaymentSuccessful(),
                "Bill Pay must not succeed for " + scenario + " (" + amount + ").");
        List<String> errors = billPayPage.getVisibleValidationErrors();
        Assert.assertFalse(errors.isEmpty(),
                "Expected validation error for " + scenario + " (" + amount + ").");
    }
}
