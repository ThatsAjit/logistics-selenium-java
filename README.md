# BlazeDemo Logistics UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public BlazeDemo travel agency:
[blazedemo.com](https://blazedemo.com/). Covers the flight search (departure and destination
cities, results per route), choosing a flight, the purchase form and the booking confirmation.
No login is involved.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions drive Page
Objects, and a per-scenario `ScenarioContext` (injected by PicoContainer) carries state between steps.
Every scenario starts a fresh browser.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `logistics-playwright-dotnet` repository.

Known app quirks (the site is a load-testing demo, not a real booking engine):

- The purchase page always shows the same static reservation summary (TLV to SFO, UA954, total
  914.76) whatever flight was chosen, so the scenarios assert that the summary fields are present and
  numeric rather than matching the chosen flight.
- The confirmation always reports Status PendingCapture, Amount 555 USD, card ending 1111 and auth
  code 888888, with a fresh numeric Id and the current date.
- The purchase form has no validation; an empty form is accepted.

## Features and scenarios (23)

| Feature (tag) | Scenario |
|---|---|
| search (`@search`) | Home page lists departure and destination cities |
| search | Searching a route shows the flights for that route (Boston to London, Paris to Rome, San Diego to Cairo) |
| search | Every flight shows number, airline, times and a price |
| booking (`@booking`) | Choosing a flight opens the purchase page with a reservation summary |
| booking | Purchase page offers the card types |
| booking | Completing the purchase form shows a confirmation |
| booking | Remember me can be ticked before purchase |
| booking | The demo accepts an empty purchase form |
| fares (`@fares`) | Every fare on the results page is a positive amount |
| fares | The cheapest flight on a route can be chosen |
| fares | The total cost is the price plus the fees and taxes |
| fares | The destination of the week opens the vacation page |
| fares | The brand link returns from the results to the search page |
| details (`@details`) | The results headers name the searched cities and every route lists five flights (Portland to Berlin, San Diego to Rome, Mexico City to Dublin) |
| details | The flights are operated by four airlines |
| details | The purchase form pre-fills the card expiry and leaves Remember me unticked |
| details | The purchase form hints every text field with a placeholder |
| details | The confirmation JSON mirrors the confirmation table |
| details | The brand link on the confirmation page returns to the search page |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@booking"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://blazedemo.com` |
| `cucumber.filter.tags` | | all scenarios |

Reports: `target/cucumber-reports/cucumber.html` (failed scenarios include a screenshot) and
`target/cucumber-reports/cucumber.json`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the Cucumber report.

## Layout

```
pom.xml
src/main/java/com/blazedemo/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, HomePage, FlightsPage, PurchasePage, ConfirmationPage
src/test/java/com/blazedemo/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps
  steps/                            SearchSteps, BookingSteps, FareSteps
src/test/resources/
  features/                         search, booking, fares
  config.properties
```
