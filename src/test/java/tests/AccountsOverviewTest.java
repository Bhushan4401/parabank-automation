package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.AccountActivityPage;
import pages.OverviewPage;

import java.util.List;

public class AccountsOverviewTest extends BaseTest {

    @BeforeClass
    public void createUser() {
        registerNewUser(); // register ke baad user login rehta hai
    }

    @Test(description = "Naye user ke paas kam se kam ek account hota hai")
    public void newUserHasAtLeastOneAccount() {
        OverviewPage overview = new OverviewPage(driver).open();
        List<String> ids = overview.accountIds();
        Assert.assertFalse(ids.isEmpty(), "Koi account nahi dikha");
        Assert.assertTrue(overview.balanceOf(ids.get(0)) > 0, "Pehle account ka balance 0 se zyada hona chahiye");
    }

    @Test(description = "Total balance sab accounts ke jod ke barabar")
    public void totalEqualsSumOfAccounts() {
        OverviewPage overview = new OverviewPage(driver).open();
        Assert.assertEquals(overview.totalBalance(), overview.sumOfAccountBalances(), 0.01, "Total galat hai");
    }

    @Test(description = "Account number pe click karne se Account Details khulti hai")
    public void accountLinkOpensDetails() {
        OverviewPage overview = new OverviewPage(driver).open();
        String id = overview.accountIds().get(0);
        double balanceOnOverview = overview.balanceOf(id);
        overview.openAccount(id);

        AccountActivityPage details = new AccountActivityPage(driver).waitUntilLoaded();
        Assert.assertEquals(details.accountId(), id);
        Assert.assertEquals(details.accountType(), "CHECKING");
        Assert.assertEquals(details.balance(), balanceOnOverview, 0.01);
    }

    @Test(description = "Account Activity me filter (All / All) bina error ke chalta hai")
    public void activityFilterWorks() {
        OverviewPage overview = new OverviewPage(driver).open();
        String id = overview.accountIds().get(0);
        overview.openAccount(id);

        AccountActivityPage activity = new AccountActivityPage(driver).waitUntilLoaded().filterAll();
        Assert.assertFalse(activity.isErrorShown(), "Activity filter pe error aaya: " + activity.rightPanelText());
        Assert.assertTrue(activity.rightPanelText().contains("Account Activity"));
    }
}
