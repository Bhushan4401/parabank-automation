package utils;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IConfigurationListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/** Console me saaf PASS/FAIL dikhata hai aur fail pe screenshot save karta hai (target/screenshots). */
public class TestListener implements ITestListener, IConfigurationListener {

    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("[START] " + name(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[PASS ] " + name(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        System.out.println("[FAIL ] " + name(result) + " -> " + result.getThrowable());
        diagnose(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[SKIP ] " + name(result)
                + (result.getThrowable() != null ? " -> " + result.getThrowable() : " (retry ya setup fail)"));
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("==== Passed: " + context.getPassedTests().size()
                + " | Failed: " + context.getFailedTests().size()
                + " | Skipped: " + context.getSkippedTests().size() + " ====");
    }

    /** Setup (@BeforeClass) fail ho to bhi screenshot mile. TestNG isko apne aap bulata hai. */
    public void onConfigurationFailure(ITestResult result) {
        System.out.println("[SETUP FAIL] " + name(result) + " -> " + result.getThrowable());
        diagnose(result);
    }

    private String name(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName();
    }

    private void diagnose(ITestResult result) {
        WebDriver driver = DriverFactory.get();
        if (driver == null) {
            return;
        }
        try {
            System.out.println("        URL  : " + driver.getCurrentUrl());
            String body = driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ");
            System.out.println("        Page : " + (body.length() > 300 ? body.substring(0, 300) + "..." : body));
        } catch (Exception ignored) {
            // page info na mile to chalega
        }
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Path target = dir.resolve(name(result).replace('.', '_') + "_" + System.currentTimeMillis() + ".png");
            Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("        Screenshot: " + target.toAbsolutePath());
        } catch (Exception e) {
            System.out.println("        Screenshot nahi ban paya: " + e.getMessage());
        }
    }
}
