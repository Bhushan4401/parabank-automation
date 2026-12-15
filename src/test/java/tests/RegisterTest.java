package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.RegisterPage;
import utils.Customer;
import utils.TestData;

public class RegisterTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void freshSession() {
        startFreshSession();
    }

    @Test(description = "Sahi data se registration ho jata hai aur user login ho jata hai")
    public void validRegistrationLogsUserIn() {
        Customer customer = registerNewUser();
        RegisterPage page = new RegisterPage(driver);
        Assert.assertTrue(page.heading().contains("Welcome " + customer.username), "Welcome heading: " + page.heading());
        Assert.assertTrue(page.rightPanelText().contains("Your account was created successfully"),
                "Success message nahi mila: " + page.rightPanelText());
        Assert.assertTrue(page.isLoggedIn(), "Log Out link nahi dikha");
        Assert.assertTrue(page.welcomeText().contains(customer.fullName()),
                "Left panel me naam nahi dikha: " + page.welcomeText());
    }

    @Test(description = "Khali form submit karne par required errors")
    public void emptyFormShowsRequiredErrors() {
        RegisterPage page = new RegisterPage(driver).open();
        page.submit();
        Assert.assertEquals(page.waitForResult(), RegisterPage.Result.VALIDATION_ERROR);
        String errors = String.join(" | ", page.fieldErrors());
        for (String expected : new String[]{"First name is required", "Last name is required", "Address is required",
                "City is required", "State is required", "Zip Code is required",
                "Social Security Number is required", "Username is required", "Password is required"}) {
            Assert.assertTrue(errors.contains(expected), "'" + expected + "' nahi mila. Errors: " + errors);
        }
        Assert.assertFalse(page.isLoggedIn(), "Khali form se login nahi hona chahiye");
    }

    @Test(description = "Password aur confirm password alag hon to error")
    public void passwordMismatchIsRejected() {
        Customer customer = TestData.newCustomer();
        RegisterPage page = new RegisterPage(driver).open().fillForm(customer, "Different@999");
        page.submit();
        Assert.assertEquals(page.waitForResult(), RegisterPage.Result.VALIDATION_ERROR);
        String errors = String.join(" | ", page.fieldErrors());
        Assert.assertTrue(errors.contains("Passwords did not match"), "Mismatch error nahi mila: " + errors);
        Assert.assertFalse(page.isLoggedIn());
    }

    @Test(description = "Same username dobara register nahi ho sakta")
    public void duplicateUsernameIsRejected() {
        Customer first = registerNewUser();
        startFreshSession();
        // wahi username, baaki data naya
        Customer same = new Customer("Auto", "Tester", "12 Test Street", "Testville", "NY", "10001",
                first.phone, TestData.newCustomer().ssn, first.username, first.password);
        RegisterPage page = new RegisterPage(driver).open().fillForm(same, same.password);
        page.submit();
        Assert.assertEquals(page.waitForResult(), RegisterPage.Result.VALIDATION_ERROR);
        String errors = String.join(" | ", page.fieldErrors());
        Assert.assertTrue(errors.contains("This username already exists"), "Duplicate error nahi mila: " + errors);
    }
}
