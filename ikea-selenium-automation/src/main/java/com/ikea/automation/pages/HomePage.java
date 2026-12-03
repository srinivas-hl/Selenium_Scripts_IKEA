package com.ikea.automation.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By searchInput = By.id("ikea-search-input");
    private final By cautionContinueButton = By.cssSelector(
            "form[action^='https://gateway.zscloud.net'][action$='/_sm_ctn'] input[type='submit'][value='Continue']");

    public HomePage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public SearchResultsPage searchFor(String searchText) {
        WebElement input = waitForSearchInput();
        input.clear();
        input.sendKeys(searchText);
        input.sendKeys(Keys.ENTER);
        return new SearchResultsPage(driver, wait);
    }

    public boolean isHomePageLoaded() {
        return waitForSearchInput() != null;
    }

    private WebElement waitForSearchInput() {
        ExpectedCondition<WebElement> visibleSearchInput =
                ExpectedConditions.visibilityOfElementLocated(searchInput);
        ExpectedCondition<WebElement> clickableContinue =
                ExpectedConditions.elementToBeClickable(cautionContinueButton);

        WebElement nextElement = wait.until(browser -> {
            WebElement input = visibleSearchInput.apply(browser);
            return input != null ? input : clickableContinue.apply(browser);
        });
        if ("Continue".equals(nextElement.getDomAttribute("value"))
                && "submit".equals(nextElement.getDomAttribute("type"))) {
            nextElement.click();
            System.out.println("Clicked Continue on the web-access caution page.");
            return wait.until(visibleSearchInput);
        }
        return nextElement;
    }
}
