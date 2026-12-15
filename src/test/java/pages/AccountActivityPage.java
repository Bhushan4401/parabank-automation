package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.Money;

public class AccountActivityPage extends BasePage {

    private static final By ACCOUNT_ID = By.id("accountId");
    private static final By ACCOUNT_TYPE = By.id("accountType");
    private static final By BALANCE = By.id("balance");
    private static final By MONTH = By.id("month");
    private static final By TRANSACTION_TYPE = By.id("transactionType");
    private static final By GO_BUTTON = By.cssSelector("#rightPanel input[value='Go']");
    private static final By ERROR_BOX = By.id("error");

    public AccountActivityPage(WebDriver driver) {
        super(driver);
    }

    /** Link click karke aane ke baad details load hone ka intezaar. */
    public AccountActivityPage waitUntilLoaded() {
        waitForHeading("Account Details");
        waitVisible(ACCOUNT_ID);
        wait.withMessage("Account details load nahi hui")
                .until(d -> !d.findElement(ACCOUNT_ID).getText().trim().isEmpty()
                        && !d.findElement(BALANCE).getText().trim().isEmpty());
        return this;
    }

    public String accountId() {
        return textOf(ACCOUNT_ID);
    }

    public String accountType() {
        return textOf(ACCOUNT_TYPE);
    }

    public double balance() {
        return Money.parse(textOf(BALANCE));
    }

    /** Month = All, Type = All, Go dabao. */
    public AccountActivityPage filterAll() {
        waitForOptionsReady();
        selectByText(MONTH, "All");
        selectByText(TRANSACTION_TYPE, "All");
        click(GO_BUTTON);
        waitForAjaxIdle();
        return this;
    }

    public boolean isErrorShown() {
        return isVisible(ERROR_BOX);
    }

    private void waitForOptionsReady() {
        waitForOptions(MONTH, 1);
        waitForOptions(TRANSACTION_TYPE, 1);
    }
}
