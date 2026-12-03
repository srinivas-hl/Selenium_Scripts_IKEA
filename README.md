# IKEA Selenium Java Automation

Basic automation project built with Java, Selenium WebDriver, TestNG, Maven, and the Page Object Model.

## Requirements

- Java 21+
- Maven 3.9+
- Chrome, Edge, or Firefox
- Internet access

## Project structure

```text
src/main/java/com/ikea/automation/
  base/        WebDriver setup and base test
  pages/       Page Object classes
  utils/       Configuration reader
src/test/java/com/ikea/automation/tests/
  IkeaSearchTests.java
src/test/resources/
  config.properties
  testng.xml
report/        Generated HTML report: IKEA-Automation-Report.html
screenshot/    Failure screenshots linked from the report
```

## Run tests

```powershell
mvn clean test
```

To run a browser other than Chrome, change `browser` in `src/test/resources/config.properties` to `edge` or `firefox`.

The live IKEA website may change. Update locators in the page objects if the UI structure changes.
