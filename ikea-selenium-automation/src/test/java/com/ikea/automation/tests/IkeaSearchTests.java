package com.ikea.automation.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.ikea.automation.base.BaseTest;
import com.ikea.automation.pages.HomePage;
import com.ikea.automation.pages.SearchResultsPage;

public class IkeaSearchTests extends BaseTest {

    @Test(priority = 1, description = "Verify that the IKEA home page launches successfully")
    public void verifyHomePageLaunches() {
        HomePage homePage = new HomePage(driver, getExplicitWait());

        Assert.assertTrue(homePage.isHomePageLoaded(),
                "IKEA home page search field should be visible");
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("ikea"),
                "Page title should contain IKEA");
    }

    @Test(priority = 2, description = "Search for a product and validate matching descriptions")
    public void searchProductAndValidateDescription() {
        String searchTerm = "chair";
        HomePage homePage = new HomePage(driver, getExplicitWait());

        SearchResultsPage resultsPage = homePage.searchFor(searchTerm);

        Assert.assertTrue(resultsPage.hasSearchResults(),
                "Search should return at least one product");
        Assert.assertTrue(resultsPage.isProductDescriptionVisible(searchTerm),
                "At least one result should contain the search term 'chair'");
    }

    @Test(priority = 3, description = "Open a product and validate its displayed name")
    public void openFirstProductAndValidateName() {
        String searchTerm = "lamp";
        HomePage homePage = new HomePage(driver, getExplicitWait());

        SearchResultsPage resultsPage = homePage.searchFor(searchTerm);
        String productDescription = resultsPage.openFirstProductAndGetDescription();

        Assert.assertFalse(productDescription.isBlank(),
                "The opened product should have a visible name or description");
        Assert.assertTrue(productDescription.toLowerCase().contains("lamp")
                || productDescription.toLowerCase().contains("light"),
                "Opened product name should relate to the lamp search. Actual: " + productDescription);
    }

    @Test(priority = 4, description = "Search for mattress and print the top five results")
    public void searchMattressAndPrintTopFiveResults() {
        String searchTerm = "mattress";

        HomePage homePage = new HomePage(driver, getExplicitWait());
        SearchResultsPage resultsPage = homePage.searchFor(searchTerm);
        resultsPage.waitForSearchResults();
        java.util.List<String> products = resultsPage.getVisibleProductDescriptions();

        Assert.assertFalse(products.isEmpty(), "Search for mattress should return products");

        int resultCount = Math.min(5, products.size());
        System.out.println("Top " + resultCount + " mattress search results:");

        for (int index = 0; index < resultCount; index++) {
            System.out.println((index + 1) + ". " + products.get(index));
        }

        Assert.assertTrue(resultCount >= 1,
                "At least one mattress result should be available");
    }
}
