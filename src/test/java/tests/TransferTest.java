package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.OpenAccountPage;
import pages.OverviewPage;
import pages.TransferPage;

import java.util.List;

public class TransferTest extends BaseTest {

    private String accountA;
    private String accountB;

    @BeforeClass
    public void createUserWithTwoAccounts() {
        registerNewUser();
        // transfer ke liye 2 account chahiye: ek register ke saath mila, doosra yaha khol rahe hain
        new OpenAccountPage(driver).open().openAccount("SAVINGS");
        List<String> ids = new OverviewPage(driver).open().accountIds();
        Assert.assertTrue(ids.size() >= 2, "Transfer test ke liye 2 account chahiye, mile: " + ids);
        accountA = ids.get(0);
        accountB = ids.get(1);
    }

    private void transferAndVerify(String amount, String from, String to) {
        OverviewPage overview = new OverviewPage(driver).open();
        double fromBefore = overview.balanceOf(from);
        double toBefore = overview.balanceOf(to);

        TransferPage transfer = new TransferPage(driver).open(2).transfer(amount, from, to);
        transfer.waitForHeading("Transfer Complete");
        String text = transfer.rightPanelText();
        Assert.assertTrue(text.contains("$" + amount), "Amount confirmation me nahi: " + text);
        Assert.assertTrue(text.contains(from) && text.contains(to), "Account numbers confirmation me nahi: " + text);

        overview = new OverviewPage(driver).open();
        double value = Double.parseDouble(amount);
        Assert.assertEquals(overview.balanceOf(from), fromBefore - value, 0.01, "From account ka balance galat");
        Assert.assertEquals(overview.balanceOf(to), toBefore + value, 0.01, "To account ka balance galat");
    }

    @Test(description = "Account A se B me paisa bhejna")
    public void transferFromAToB() {
        transferAndVerify("10.00", accountA, accountB);
    }

    @Test(description = "Account B se A me paisa bhejna")
    public void transferFromBToA() {
        transferAndVerify("5.50", accountB, accountA);
    }
}
