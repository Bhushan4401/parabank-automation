package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RequestLoanPage extends BasePage {

    private static final By AMOUNT = By.id("amount");
    private static final By DOWN_PAYMENT = By.id("downPayment");
    private static final By FROM = By.id("fromAccountId");
    private static final By APPLY = By.cssSelector("#rightPanel input[value='Apply Now']");

    public RequestLoanPage(WebDriver driver) {
        super(driver);
    }

    public RequestLoanPage open() {
        open("requestloan.htm");
        waitVisible(AMOUNT);
        waitForOptions(FROM, 1);
        return this;
    }

    public RequestLoanPage apply(String loanAmount, String downPayment, String fromAccount) {
        type(AMOUNT, loanAmount);
        type(DOWN_PAYMENT, downPayment);
        selectByText(FROM, fromAccount);
        click(APPLY);
        waitForHeading("Loan Request Processed");
        return this;
    }
}
