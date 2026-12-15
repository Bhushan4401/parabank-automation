package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.Payee;

public class BillPayPage extends BasePage {

    private static final By NAME = By.cssSelector("#rightPanel input[name='payee.name']");
    private static final By STREET = By.cssSelector("#rightPanel input[name='payee.address.street']");
    private static final By CITY = By.cssSelector("#rightPanel input[name='payee.address.city']");
    private static final By STATE = By.cssSelector("#rightPanel input[name='payee.address.state']");
    private static final By ZIP = By.cssSelector("#rightPanel input[name='payee.address.zipCode']");
    // phone field ka id/class har baar random hota hai, isliye sirf name se dhundte hain
    private static final By PHONE = By.cssSelector("#rightPanel input[name='payee.phoneNumber']");
    private static final By ACCOUNT = By.cssSelector("#rightPanel input[name='payee.accountNumber']");
    private static final By VERIFY = By.cssSelector("#rightPanel input[name='verifyAccount']");
    private static final By AMOUNT = By.cssSelector("#rightPanel input[name='amount']");
    private static final By FROM = By.cssSelector("#rightPanel select[name='fromAccountId']");
    private static final By SEND = By.cssSelector("#rightPanel input[value='Send Payment']");

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    public BillPayPage open() {
        open("billpay.htm");
        waitVisible(NAME);
        waitForOptions(FROM, 1);
        return this;
    }

    public BillPayPage fill(Payee p, String verifyAccount, String amount) {
        type(NAME, p.name);
        type(STREET, p.street);
        type(CITY, p.city);
        type(STATE, p.state);
        type(ZIP, p.zipCode);
        type(PHONE, p.phone);
        type(ACCOUNT, p.accountNumber);
        type(VERIFY, verifyAccount);
        type(AMOUNT, amount);
        return this;
    }

    public BillPayPage fromAccount(String accountId) {
        selectByText(FROM, accountId);
        return this;
    }

    public BillPayPage send() {
        click(SEND);
        return this;
    }

    /** Sab sahi bharke bhejta hai aur "Bill Payment Complete" aane tak ruka rehta hai. */
    public BillPayPage payBill(Payee p, String amount, String fromAccount) {
        fill(p, p.accountNumber, amount).fromAccount(fromAccount).send();
        waitForHeading("Bill Payment Complete");
        return this;
    }

    public BillPayPage waitForErrors() {
        waitForVisibleErrors();
        return this;
    }
}
