package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class FindTransactionsPage extends BasePage {

    private static final By ACCOUNT = By.id("accountId");
    private static final By TRANSACTION_ID = By.id("transactionId");
    private static final By FIND_BY_ID = By.id("findById");
    private static final By AMOUNT = By.id("amount");
    private static final By FIND_BY_AMOUNT = By.id("findByAmount");
    private static final By ROWS = By.cssSelector("#transactionTable tbody tr");
    private static final By DESCRIPTION_LINK = By.cssSelector("#transactionTable tbody tr td:nth-child(2) a");

    public FindTransactionsPage(WebDriver driver) {
        super(driver);
    }

    public FindTransactionsPage open() {
        open("findtrans.htm");
        waitVisible(ACCOUNT);
        waitForOptions(ACCOUNT, 1);
        return this;
    }

    public FindTransactionsPage findByAmount(String accountId, String amount) {
        selectByText(ACCOUNT, accountId);
        type(AMOUNT, amount);
        click(FIND_BY_AMOUNT);
        waitForResults();
        return this;
    }

    public FindTransactionsPage findById(String accountId, String transactionId) {
        selectByText(ACCOUNT, accountId);
        type(TRANSACTION_ID, transactionId);
        click(FIND_BY_ID);
        waitForResults();
        return this;
    }

    private void waitForResults() {
        waitForHeading("Transaction Results");
        wait.withMessage("Transaction results table me koi row nahi aayi")
                .until(d -> !driver.findElements(ROWS).isEmpty());
    }

    public List<WebElement> resultRows() {
        return driver.findElements(ROWS);
    }

    public void openFirstTransaction() {
        click(DESCRIPTION_LINK);
        waitForHeading("Transaction Details");
    }

    public String firstRowText() {
        return resultRows().get(0).getText();
    }
}
