package com.blazedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Purchase page (purchase.php): reservation summary plus the payment form. */
public class PurchasePage extends BasePage {

    private static final By HEADING = By.tagName("h2");
    private static final By SUMMARY_LINES = By.cssSelector(".container p");
    private static final By CARD_TYPE = By.id("cardType");
    private static final By REMEMBER_ME = By.id("rememberMe");
    private static final By PURCHASE = By.cssSelector("input[type='submit'][value='Purchase Flight']");

    /** Feature-table keys to input ids. */
    private static final Map<String, String> FIELD_IDS = Map.of(
            "name", "inputName",
            "address", "address",
            "city", "city",
            "state", "state",
            "zip code", "zipCode",
            "card number", "creditCardNumber",
            "month", "creditCardMonth",
            "year", "creditCardYear",
            "name on card", "nameOnCard");

    public PurchasePage(WebDriver driver) {
        super(driver);
    }

    public PurchasePage waitForLoad() {
        waitForVisible(HEADING);
        waitForVisible(PURCHASE);
        return this;
    }

    public String heading() {
        return text(HEADING);
    }

    /** "Airline" -> "United", "Flight Number" -> "UA954", "Price" -> "400", "Total Cost" -> "914.76", ... */
    public Map<String, String> summary() {
        Map<String, String> m = new LinkedHashMap<>();
        for (WebElement p : driver.findElements(SUMMARY_LINES)) {
            String line = p.getText().trim();
            int colon = line.indexOf(':');
            if (colon > 0) {
                m.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
            }
        }
        return m;
    }

    public List<String> cardTypes() {
        return new Select(waitForVisible(CARD_TYPE)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public PurchasePage fill(Map<String, String> form) {
        form.forEach((key, value) -> {
            if ("card type".equals(key)) {
                new Select(waitForVisible(CARD_TYPE)).selectByVisibleText(value);
            } else {
                String id = FIELD_IDS.get(key);
                if (id == null) {
                    throw new IllegalArgumentException("Unknown purchase form field: " + key);
                }
                type(By.id(id), value);
            }
        });
        return this;
    }

    /** The current value of a text field, by the same keys as fill(); the demo pre-fills month and year. */
    public String fieldValue(String key) {
        return waitForVisible(By.id(fieldId(key))).getDomProperty("value").trim();
    }

    /** The placeholder hint of a text field, by the same keys as fill(). */
    public String placeholder(String key) {
        String hint = waitForVisible(By.id(fieldId(key))).getDomAttribute("placeholder");
        return hint == null ? "" : hint.trim();
    }

    private static String fieldId(String key) {
        String id = FIELD_IDS.get(key);
        if (id == null) {
            throw new IllegalArgumentException("Unknown purchase form field: " + key);
        }
        return id;
    }

    public PurchasePage setRememberMe(boolean ticked) {
        WebElement box = waitForVisible(REMEMBER_ME);
        if (box.isSelected() != ticked) {
            box.click();
        }
        return this;
    }

    public boolean isRememberMeTicked() {
        return waitForVisible(REMEMBER_ME).isSelected();
    }

    public ConfirmationPage purchase() {
        click(PURCHASE);
        return new ConfirmationPage(driver).waitForLoad();
    }
}
