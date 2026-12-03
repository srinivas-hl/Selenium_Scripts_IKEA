package com.ikea.automation.pages;

import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchResultsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By productCards = By.cssSelector("[data-testid='plp-product-card']");
    private final By resultStatus = By.cssSelector("[data-testid='plp-ally-live']");

    public SearchResultsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public List<String> getVisibleProductDescriptions() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(productCards));
        return driver.findElements(productCards).stream()
                .map(card -> getProductName(card) + " - " + getProductDescription(card))
                .map(String::trim)
                .filter(text -> !text.equals("-"))
                .filter(text -> !text.isBlank())
                .collect(Collectors.toList());
    }

    private String getProductName(WebElement card) {
        List<WebElement> names = card.findElements(By.cssSelector(".plp-price-module__product-name"));
        return names.isEmpty() ? "" : names.get(0).getText().trim();
    }

    private String getProductDescription(WebElement card) {
        List<WebElement> descriptions = card.findElements(By.cssSelector(".plp-price-module__description"));
        return descriptions.isEmpty() ? "" : descriptions.get(0).getText().trim();
    }

    public void waitForSearchResults() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfAllElementsLocatedBy(productCards),
                ExpectedConditions.presenceOfElementLocated(resultStatus)));
    }

    public boolean isProductDescriptionVisible(String searchTerm) {
        String term = searchTerm.toLowerCase();
        return getVisibleProductDescriptions().stream()
                .anyMatch(description -> description.toLowerCase().contains(term));
    }

    public String openFirstProductAndGetDescription() {
        acceptCookiesIfPresent();
        WebElement firstProduct = wait.until(ExpectedConditions.presenceOfElementLocated(productCards));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", firstProduct);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstProduct)).click();
        } catch (org.openqa.selenium.ElementClickInterceptedException exception) {
            ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", firstProduct);
        }
        By productDescription = By.cssSelector("h1, [class*='pip-header'], [class*='product-name']");
        WebElement description = wait.until(ExpectedConditions.presenceOfElementLocated(productDescription));
        return description.getText().trim();
    }

    private void acceptCookiesIfPresent() {
        By acceptButton = By.cssSelector("#onetrust-accept-btn-handler, button[id*='accept'][class*='accept']");
        List<WebElement> buttons = driver.findElements(acceptButton);
        if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
            buttons.get(0).click();
        }
    }

    public boolean hasSearchResults() {
        return !getVisibleProductDescriptions().isEmpty();
    }
}
