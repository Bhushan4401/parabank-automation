package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.OpenAccountPage;
import pages.OverviewPage;

public class OpenAccountTest extends BaseTest {

    @BeforeClass
    public void createUser() {
        registerNewUser();
    }

    private void openAndVerify(String type) {
        int before = new OverviewPage(driver).open().accountIds().size();

        OpenAccountPage page = new OpenAccountPage(driver).open();
        String newId = page.openAccount(type);
        Assert.assertTrue(page.rightPanelText().contains("Congratulations, your account is now open"),
                "Congratulations message nahi mila: " + page.rightPanelText());
        Assert.assertFalse(newId.isEmpty(), "Naya account number khali hai");

        OverviewPage overview = new OverviewPage(driver).open();
        Assert.assertTrue(overview.accountIds().contains(newId), "Naya account " + newId + " overview me nahi dikha");
        Assert.assertEquals(overview.accountIds().size(), before + 1, "Account ginti 1 se badhni chahiye thi");
    }

    @Test(description = "Savings account khulta hai")
    public void openSavingsAccount() {
        openAndVerify("SAVINGS");
    }

    @Test(description = "Checking account khulta hai")
    public void openCheckingAccount() {
        openAndVerify("CHECKING");
    }
}
