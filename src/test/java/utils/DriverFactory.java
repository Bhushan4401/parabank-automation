package utils;

import config.Config;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Browser banata hai. Driver apne aap download hota hai (Selenium Manager), kuch install nahi karna. */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver create() {
        WebDriver driver;
        switch (Config.BROWSER) {
            case "firefox":
                driver = new FirefoxDriver(firefoxOptions());
                break;
            case "edge":
                driver = new EdgeDriver(edgeOptions());
                break;
            default:
                driver = new ChromeDriver(chromeOptions());
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.PAGE_LOAD_SECONDS));
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        if (!Config.HEADLESS) {
            try {
                driver.manage().window().maximize();
            } catch (Exception ignored) {
                // maximize na ho to koi baat nahi
            }
        }
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver get() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
                // pehle hi band ho gaya ho to theek hai
            }
            DRIVER.remove();
        }
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions o = new ChromeOptions();
        o.setPageLoadStrategy(PageLoadStrategy.EAGER);
        o.addArguments("--remote-allow-origins=*", "--disable-notifications", "--disable-popup-blocking",
                "--disable-dev-shm-usage", "--no-first-run", "--no-default-browser-check");
        if (Config.HEADLESS) {
            o.addArguments("--headless=new", "--window-size=1920,1080");
        }
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        o.setExperimentalOption("prefs", prefs);
        o.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        return o;
    }

    private static EdgeOptions edgeOptions() {
        EdgeOptions o = new EdgeOptions();
        o.setPageLoadStrategy(PageLoadStrategy.EAGER);
        o.addArguments("--remote-allow-origins=*", "--disable-notifications", "--disable-popup-blocking");
        if (Config.HEADLESS) {
            o.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return o;
    }

    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions o = new FirefoxOptions();
        o.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (Config.HEADLESS) {
            o.addArguments("-headless");
        }
        return o;
    }
}
