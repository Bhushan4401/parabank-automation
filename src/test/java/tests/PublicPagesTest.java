package tests;

import base.BaseTest;
import config.Config;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.ContactPage;

import java.time.Duration;

/** Bina login ke dikhne wale pages. */
public class PublicPagesTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void freshSession() {
        startFreshSession();
    }

    private void waitForTitle(String part) {
        new WebDriverWait(driver, Duration.ofSeconds(Config.TIMEOUT_SECONDS))
                .until(ExpectedConditions.titleContains(part));
    }

    @Test(description = "Home page khulta hai aur login panel dikhta hai")
    public void homePageLoads() {
        waitForTitle("Welcome");
        Assert.assertTrue(driver.getTitle().contains("ParaBank"), "Title me ParaBank hona chahiye: " + driver.getTitle());
        Assert.assertTrue(driver.findElement(By.id("loginPanel")).isDisplayed(), "Login panel nahi dikha");
    }

    @Test(description = "About page")
    public void aboutPageLoads() {
        driver.get(Config.url("about.htm"));
        waitForTitle("About Us");
        Assert.assertTrue(driver.findElement(By.id("rightPanel")).getText().contains("ParaSoft Demo Website"));
    }

    @Test(description = "Services page")
    public void servicesPageLoads() {
        driver.get(Config.url("services.htm"));
        waitForTitle("Services");
        Assert.assertTrue(driver.findElement(By.id("rightPanel")).isDisplayed());
    }

    @Test(description = "News page")
    public void newsPageLoads() {
        driver.get(Config.url("news.htm"));
        waitForTitle("News");
        Assert.assertTrue(driver.findElement(By.id("rightPanel")).isDisplayed());
    }

    @Test(description = "Contact form bhejne par thank you message")
    public void contactFormCanBeSubmitted() {
        ContactPage contact = new ContactPage(driver).open();
        contact.send("Auto Tester", "auto.tester@example.com", "5551112222", "Hello, yeh ek automation test message hai.");
        contact.waitForHeading("Customer Care");
        contact.waitForPanelText("Thank you");
        String text = contact.rightPanelText();
        Assert.assertTrue(text.contains("Thank you Auto Tester"), "Thank you message nahi mila: " + text);
        Assert.assertTrue(text.contains("will be contacting you"), "Representative wala message nahi mila: " + text);
    }

    @DataProvider(name = "protectedPages")
    public Object[][] protectedPages() {
        // {page, us page ka asli heading jo login ke bina nahi dikhna chahiye}
        return new Object[][]{
                {"overview.htm", "Accounts Overview"},
                {"openaccount.htm", "Open New Account"},
                {"transfer.htm", "Transfer Funds"},
                {"billpay.htm", "Bill Payment Service"},
                {"findtrans.htm", "Find Transactions"},
                {"updateprofile.htm", "Update Profile"},
                {"requestloan.htm", "Apply for a Loan"}
        };
    }

    @Test(dataProvider = "protectedPages", description = "Login ke bina andar ke pages nahi khulne chahiye")
    public void loginRequiredForPrivatePages(String page, String privateHeading) {
        driver.get(Config.url(page));
        new WebDriverWait(driver, Duration.ofSeconds(Config.TIMEOUT_SECONDS))
                .until(ExpectedConditions.presenceOfElementLocated(By.id("rightPanel")));

        String rightPanel = driver.findElement(By.id("rightPanel")).getText();
        Assert.assertTrue(driver.findElement(By.id("loginPanel")).isDisplayed(),
                page + " pe login form dikhna chahiye tha. Page: " + rightPanel);
        Assert.assertTrue(driver.findElements(By.cssSelector("#leftPanel a[href*='logout.htm']")).isEmpty(),
                page + " pe Log Out link nahi hona chahiye (user login nahi hai)");
        Assert.assertFalse(rightPanel.contains(privateHeading),
                page + " ka private content bina login ke dikh gaya: " + rightPanel);
    }
}
