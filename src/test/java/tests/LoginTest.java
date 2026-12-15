package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.LookupPage;
import utils.Customer;

public class LoginTest extends BaseTest {

    private Customer user;

    @BeforeClass
    public void createUser() {
        user = registerNewUser();
    }

    @BeforeMethod(alwaysRun = true)
    public void freshSession() {
        startFreshSession();
    }

    @Test(description = "Sahi username/password se login")
    public void validLoginShowsAccountsOverview() {
        LoginPage login = new LoginPage(driver).open().login(user.username, user.password);
        Assert.assertEquals(login.waitForResult(), LoginPage.Result.LOGGED_IN);
        Assert.assertTrue(login.isLoggedIn(), "Log Out link nahi dikha");
        Assert.assertTrue(login.welcomeText().contains(user.fullName()), "Naam nahi dikha: " + login.welcomeText());
    }

    @Test(description = "Galat password")
    public void wrongPasswordShowsError() {
        LoginPage login = new LoginPage(driver).open().login(user.username, "WrongPass@1");
        Assert.assertEquals(login.waitForResult(), LoginPage.Result.ERROR);
        Assert.assertTrue(login.errorMessage().contains("could not be verified"), "Error text: " + login.errorMessage());
        Assert.assertFalse(login.isLoggedIn());
    }

    @Test(description = "Aisa user jo hai hi nahi")
    public void unknownUserShowsError() {
        LoginPage login = new LoginPage(driver).open().login("nouser" + System.currentTimeMillis(), "Whatever@1");
        Assert.assertEquals(login.waitForResult(), LoginPage.Result.ERROR);
        Assert.assertTrue(login.errorMessage().contains("could not be verified"), "Error text: " + login.errorMessage());
    }

    @Test(description = "Khali username/password")
    public void emptyCredentialsShowError() {
        LoginPage login = new LoginPage(driver).open().login("", "");
        Assert.assertEquals(login.waitForResult(), LoginPage.Result.ERROR);
        Assert.assertTrue(login.errorMessage().contains("enter a username and password"),
                "Error text: " + login.errorMessage());
    }

    @Test(description = "Log Out karne par login form wapas aata hai")
    public void logoutReturnsToLoginForm() {
        LoginPage login = new LoginPage(driver).open().login(user.username, user.password);
        Assert.assertEquals(login.waitForResult(), LoginPage.Result.LOGGED_IN);
        login.logout();
        Assert.assertTrue(login.isLoginFormVisible(), "Logout ke baad login form nahi dikha");
        Assert.assertFalse(login.isLoggedIn());
    }

    @Test(description = "Forgot login info se username/password mil jata hai")
    public void forgotLoginInfoFindsCredentials() {
        LookupPage lookup = new LookupPage(driver).open().findLogin(user);
        lookup.waitForHeading("Customer Lookup");
        lookup.waitForPanelText("located successfully", "could not be found");
        String text = lookup.rightPanelText();
        Assert.assertTrue(text.contains("located successfully"), "Lookup fail: " + text);
        Assert.assertTrue(text.contains(user.username), "Username text me nahi: " + text);
        Assert.assertTrue(text.contains(user.password), "Password text me nahi: " + text);
    }
}
