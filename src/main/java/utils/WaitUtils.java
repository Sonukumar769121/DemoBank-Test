package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit wait utilities wrapping WebDriverWait and ExpectedConditions.
 * Avoids Thread.sleep across the framework.
 */
public final class WaitUtils {

    private WaitUtils() {
    }

    private static WebDriverWait getWait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")));
    }

    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static boolean waitForTextPresent(WebDriver driver, By locator, String expectedText) {
        return getWait(driver).until(ExpectedConditions.textToBePresentInElementLocated(locator, expectedText));
    }

    public static String waitForNonEmptyText(WebDriver driver, By locator) {
        return getWait(driver).until(d -> {
            WebElement el = d.findElement(locator);
            if (!el.isDisplayed()) {
                return null;
            }
            String text = el.getText().trim();
            return text.isEmpty() ? null : text;
        });
    }

    /**
     * Waits until an HTML &lt;select&gt; element is populated with at least one option.
     * Essential for ParaBank pages where dropdowns load asynchronously via AngularJS XHR.
     */
    public static Select waitForDropdownPopulated(WebDriver driver, By selectLocator) {
        return getWait(driver).until(d -> {
            WebElement selectEl = d.findElement(selectLocator);
            if (!selectEl.isDisplayed()) {
                return null;
            }
            Select select = new Select(selectEl);
            List<WebElement> options = select.getOptions();
            return (options != null && !options.isEmpty()) ? select : null;
        });
    }

    /**
     * Waits until at least one of the provided locators becomes visible on the page.
     */
    public static void waitForAnyVisible(WebDriver driver, By first, By second) {
        getWait(driver).until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(first),
                ExpectedConditions.visibilityOfElementLocated(second)
        ));
    }

    public static void waitForInvisibility(WebDriver driver, By locator) {
        getWait(driver).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }
}
