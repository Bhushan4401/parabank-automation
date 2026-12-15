package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.BillPayPage;
import pages.FindTransactionsPage;
import pages.OverviewPage;
import utils.Payee;
import utils.TestData;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FindTransactionsTest extends BaseTest {

    private static final String AMOUNT = "12.34";

    private String account;
    private Payee payee;

    @BeforeClass
    public void createUserWithOneTransaction() {
        registerNewUser();
        account = new OverviewPage(driver).open().accountIds().get(0);
        payee = TestData.newPayee();
        // ek pehchaan wali transaction banate hain jise baad me dhundenge
        new BillPayPage(driver).open().payBill(payee, AMOUNT, account);
    }

    @Test(description = "Amount se transaction milti hai")
    public void findByAmountReturnsBillPayment() {
        FindTransactionsPage page = new FindTransactionsPage(driver).open().findByAmount(account, AMOUNT);
        Assert.assertEquals(page.resultRows().size(), 1, "Sirf 1 transaction milni chahiye thi");
        String row = page.firstRowText();
        Assert.assertTrue(row.contains("Bill Payment"), "Row: " + row);
        Assert.assertTrue(row.contains("$" + AMOUNT), "Row me amount nahi: " + row);
    }

    @Test(description = "Transaction pe click karke details dikhti hain")
    public void transactionDetailsOpen() {
        FindTransactionsPage page = new FindTransactionsPage(driver).open().findByAmount(account, AMOUNT);
        page.openFirstTransaction();
        String text = page.rightPanelText();
        Assert.assertTrue(text.contains("Transaction ID"), "Details: " + text);
        Assert.assertTrue(text.contains("Debit"), "Type Debit hona chahiye: " + text);
        Assert.assertTrue(text.contains("$" + AMOUNT), "Amount details me nahi: " + text);
    }

    @Test(description = "Transaction ID se wahi transaction milti hai")
    public void findByTransactionId() {
        FindTransactionsPage page = new FindTransactionsPage(driver).open().findByAmount(account, AMOUNT);
        page.openFirstTransaction();

        Matcher m = Pattern.compile("[?&]id=(\\d+)").matcher(driver.getCurrentUrl());
        Assert.assertTrue(m.find(), "URL me transaction id nahi mili: " + driver.getCurrentUrl());
        String transactionId = m.group(1);

        FindTransactionsPage again = new FindTransactionsPage(driver).open().findById(account, transactionId);
        Assert.assertEquals(again.resultRows().size(), 1);
        Assert.assertTrue(again.firstRowText().contains("$" + AMOUNT), "Row: " + again.firstRowText());
    }
}
