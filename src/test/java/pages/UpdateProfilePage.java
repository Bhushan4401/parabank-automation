package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UpdateProfilePage extends BasePage {

    private static final By FIRST_NAME = By.id("customer.firstName");
    private static final By CITY = By.id("customer.address.city");
    private static final By STATE = By.id("customer.address.state");
    private static final By PHONE = By.id("customer.phoneNumber");
    private static final By UPDATE_BUTTON = By.cssSelector("#rightPanel input[value='Update Profile']");

    public UpdateProfilePage(WebDriver driver) {
        super(driver);
    }

    /** Form me purana data ajax se aata hai; jab tak first name na bhare ruko. */
    public UpdateProfilePage open() {
        open("updateprofile.htm");
        waitVisible(FIRST_NAME);
        wait.withMessage("Profile ka data form me nahi aaya")
                .until(d -> !valueOf(FIRST_NAME).isEmpty());
        return this;
    }

    public String firstName() {
        return valueOf(FIRST_NAME);
    }

    public String city() {
        return valueOf(CITY);
    }

    public String state() {
        return valueOf(STATE);
    }

    public String phone() {
        return valueOf(PHONE);
    }

    public UpdateProfilePage changeContact(String city, String state, String phone) {
        type(CITY, city);
        type(STATE, state);
        type(PHONE, phone);
        return this;
    }

    public UpdateProfilePage clearFirstName() {
        type(FIRST_NAME, "");
        return this;
    }

    public UpdateProfilePage clickUpdate() {
        click(UPDATE_BUTTON);
        return this;
    }

    private String valueOf(By by) {
        String value = waitVisible(by).getDomProperty("value");
        return value == null ? "" : value.trim();
    }
}
