package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public enum Result { LOGGED_IN, ERROR }

    private static final By USERNAME = By.cssSelector("#loginPanel input[name='username']");
    private static final By PASSWORD = By.cssSelector("#loginPanel input[name='password']");
    private static final By LOGIN_BUTTON = By.cssSelector("#loginPanel input[value='Log In']");
    private static final By ERROR_MESSAGE = By.cssSelector("#rightPanel p.error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        open("index.htm");
        waitVisible(USERNAME);
        return this;
    }

    public LoginPage login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
        return this;
    }

    public Result waitForResult() {
        return wait.withMessage("Login ke baad na Overview aaya na error").until(d -> {
            String h = heading();
            if (h.contains("Accounts Overview")) {
                return Result.LOGGED_IN;
            }
            if (h.equals("Error!")) {
                return Result.ERROR;
            }
            return null;
        });
    }

    public String errorMessage() {
        return textOf(ERROR_MESSAGE);
    }

    public boolean isLoginFormVisible() {
        return isVisible(LOGIN_PANEL);
    }
}
