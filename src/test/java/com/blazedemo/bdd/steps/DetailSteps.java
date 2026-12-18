package com.blazedemo.bdd.steps;

import com.blazedemo.bdd.context.ScenarioContext;
import com.blazedemo.pages.ConfirmationPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Results table details, purchase form defaults and the confirmation page's JSON block. */
public class DetailSteps {

    private final ScenarioContext ctx;

    public DetailSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I follow the brand link on the confirmation page")
    public void iFollowTheBrandLinkOnTheConfirmationPage() {
        ctx.setHome(ctx.confirmation().goHome());
    }

    @Then("the results table has the columns:")
    public void theResultsTableHasTheColumns(List<String> expected) {
        assertEquals(ctx.flights().columnHeaders(), expected, "Results table headers");
    }

    @Then("the airlines listed are:")
    public void theAirlinesListedAre(List<String> expected) {
        assertEquals(ctx.flights().airlines(), expected, "Airlines");
    }

    @Then("the purchase form field {string} is {string}")
    public void thePurchaseFormFieldIs(String field, String value) {
        assertEquals(ctx.purchase().fieldValue(field), value, "Purchase form field " + field);
    }

    @Then("Remember me is not ticked")
    public void rememberMeIsNotTicked() {
        assertFalse(ctx.purchase().isRememberMeTicked(), "Remember me ticked");
    }

    @Then("the purchase form placeholders are:")
    public void thePurchaseFormPlaceholdersAre(Map<String, String> expected) {
        expected.forEach((field, hint) -> assertEquals(ctx.purchase().placeholder(field), hint, "Placeholder of " + field));
    }

    /** Table: JSON key -> confirmation table row whose value it must equal. */
    @Then("the confirmation JSON matches the table for:")
    public void theConfirmationJsonMatchesTheTableFor(Map<String, String> keys) {
        ConfirmationPage page = ctx.confirmation();
        Map<String, String> details = page.details();
        keys.forEach((jsonKey, row) -> assertEquals(page.jsonValue(jsonKey), details.get(row), jsonKey + " vs table row " + row));
    }

    @Then("the confirmation JSON amount and currency make up the Amount")
    public void theConfirmationJsonAmountAndCurrencyMakeUpTheAmount() {
        ConfirmationPage page = ctx.confirmation();
        assertEquals(page.jsonValue("amount") + " " + page.jsonValue("currency"), page.details().get("Amount"), "Amount");
    }

    @Then("the confirmation JSON links point at the authorization id")
    public void theConfirmationJsonLinksPointAtTheAuthorizationId() {
        ConfirmationPage page = ctx.confirmation();
        String id = page.details().get("Id");
        List<String> links = page.jsonLinks();
        assertFalse(links.isEmpty(), "No links in confirmation JSON: " + page.json());
        for (String link : links) {
            assertTrue(link.contains(id), "Link " + link + " does not reference id " + id);
        }
    }
}
