package com.ikea.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentManager {
    static final Path REPORT_DIR = Path.of("report");
    static final Path SCREENSHOT_DIR = Path.of("screenshot");
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            try {
                Files.createDirectories(REPORT_DIR);
                Files.createDirectories(SCREENSHOT_DIR);
            } catch (Exception exception) {
                throw new RuntimeException("Unable to create report directories", exception);
            }

            ExtentSparkReporter spark = new ExtentSparkReporter(
                    REPORT_DIR.resolve("IKEA-Automation-Report.html").toString());
            spark.config().setReportName("IKEA Automation Test Report");
            spark.config().setDocumentTitle("IKEA Selenium Test Results");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", "IKEA");
            extent.setSystemInfo("Browser", ConfigReader.get("browser"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    public static void createTest(String name, String description) {
        test.set(getInstance().createTest(name, description));
    }

    public static ExtentTest getTest() {
        ExtentTest currentTest = test.get();
        if (currentTest == null) {
            currentTest = getInstance().createTest("Direct Selenium Test",
                    "Created for direct Maven or TestNG execution");
            test.set(currentTest);
        }
        return currentTest;
    }

    public static void removeTest() {
        test.remove();
    }
}
