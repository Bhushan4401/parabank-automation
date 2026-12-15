package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TransferPage extends BasePage {

    private static final By AMOUNT = By.id("amount");
    private static final By FROM = By.id("fromAccountId");
    private static final By TO = By.id("toAccountId");
    private static final By TRANSFER_BUTTON = By.cssSelector("#rightPanel input[value='Transfer']");

    public TransferPage(WebDriver driver) {
        super(driver);
    }

    /** minAccounts = kam se kam kitne accounts dropdown me aane chahiye. */
    public TransferPage open(int minAccounts) {
        open("transfer.htm");
        waitVisible(AMOUNT);
        waitForOptions(FROM, minAccounts);
        waitForOptions(TO, minAccounts);
        return this;
    }

    public TransferPage transfer(String amount, String fromAccount, String toAccount) {
        type(AMOUNT, amount);
        selectByText(FROM, fromAccount);
        selectByText(TO, toAccount);
        click(TRANSFER_BUTTON);
        return this;
    }
}
