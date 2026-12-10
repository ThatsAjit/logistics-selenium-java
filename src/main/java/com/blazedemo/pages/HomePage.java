package com.blazedemo.pages;

import com.blazedemo.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** BlazeDemo home page: departure/destination dropdowns and Find Flights. */
public class HomePage extends BasePage {

    private static final By FROM = By.name("fromPort");
    private static final By TO = By.name("toPort");
    private static final By FIND_FLIGHTS = By.cssSelector("input[type='submit'][value='Find Flights']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.baseUrl() + "/");
        waitForVisible(FROM);
        return this;
    }

    public List<String> departureCities() {
        return options(FROM);
    }

    public List<String> destinationCities() {
        return options(TO);
    }

    private List<String> options(By select) {
        return new Select(waitForVisible(select)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    /** The "destination of the week" link under the search form opens the vacation page; returns its title. */
    public String openDestinationOfTheWeek() {
        click(By.cssSelector("a[href='vacation.html']"));
        waitUntil(d -> d.getTitle() != null && d.getTitle().toLowerCase().contains("vacation"));
        return driver.getTitle().trim();
    }

    public FlightsPage findFlights(String from, String to) {
        new Select(waitForVisible(FROM)).selectByVisibleText(from);
        new Select(waitForVisible(TO)).selectByVisibleText(to);
        click(FIND_FLIGHTS);
        return new FlightsPage(driver).waitForLoad();
    }
}
