package com.ikea.automation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {
    private ScreenshotUtil() {
    }

    public static String capture(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }

        try {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            String safeName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            Path screenshotDirectory = Files.createDirectories(ExtentManager.SCREENSHOT_DIR);
            Path screenshot = screenshotDirectory.resolve(safeName + "_" + timestamp + ".png");
            Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(),
                    screenshot, StandardCopyOption.REPLACE_EXISTING);
            return ExtentManager.REPORT_DIR.relativize(screenshot).toString().replace('\\', '/');
        } catch (Exception exception) {
            ExtentManager.getTest().warning("Unable to capture screenshot: " + exception.getMessage());
            return null;
        }
    }
}
