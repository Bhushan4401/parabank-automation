package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ContactPage extends BasePage {

    public ContactPage(WebDriver driver) {
        super(driver);
    }

    public ContactPage open() {
        open("contact.htm");
        waitVisible(By.id("name"));
        return this;
    }

    public ContactPage send(String name, String email, String phone, String message) {
        type(By.id("name"), name);
        type(By.id("email"), email);
        type(By.id("phone"), phone);
        type(By.id("message"), message);
        click(By.cssSelector("#rightPanel input[value='Send to Customer Care']"));
        return this;
    }
}
