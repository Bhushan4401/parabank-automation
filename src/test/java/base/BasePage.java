package base;

import config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Saare pages ka common code. Yaha koi Thread.sleep nahi hai, sab kuch explicit wait se chalta hai.
 */
public abstract class BasePage {

    /** Har page ka main heading (ParaBank me sab pages ka h1 class "title" hai). */
    protected static final By HEADING = By.cssSelector("#rightPanel h1.title");
    protected static final By RIGHT_PANEL = By.id("rightPanel");
    protected static final By LOGOUT_LINK = By.cssSelector("#leftPanel a[href*='logout.htm']");
    protected static final By LOGIN_PANEL = By.id("loginPanel");
    protected static final By VISIBLE_ERRORS = By.cssSelector("#rightPanel span.error, #rightPanel p.error");

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new Waiter(driver, null);
    }

    /**
     * Wait jisme withMessage() har baar naya wait banata hai. Isse ek jagah ka message
     * dusri jagah ke timeout me galti se nahi aata.
     */
    private static final class Waiter extends WebDriverWait {
        private final WebDriver webDriver;

        Waiter(WebDriver webDriver, String message) {
            super(webDriver, Duration.ofSeconds(Config.TIMEOUT_SECONDS));
            this.webDriver = webDriver;
            pollingEvery(Duration.ofMillis(250));
            ignoring(StaleElementReferenceException.class);
            if (message != null) {
                super.withMessage(message);
            }
        }

        @Override
        public WebDriverWait withMessage(String message) {
            return new Waiter(webDriver, message);
        }
    }

    // ---------- navigation ----------

    protected void open(String path) {
        driver.get(Config.url(path));
    }

    // ---------- actions ----------

    protected WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(by));
        try {
            scrollIntoView(element);
            element.click();
        } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
            // page beech me refresh/overlay aaya: JS click se dobara
            WebElement fresh = wait.until(ExpectedConditions.presenceOfElementLocated(by));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", fresh);
        }
    }

    protected void type(By by, String text) {
        WebElement element = waitVisible(by);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected void selectByText(By by, String visibleText) {
        new Select(waitVisible(by)).selectByVisibleText(visibleText);
    }

    /** Ajax se bharne wale dropdown ke liye: jab tak kam se kam n options na aa jaye ruko. */
    protected void waitForOptions(By by, int minimum) {
        wait.until(d -> new Select(d.findElement(by)).getOptions().size() >= minimum);
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    /** jQuery ke saare ajax calls khatam hone tak ruko. */
    protected void waitForAjaxIdle() {
        wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d)
                .executeScript("return (typeof jQuery === 'undefined') || jQuery.active === 0;")));
    }

    // ---------- reading ----------

    protected String textOf(By by) {
        return waitVisible(by).getText().trim();
    }

    protected boolean isVisible(By by) {
        try {
            for (WebElement e : driver.findElements(by)) {
                if (e.isDisplayed()) {
                    return true;
                }
            }
        } catch (StaleElementReferenceException ignored) {
            return false;
        }
        return false;
    }

    /** Sirf screen pe dikhne wale, khali nahi wale texts. */
    protected List<String> visibleTexts(By by) {
        List<String> texts = new ArrayList<>();
        try {
            for (WebElement e : driver.findElements(by)) {
                if (e.isDisplayed() && !e.getText().trim().isEmpty()) {
                    texts.add(e.getText().trim());
                }
            }
        } catch (StaleElementReferenceException ignored) {
            // list agle poll me dobara aayegi
        }
        return texts;
    }

    // ---------- common page info ----------

    /** Abhi screen pe jo main heading dikh rahi hai uska text (khali string agar koi nahi). */
    public String heading() {
        List<String> texts = visibleTexts(HEADING);
        return texts.isEmpty() ? "" : texts.get(0);
    }

    public void waitForHeading(String expectedPart) {
        try {
            wait.until(d -> heading().contains(expectedPart));
        } catch (TimeoutException e) {
            throw new AssertionError("Heading me '" + expectedPart + "' nahi aaya. Abhi heading: '" + heading()
                    + "'. Page text: " + safeRightPanelText(), e);
        }
    }

    /** Right panel me in texts me se koi ek aane tak ruko. */
    public void waitForPanelText(String... anyOf) {
        try {
            wait.until(d -> {
                String text = rightPanelText();
                for (String expected : anyOf) {
                    if (text.contains(expected)) {
                        return true;
                    }
                }
                return false;
            });
        } catch (TimeoutException e) {
            throw new AssertionError("Page pe ye text nahi aaya: " + Arrays.toString(anyOf)
                    + ". Page text: " + safeRightPanelText(), e);
        }
    }

    /** Koi validation error screen pe dikhne tak ruko. */
    public void waitForVisibleErrors() {
        try {
            wait.until(d -> !visibleErrors().isEmpty());
        } catch (TimeoutException e) {
            throw new AssertionError("Koi validation error nahi dikha. Page text: " + safeRightPanelText(), e);
        }
    }

    private String safeRightPanelText() {
        try {
            String text = rightPanelText().replaceAll("\\s+", " ");
            return text.length() > 250 ? text.substring(0, 250) + "..." : text;
        } catch (Exception e) {
            return "(page text nahi mila)";
        }
    }

    public String rightPanelText() {
        return driver.findElement(RIGHT_PANEL).getText();
    }

    public List<String> visibleErrors() {
        return visibleTexts(VISIBLE_ERRORS);
    }

    public boolean isLoggedIn() {
        return isVisible(LOGOUT_LINK);
    }

    public void waitUntilLoggedIn() {
        wait.withMessage("'Log Out' link nahi dikha, matlab login nahi hua").until(d -> isLoggedIn());
    }

    public void logout() {
        click(LOGOUT_LINK);
        waitVisible(LOGIN_PANEL);
    }

    public String welcomeText() {
        return textOf(By.cssSelector("#leftPanel p.smallText"));
    }
}
