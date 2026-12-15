package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.Customer;

/** "Forgot login info?" page. */
public class LookupPage extends BasePage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By STREET = By.id("address.street");
    private static final By CITY = By.id("address.city");
    private static final By STATE = By.id("address.state");
    private static final By ZIP = By.id("address.zipCode");
    private static final By SSN = By.id("ssn");
    private static final By SUBMIT = By.cssSelector("#rightPanel input[value='Find My Login Info']");

    public LookupPage(WebDriver driver) {
        super(driver);
    }

    public LookupPage open() {
        open("lookup.htm");
        waitVisible(FIRST_NAME);
        return this;
    }

    public LookupPage findLogin(Customer c) {
        type(FIRST_NAME, c.firstName);
        type(LAST_NAME, c.lastName);
        type(STREET, c.street);
        type(CITY, c.city);
        type(STATE, c.state);
        type(ZIP, c.zipCode);
        type(SSN, c.ssn);
        click(SUBMIT);
        return this;
    }
}
