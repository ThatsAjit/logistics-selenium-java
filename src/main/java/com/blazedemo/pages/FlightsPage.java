package com.blazedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Flight results (reserve.php): one row per flight with a Choose This Flight button. */
public class FlightsPage extends BasePage {

    private static final By HEADING = By.tagName("h3");
    private static final By ROWS = By.cssSelector("table tbody tr");
    private static final By HEADERS = By.cssSelector("table th");

    public FlightsPage(WebDriver driver) {
        super(driver);
    }

    public FlightsPage waitForLoad() {
        waitForVisible(HEADING);
        waitForAll(ROWS);
        return this;
    }

    public String heading() {
        return text(HEADING);
    }

    public int flightCount() {
        return driver.findElements(ROWS).size();
    }

    /** Each flight as [flight number, airline, departs, arrives, price]; the Choose column is skipped. */
    public List<List<String>> flights() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")).stream().skip(1).map(WebElement::getText).map(String::trim).toList())
                .toList();
    }

    /** The column headers of the results table; Departs and Arrives carry the searched cities. */
    public List<String> columnHeaders() {
        return driver.findElements(HEADERS).stream().map(WebElement::getText).map(String::trim).toList();
    }

    /** The Airline column, one entry per flight. */
    public List<String> airlines() {
        return flights().stream().map(f -> f.get(1)).toList();
    }

    /** The Price column without its currency sign, e.g. "472.56", one entry per flight. */
    public List<String> fares() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")))
                .map(cells -> cells.get(cells.size() - 1).getText().trim().replace("$", ""))
                .toList();
    }

    /** 1-based index of the flight with the lowest fare. */
    public int cheapestFlightIndex() {
        List<String> fares = fares();
        int best = 0;
        for (int i = 1; i < fares.size(); i++) {
            if (new java.math.BigDecimal(fares.get(i)).compareTo(new java.math.BigDecimal(fares.get(best))) < 0) {
                best = i;
            }
        }
        return best + 1;
    }

    /** The "Travel The World" brand link in the navbar returns to the search page. */
    public HomePage goHome() {
        click(By.cssSelector("a.brand[href='index.php']"));
        waitForVisible(By.name("fromPort"));
        return new HomePage(driver);
    }

    /** 1-based row index. */
    public PurchasePage chooseFlight(int index) {
        click(By.cssSelector("table tbody tr:nth-child(" + index + ") input[type='submit']"));
        return new PurchasePage(driver).waitForLoad();
    }
}
