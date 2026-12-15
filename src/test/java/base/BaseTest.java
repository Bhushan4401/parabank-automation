package base;

import config.Config;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import pages.RegisterPage;
import utils.Customer;
import utils.DriverFactory;
import utils.TestData;

/**
 * Har test class ko apna alag browser milta hai (class ke start me khulta, end me band).
 * Isse ek class ka kachra dusre class ko affect nahi karta.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        driver = DriverFactory.create();
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        DriverFactory.quit();
    }

    /** Naya saaf session: purani login/cookies hata ke home page kholta hai. */
    protected void startFreshSession() {
        driver.get(Config.url("index.htm"));
        driver.manage().deleteAllCookies();
        driver.get(Config.url("index.htm"));
    }

    /**
     * Naya unique user register karta hai. Registration ke baad ParaBank khud login kar deta hai.
     * Public site kabhi kabhi busy hoti hai, isliye 4 baar tak try karta hai.
     */
    protected Customer registerNewUser() {
        String lastProblem = "";
        for (int attempt = 1; attempt <= 4; attempt++) {
            startFreshSession();
            Customer customer = TestData.newCustomer();
            RegisterPage page = new RegisterPage(driver);
            page.open().fillForm(customer, customer.password).submit();
            RegisterPage.Result result = page.waitForResult();
            if (result == RegisterPage.Result.SUCCESS) {
                page.waitUntilLoggedIn();
                return customer;
            }
            lastProblem = "try " + attempt + " -> " + result + ": " + page.rightPanelText().replaceAll("\\s+", " ");
            pause(2000L * attempt);
        }
        throw new AssertionError("Registration 4 baar try karne par bhi nahi hua. Aakhri problem: " + lastProblem);
    }

    protected static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
