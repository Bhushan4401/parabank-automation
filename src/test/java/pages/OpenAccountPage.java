package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OpenAccountPage extends BasePage {

    private static final By TYPE = By.id("type");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By OPEN_BUTTON = By.cssSelector("#rightPanel input[value='Open New Account']");
    private static final By NEW_ACCOUNT_ID = By.id("newAccountId");

    public OpenAccountPage(WebDriver driver) {
        super(driver);
    }

    public OpenAccountPage open() {
        open("openaccount.htm");
        waitVisible(TYPE);
        waitForOptions(FROM_ACCOUNT, 1); // paisa kis account se katna hai: ajax se bharta hai
        return this;
    }

    /** type = "CHECKING" ya "SAVINGS". Naya account number return karta hai. */
    public String openAccount(String type) {
        selectByText(TYPE, type);
        click(OPEN_BUTTON);
        waitForHeading("Account Opened");
        return wait.withMessage("Naya account number nahi dikha").until(d -> {
            String id = d.findElement(NEW_ACCOUNT_ID).getText().trim();
            return id.isEmpty() ? null : id;
        });
    }
}
