package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import utils.WaitUtils;

/**
 * Page Object for ParaBank Transfer Funds (transfer.htm).
 */
public class TransferFundsPage extends BasePage {

    private final By amountInput = By.id("amount");
    private final By fromAccountSelect = By.id("fromAccountId");
    private final By toAccountSelect = By.id("toAccountId");
    private final By transferButton = By.cssSelector("input[value='Transfer']");

    private final By resultContainer = By.id("showResult");
    private final By resultTitle = By.cssSelector("#showResult h1.title");
    private final By amountResult = By.id("amountResult");
    private final By fromAccountIdResult = By.id("fromAccountIdResult");
    private final By toAccountIdResult = By.id("toAccountIdResult");

    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    public TransferFundsPage transfer(String amount, String fromAccountId, String toAccountId) {
        type(amountInput, amount);
        Select fromSelect = WaitUtils.waitForDropdownPopulated(driver, fromAccountSelect);
        fromSelect.selectByVisibleText(fromAccountId);

        Select toSelect = WaitUtils.waitForDropdownPopulated(driver, toAccountSelect);
        toSelect.selectByVisibleText(toAccountId);

        click(transferButton);
        WaitUtils.waitForVisible(driver, resultContainer);
        return this;
    }

    public boolean isTransferComplete() {
        return isDisplayed(resultContainer);
    }

    public String getResultTitle() {
        return getText(resultTitle);
    }

    public String getTransferredAmountText() {
        return getText(amountResult);
    }

    public String getFromAccountResult() {
        return getText(fromAccountIdResult);
    }

    public String getToAccountResult() {
        return getText(toAccountIdResult);
    }
}
