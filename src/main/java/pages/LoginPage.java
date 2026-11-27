package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WaitUtils;

/**
 * Page Object for ParaBank Home / Login panel (index.htm).
 */
public class LoginPage extends BasePage {

    private final By loginPanel = By.id("loginPanel");
    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginButton = By.cssSelector("input[value='Log In']");
    private final By errorMessage = By.cssSelector("#rightPanel p.error");
    private final By pageHeading = By.cssSelector("#rightPanel h1.title");
    private final By logoutLink = By.linkText("Log Out");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        navigateToPath("/index.htm");
        WaitUtils.waitForVisible(driver, loginPanel);
        return this;
    }

    public void enterCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
    }

    public AccountsOverviewPage loginExpectingSuccess(String username, String password) {
        enterCredentials(username, password);
        WaitUtils.waitForVisible(driver, logoutLink);
        return new AccountsOverviewPage(driver);
    }

    public LoginPage loginExpectingFailure(String username, String password) {
        enterCredentials(username, password);
        WaitUtils.waitForVisible(driver, errorMessage);
        return this;
    }

    public boolean isLoginPanelVisible() {
        return isDisplayed(loginPanel) && isDisplayed(usernameInput);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public String getPageHeading() {
        return getText(pageHeading);
    }
}
