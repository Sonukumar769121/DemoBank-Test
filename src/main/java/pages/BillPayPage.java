package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import utils.DataGenerator.PayeeData;
import utils.WaitUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for ParaBank Bill Pay (billpay.htm).
 */
public class BillPayPage extends BasePage {

    private final By payeeNameInput = By.name("payee.name");
    private final By streetInput = By.name("payee.address.street");
    private final By cityInput = By.name("payee.address.city");
    private final By stateInput = By.name("payee.address.state");
    private final By zipCodeInput = By.name("payee.address.zipCode");
    private final By phoneInput = By.name("payee.phoneNumber");
    private final By accountNumberInput = By.name("payee.accountNumber");
    private final By verifyAccountInput = By.name("verifyAccount");
    private final By amountInput = By.name("amount");
    private final By fromAccountSelect = By.name("fromAccountId");
    private final By sendPaymentButton = By.cssSelector("input[value='Send Payment']");

    private final By billpayResult = By.id("billpayResult");
    private final By resultTitle = By.cssSelector("#billpayResult h1.title");
    private final By validationErrors = By.cssSelector(
            "#billpayForm span.error, #billpayError p.error, #rightPanel p.error");

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    public void fillPayeeForm(PayeeData payee) {
        WaitUtils.waitForDropdownPopulated(driver, fromAccountSelect);
        type(payeeNameInput, payee.name());
        type(streetInput, payee.street());
        type(cityInput, payee.city());
        type(stateInput, payee.state());
        type(zipCodeInput, payee.zipCode());
        type(phoneInput, payee.phone());
        type(accountNumberInput, payee.accountNumber());
        type(verifyAccountInput, payee.verifyAccountNumber());
        type(amountInput, payee.amount());
    }

    public BillPayPage sendPaymentExpectingSuccess(PayeeData payee) {
        fillPayeeForm(payee);
        click(sendPaymentButton);
        WaitUtils.waitForVisible(driver, billpayResult);
        return this;
    }

    public BillPayPage submitEmptyFormExpectingErrors() {
        WaitUtils.waitForDropdownPopulated(driver, fromAccountSelect);
        click(sendPaymentButton);
        waitForValidationErrors();
        return this;
    }

    public BillPayPage sendPaymentExpectingValidationErrors(PayeeData payee) {
        fillPayeeForm(payee);
        click(sendPaymentButton);
        waitForValidationErrors();
        return this;
    }

    private void waitForValidationErrors() {
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")))
                .until(d -> !collectVisibleErrors(d).isEmpty() || isDisplayed(billpayResult));
    }

    private List<String> collectVisibleErrors(WebDriver d) {
        List<String> messages = new ArrayList<>();
        for (WebElement el : d.findElements(validationErrors)) {
            if (el.isDisplayed()) {
                String text = el.getText().trim();
                if (!text.isEmpty()) {
                    messages.add(text);
                }
            }
        }
        return messages;
    }

    public List<String> getVisibleValidationErrors() {
        return collectVisibleErrors(driver);
    }

    public boolean isPaymentSuccessful() {
        return isDisplayed(billpayResult);
    }

    public String getResultTitle() {
        return getText(resultTitle);
    }
}
