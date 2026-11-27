package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.DataGenerator.CustomerData;
import utils.WaitUtils;

/**
 * Page Object for ParaBank Customer Registration (register.htm).
 */
public class RegisterPage extends BasePage {

    private final By firstNameInput = By.id("customer.firstName");
    private final By lastNameInput = By.id("customer.lastName");
    private final By streetInput = By.id("customer.address.street");
    private final By cityInput = By.id("customer.address.city");
    private final By stateInput = By.id("customer.address.state");
    private final By zipCodeInput = By.id("customer.address.zipCode");
    private final By phoneInput = By.id("customer.phoneNumber");
    private final By ssnInput = By.id("customer.ssn");
    private final By usernameInput = By.id("customer.username");
    private final By passwordInput = By.id("customer.password");
    private final By confirmPasswordInput = By.id("repeatedPassword");
    private final By registerButton = By.cssSelector("input[value='Register']");

    private final By welcomeTitle = By.cssSelector("#rightPanel h1.title");
    private final By confirmationParagraph = By.cssSelector("#rightPanel p");
    private final By usernameError = By.id("customer.username.errors");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        navigateToPath("/register.htm");
        WaitUtils.waitForVisible(driver, firstNameInput);
        return this;
    }

    public RegisterPage registerCustomer(CustomerData data) {
        type(firstNameInput, data.firstName());
        type(lastNameInput, data.lastName());
        type(streetInput, data.street());
        type(cityInput, data.city());
        type(stateInput, data.state());
        type(zipCodeInput, data.zipCode());
        type(phoneInput, data.phone());
        type(ssnInput, data.ssn());
        type(usernameInput, data.username());
        type(passwordInput, data.password());
        type(confirmPasswordInput, data.password());
        click(registerButton);
        WaitUtils.waitForAnyVisible(driver, confirmationParagraph, usernameError);
        return this;
    }

    public String getWelcomeTitle() {
        return getText(welcomeTitle);
    }

    public String getConfirmationMessage() {
        return getText(confirmationParagraph);
    }

    public boolean isUsernameErrorVisible() {
        return isDisplayed(usernameError);
    }
}
