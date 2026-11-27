package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import utils.WaitUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for ParaBank Accounts Overview (overview.htm).
 */
public class AccountsOverviewPage extends BasePage {

    private final By accountTable = By.id("accountTable");
    private final By accountLinks = By.cssSelector("#accountTable tbody tr td a");
    private final By accountRows = By.cssSelector("#accountTable tbody tr");
    private final By pageHeading = By.cssSelector("#rightPanel h1.title");

    public AccountsOverviewPage(WebDriver driver) {
        super(driver);
    }

    public AccountsOverviewPage waitForAccountsLoaded() {
        WaitUtils.waitForVisible(driver, accountTable);
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")))
                .until(d -> !d.findElements(accountLinks).isEmpty());
        return this;
    }

    public boolean isAccountsTableDisplayed() {
        return isDisplayed(accountTable);
    }

    public String getPageHeading() {
        return getText(pageHeading);
    }

    public List<String> getAccountIds() {
        waitForAccountsLoaded();
        List<String> ids = new ArrayList<>();
        for (WebElement link : driver.findElements(accountLinks)) {
            String text = link.getText().trim();
            if (!text.isEmpty()) {
                ids.add(text);
            }
        }
        return ids;
    }

    /**
     * Reads and parses the current balance for the specified account ID as BigDecimal.
     */
    public BigDecimal getAccountBalance(String accountId) {
        waitForAccountsLoaded();
        List<WebElement> rows = driver.findElements(accountRows);
        for (WebElement row : rows) {
            List<WebElement> links = row.findElements(By.tagName("a"));
            if (!links.isEmpty() && links.get(0).getText().trim().equals(accountId)) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (cells.size() >= 2) {
                    String rawBalance = cells.get(1).getText().trim()
                            .replace("$", "")
                            .replace(",", "");
                    return new BigDecimal(rawBalance);
                }
            }
        }
        throw new IllegalStateException("Account ID not found in Accounts Overview table: " + accountId);
    }
}
