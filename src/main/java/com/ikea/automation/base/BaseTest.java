package com.ikea.automation.base;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.ikea.automation.utils.ConfigReader;
import com.ikea.automation.utils.ExtentManager;
import com.ikea.automation.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public abstract class BaseTest {
    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.createDriver();
        driver.get(ConfigReader.get("base.url"));
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            String screenshot = ScreenshotUtil.capture(driver, result.getMethod().getMethodName());
            if (screenshot != null && ExtentManager.getTest() != null) {
                ExtentManager.getTest().fail("Failure screenshot",
                        MediaEntityBuilder.createScreenCaptureFromPath(screenshot).build());
            }
        }

        if (driver != null) {
            driver.quit();
        }
    }

    protected Duration getExplicitWait() {
        return Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds"));
    }

    public WebDriver getDriver() {
        return driver;
    }
}
