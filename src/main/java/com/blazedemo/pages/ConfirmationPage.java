package com.blazedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Confirmation page (confirmation.php): a title and a two-column table of booking details. */
public class ConfirmationPage extends BasePage {

    private static final By TITLE = By.tagName("h1");
    private static final By ROWS = By.cssSelector("table tr");
    private static final By JSON = By.tagName("pre");

    public ConfirmationPage(WebDriver driver) {
        super(driver);
    }

    public ConfirmationPage waitForLoad() {
        waitForVisible(TITLE);
        waitForAll(ROWS);
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    /** The raw JSON block printed under the table: the payment authorisation the demo pretends to have made. */
    public String json() {
        return text(JSON);
    }

    /** A string value from the JSON block by its key, e.g. "id", "status" or the nested "cardNumber". */
    public String jsonValue(String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json());
        if (!m.find()) {
            throw new NoSuchElementException("No \"" + key + "\" in confirmation JSON: " + json());
        }
        return m.group(1);
    }

    /** Every href inside the JSON block's _links section. */
    public List<String> jsonLinks() {
        Matcher m = Pattern.compile("\"href\"\\s*:\\s*\"([^\"]*)\"").matcher(json());
        List<String> links = new java.util.ArrayList<>();
        while (m.find()) {
            links.add(m.group(1));
        }
        return links;
    }

    /** The "Travel The World" brand link in the navbar returns to the search page. */
    public HomePage goHome() {
        click(By.cssSelector("a.brand[href='index.php']"));
        waitForVisible(By.name("fromPort"));
        return new HomePage(driver);
    }

    /** "Id" -> "1796035667415", "Status" -> "PendingCapture", "Amount" -> "555 USD", ... */
    public Map<String, String> details() {
        Map<String, String> m = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(ROWS)) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 2) {
                m.put(cells.get(0).getText().trim(), cells.get(1).getText().trim());
            }
        }
        return m;
    }
}
