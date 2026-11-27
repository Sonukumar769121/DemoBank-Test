package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import utils.WaitUtils;

/**
 * Page Object for ParaBank Open New Account (openaccount.htm).
 */
public class OpenNewAccountPage extends BasePage {

    private final By accountTypeSelect = By.id("type");
    private final By fromAccountSelect = By.id("fromAccountId");
    private final By openNewAccountButton = By.cssSelector("input[value='Open New Account']");
    private final By openAccountResult = By.id("openAccountResult");
    private final By resultTitle = By.cssSelector("#openAccountResult h1.title");
    private final By newAccountIdLink = By.id("newAccountId");

    public OpenNewAccountPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens a new Checking or Savings account funded from the first available account.
     *
     * @param accountType "CHECKING" or "SAVINGS"
     * @return the newly generated account ID
     */
    public String openAccount(String accountType) {
        Select typeDropdown = WaitUtils.waitForDropdownPopulated(driver, accountTypeSelect);
        typeDropdown.selectByVisibleText(accountType.toUpperCase());

        WaitUtils.waitForDropdownPopulated(driver, fromAccountSelect);
        click(openNewAccountButton);

        WaitUtils.waitForVisible(driver, openAccountResult);
        return WaitUtils.waitForNonEmptyText(driver, newAccountIdLink);
    }

    public String getResultTitle() {
        return getText(resultTitle);
    }

    public String getNewAccountId() {
        return WaitUtils.waitForNonEmptyText(driver, newAccountIdLink);
    }
}
