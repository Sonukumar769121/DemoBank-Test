package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.ConfigReader;
import utils.WaitUtils;

import java.util.List;

/**
 * Shared base class for all ParaBank Page Objects providing explicit-wait
 * interactions and left-navigation shortcuts.
 */
public abstract class BasePage {

    protected final WebDriver driver;

    private final By registerLink = By.linkText("Register");
    private final By openNewAccountLink = By.linkText("Open New Account");
    private final By accountsOverviewLink = By.linkText("Accounts Overview");
    private final By transferFundsLink = By.linkText("Transfer Funds");
    private final By billPayLink = By.linkText("Bill Pay");
    private final By requestLoanLink = By.linkText("Request Loan");
    private final By logoutLink = By.linkText("Log Out");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected void click(By locator) {
        WaitUtils.waitForClickable(driver, locator).click();
    }

    protected void type(By locator, String text) {
        WebElement element = WaitUtils.waitForVisible(driver, locator);
        element.clear();
        if (text != null) {
            element.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return WaitUtils.waitForVisible(driver, locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    public void navigateToPath(String relativePath) {
        String baseUrl = ConfigReader.get("base.url");
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        String normalizedPath = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        driver.get(baseUrl + normalizedPath);
    }

    public RegisterPage goToRegister() {
        click(registerLink);
        return new RegisterPage(driver);
    }

    public OpenNewAccountPage goToOpenNewAccount() {
        click(openNewAccountLink);
        return new OpenNewAccountPage(driver);
    }

    public AccountsOverviewPage goToAccountsOverview() {
        click(accountsOverviewLink);
        return new AccountsOverviewPage(driver);
    }

    public TransferFundsPage goToTransferFunds() {
        click(transferFundsLink);
        return new TransferFundsPage(driver);
    }

    public BillPayPage goToBillPay() {
        click(billPayLink);
        return new BillPayPage(driver);
    }

    public RequestLoanPage goToRequestLoan() {
        click(requestLoanLink);
        return new RequestLoanPage(driver);
    }

    public LoginPage logout() {
        click(logoutLink);
        return new LoginPage(driver);
    }

    public boolean isLoggedIn() {
        return isDisplayed(logoutLink);
    }
}
