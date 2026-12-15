package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.BillPayPage;
import pages.OverviewPage;
import utils.Payee;
import utils.TestData;

public class BillPayTest extends BaseTest {

    private String account;

    @BeforeClass
    public void createUser() {
        registerNewUser();
        account = new OverviewPage(driver).open().accountIds().get(0);
    }

    @Test(description = "Bill payment ho jata hai aur balance kat jata hai")
    public void billPaymentSucceedsAndReducesBalance() {
        double before = new OverviewPage(driver).open().balanceOf(account);
        Payee payee = TestData.newPayee();

        BillPayPage page = new BillPayPage(driver).open().payBill(payee, "25.00", account);
        String text = page.rightPanelText();
        Assert.assertTrue(text.contains(payee.name), "Payee name confirmation me nahi: " + text);
        Assert.assertTrue(text.contains("$25.00"), "Amount confirmation me nahi: " + text);
        Assert.assertTrue(text.contains(account), "Account confirmation me nahi: " + text);

        double after = new OverviewPage(driver).open().balanceOf(account);
        Assert.assertEquals(after, before - 25.00, 0.01, "Balance 25.00 se kam hona chahiye tha");
    }

    @Test(description = "Khali form bhejne par validation errors")
    public void emptyFormShowsValidationErrors() {
        BillPayPage page = new BillPayPage(driver).open().send();
        page.waitForErrors();
        Assert.assertFalse(page.heading().contains("Bill Payment Complete"), "Khali form se payment nahi honi chahiye");
        Assert.assertTrue(page.heading().contains("Bill Payment Service"), "Heading: " + page.heading());
    }

    @Test(description = "Account number aur verify account alag hon to error")
    public void mismatchedAccountNumbersAreRejected() {
        Payee payee = TestData.newPayee();
        BillPayPage page = new BillPayPage(driver).open();
        page.fill(payee, "99999", "10.00").fromAccount(account).send();
        page.waitForErrors();
        Assert.assertFalse(page.heading().contains("Bill Payment Complete"), "Mismatch pe payment nahi honi chahiye");
    }
}
