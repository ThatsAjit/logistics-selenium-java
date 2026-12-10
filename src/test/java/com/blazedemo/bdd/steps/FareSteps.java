package com.blazedemo.bdd.steps;

import com.blazedemo.bdd.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class FareSteps {

    private final ScenarioContext ctx;
    private String pageTitle;

    public FareSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I choose the cheapest flight")
    public void iChooseTheCheapestFlight() {
        ctx.setPurchase(ctx.flights().chooseFlight(ctx.flights().cheapestFlightIndex()));
    }

    @When("I open the destination of the week")
    public void iOpenTheDestinationOfTheWeek() {
        pageTitle = ctx.home().openDestinationOfTheWeek();
    }

    @When("I follow the Travel The World link")
    public void iFollowTheTravelTheWorldLink() {
        ctx.setHome(ctx.flights().goHome());
    }

    @Then("every fare is a positive amount with two decimals")
    public void everyFareIsAPositiveAmountWithTwoDecimals() {
        List<String> fares = ctx.flights().fares();
        assertFalse(fares.isEmpty(), "No fares listed");
        for (String fare : fares) {
            assertTrue(fare.matches("\\d+\\.\\d{2}"), "Fare format: " + fare);
            assertTrue(new BigDecimal(fare).signum() > 0, "Fare not positive: " + fare);
        }
    }

    @Then("the total cost equals the price plus the fees and taxes")
    public void theTotalCostEqualsThePricePlusTheFeesAndTaxes() {
        Map<String, String> summary = ctx.purchase().summary();
        BigDecimal price = new BigDecimal(summary.get("Price"));
        BigDecimal fees = new BigDecimal(summary.get("Arbitrary Fees and Taxes"));
        BigDecimal total = new BigDecimal(summary.get("Total Cost"));
        assertEquals(total, price.add(fees), "Total Cost vs Price + Fees in " + summary);
    }

    @Then("the page title is {string}")
    public void thePageTitleIs(String title) {
        assertEquals(pageTitle, title);
    }

    @Then("I am back on the search page")
    public void iAmBackOnTheSearchPage() {
        assertTrue(ctx.home().departureCities().contains("Boston"), "Departure cities: " + ctx.home().departureCities());
    }
}
