package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.Money;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class OverviewPage extends BasePage {

    private static final By ACCOUNT_LINKS = By.cssSelector("#accountTable tbody tr td:first-child a");
    private static final By ROWS = By.cssSelector("#accountTable tbody tr");
    private static final By AJAX_ERROR = By.id("showError");

    public OverviewPage(WebDriver driver) {
        super(driver);
    }

    public OverviewPage open() {
        open("overview.htm");
        return waitUntilLoaded();
    }

    /** Table ajax se bharti hai, isliye jab tak account rows na aa jaye ruko. */
    public OverviewPage waitUntilLoaded() {
        waitForHeading("Accounts Overview");
        wait.withMessage("Accounts table nahi bhari (ya server error aaya)")
                .until(d -> isVisible(AJAX_ERROR) || !driver.findElements(ACCOUNT_LINKS).isEmpty());
        if (isVisible(AJAX_ERROR)) {
            throw new AssertionError("Accounts Overview pe server error aaya: " + rightPanelText());
        }
        return this;
    }

    public List<String> accountIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement link : driver.findElements(ACCOUNT_LINKS)) {
            ids.add(link.getText().trim());
        }
        return ids;
    }

    public double balanceOf(String accountId) {
        for (WebElement row : driver.findElements(ROWS)) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 2 && cells.get(0).getText().trim().equals(accountId)) {
                return Money.parse(cells.get(1).getText());
            }
        }
        throw new NoSuchElementException("Account " + accountId + " overview me nahi mila");
    }

    /** Neeche wali "Total" row ka balance. */
    public double totalBalance() {
        List<WebElement> rows = driver.findElements(ROWS);
        WebElement last = rows.get(rows.size() - 1);
        return Money.parse(last.findElements(By.tagName("td")).get(1).getText());
    }

    public double sumOfAccountBalances() {
        double sum = 0;
        for (String id : accountIds()) {
            sum += balanceOf(id);
        }
        return sum;
    }

    public void openAccount(String accountId) {
        click(By.cssSelector("#accountTable a[href*='activity.htm'][href$='" + accountId + "']"));
    }
}
