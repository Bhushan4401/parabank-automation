package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.Customer;

import java.util.List;

public class RegisterPage extends BasePage {

    public enum Result { SUCCESS, VALIDATION_ERROR, SERVER_ERROR }

    private static final By FIRST_NAME = By.id("customer.firstName");
    private static final By LAST_NAME = By.id("customer.lastName");
    private static final By STREET = By.id("customer.address.street");
    private static final By CITY = By.id("customer.address.city");
    private static final By STATE = By.id("customer.address.state");
    private static final By ZIP = By.id("customer.address.zipCode");
    private static final By PHONE = By.id("customer.phoneNumber");
    private static final By SSN = By.id("customer.ssn");
    private static final By USERNAME = By.id("customer.username");
    private static final By PASSWORD = By.id("customer.password");
    private static final By CONFIRM = By.id("repeatedPassword");
    private static final By REGISTER_BUTTON = By.cssSelector("#rightPanel input[value='Register']");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        open("register.htm");
        waitVisible(FIRST_NAME);
        return this;
    }

    public RegisterPage fillForm(Customer c, String confirmPassword) {
        type(FIRST_NAME, c.firstName);
        type(LAST_NAME, c.lastName);
        type(STREET, c.street);
        type(CITY, c.city);
        type(STATE, c.state);
        type(ZIP, c.zipCode);
        type(PHONE, c.phone);
        type(SSN, c.ssn);
        type(USERNAME, c.username);
        type(PASSWORD, c.password);
        type(CONFIRM, confirmPassword);
        return this;
    }

    public RegisterPage submit() {
        click(REGISTER_BUTTON);
        return this;
    }

    /** Submit ke baad jab tak koi saaf natija na aaye ruko. */
    public Result waitForResult() {
        return wait.withMessage("Register ke baad na success aaya na error").until(d -> {
            String h = heading();
            if (h.startsWith("Welcome")) {
                return Result.SUCCESS;
            }
            if (h.equals("Error!")) {
                return Result.SERVER_ERROR;
            }
            if (!fieldErrors().isEmpty()) {
                return Result.VALIDATION_ERROR;
            }
            return null;
        });
    }

    public List<String> fieldErrors() {
        return visibleTexts(By.cssSelector("#rightPanel span.error"));
    }
}
