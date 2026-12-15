package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.UpdateProfilePage;
import utils.Customer;

public class UpdateProfileTest extends BaseTest {

    private Customer user;

    @BeforeClass
    public void createUser() {
        user = registerNewUser();
    }

    @Test(description = "Form me registration wala data pehle se bhara hota hai")
    public void profileIsPrefilled() {
        UpdateProfilePage page = new UpdateProfilePage(driver).open();
        Assert.assertEquals(page.firstName(), user.firstName);
        Assert.assertEquals(page.city(), user.city);
    }

    @Test(description = "Contact info update hoti hai aur save rehti hai")
    public void updateContactInfoIsSaved() {
        UpdateProfilePage page = new UpdateProfilePage(driver).open();
        page.changeContact("Newtown", "CA", "5550001111").clickUpdate();
        page.waitForHeading("Profile Updated");
        Assert.assertTrue(page.rightPanelText().contains("successfully") || page.rightPanelText().contains("updated"),
                "Success text: " + page.rightPanelText());

        UpdateProfilePage reopened = new UpdateProfilePage(driver).open();
        Assert.assertEquals(reopened.city(), "Newtown");
        Assert.assertEquals(reopened.state(), "CA");
        Assert.assertEquals(reopened.phone(), "5550001111");
    }

    @Test(description = "First name khali chhodne par error")
    public void emptyFirstNameShowsError() {
        UpdateProfilePage page = new UpdateProfilePage(driver).open();
        page.clearFirstName().clickUpdate();
        page.waitForVisibleErrors();
        Assert.assertTrue(String.join(" ", page.visibleErrors()).contains("First name is required"),
                "Errors: " + page.visibleErrors());
        Assert.assertFalse(page.heading().contains("Profile Updated"));
    }
}
