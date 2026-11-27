package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitUtils;

/**
 * Page Object for ParaBank Request Loan (requestloan.htm).
 */
public class RequestLoanPage extends BasePage {

    private final By loanAmountInput = By.id("amount");
    private final By downPaymentInput = By.id("downPayment");
    private final By fromAccountSelect = By.id("fromAccountId");
    private final By applyNowButton = By.cssSelector("input[value='Apply Now']");

    private final By loanResultContainer = By.id("requestLoanResult");
    private final By loanStatus = By.id("loanStatus");
    private final By newAccountId = By.id("newAccountId");
    private final By loanError = By.cssSelector("#loanRequestDenied p.error, #requestLoanError p.error");

    public RequestLoanPage(WebDriver driver) {
        super(driver);
    }

    public RequestLoanPage applyForLoan(String loanAmount, String downPayment) {
        WaitUtils.waitForDropdownPopulated(driver, fromAccountSelect);
        type(loanAmountInput, loanAmount);
        type(downPaymentInput, downPayment);
        click(applyNowButton);
        WaitUtils.waitForVisible(driver, loanResultContainer);
        return this;
    }

    public String getLoanStatus() {
        return WaitUtils.waitForNonEmptyText(driver, loanStatus);
    }

    public String getNewLoanAccountId() {
        return WaitUtils.waitForNonEmptyText(driver, newAccountId);
    }

    public boolean isLoanDenialMessageVisible() {
        return isDisplayed(loanError);
    }

    public String getLoanDenialMessage() {
        return getText(loanError);
    }
}
