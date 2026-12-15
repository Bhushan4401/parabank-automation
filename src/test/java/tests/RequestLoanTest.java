package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.OverviewPage;
import pages.RequestLoanPage;

public class RequestLoanTest extends BaseTest {

    private String account;

    @BeforeClass
    public void createUser() {
        registerNewUser();
        account = new OverviewPage(driver).open().accountIds().get(0);
    }

    @Test(description = "Loan request process hoti hai (Approved ya Denied, dono sahi jawab hain)")
    public void loanRequestIsProcessed() {
        RequestLoanPage page = new RequestLoanPage(driver).open().apply("1000", "100", account);
        String text = page.rightPanelText();
        Assert.assertTrue(text.contains("Loan Provider"), "Loan provider nahi dikha: " + text);
        Assert.assertTrue(text.contains("Approved") || text.contains("Denied"), "Status nahi dikha: " + text);
        Assert.assertFalse(text.contains("internal error"), "Server error aaya: " + text);
    }

    @Test(description = "Down payment account balance se zyada ho to loan Denied")
    public void loanDeniedWhenDownPaymentExceedsFunds() {
        RequestLoanPage page = new RequestLoanPage(driver).open().apply("5000", "1000000", account);
        String text = page.rightPanelText();
        Assert.assertTrue(text.contains("Denied"), "Denied hona chahiye tha: " + text);
        Assert.assertTrue(text.contains("sufficient funds"), "Funds wala message nahi mila: " + text);
    }
}
