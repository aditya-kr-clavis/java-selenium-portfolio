package com.portfolio.pages;

import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Covers the three checkout steps: your details, the order summary and the confirmation. */
public class CheckoutPage extends BasePage {
    private static final By FIRST_NAME = dataTest("firstName");
    private static final By LAST_NAME = dataTest("lastName");
    private static final By POSTAL_CODE = dataTest("postalCode");
    private static final By CONTINUE = dataTest("continue");
    private static final By ERROR = dataTest("error");
    private static final By SUBTOTAL = dataTest("subtotal-label");
    private static final By TAX = dataTest("tax-label");
    private static final By TOTAL = dataTest("total-label");
    private static final By FINISH = dataTest("finish");
    private static final By CONFIRMATION = dataTest("complete-header");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutPage enterDetails(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        click(CONTINUE);
        return this;
    }

    public String error() {
        return text(ERROR);
    }

    public BigDecimal subtotal() {
        return amount(SUBTOTAL);
    }

    public BigDecimal tax() {
        return amount(TAX);
    }

    public BigDecimal total() {
        return amount(TOTAL);
    }

    public CheckoutPage finish() {
        click(FINISH);
        return this;
    }

    public String confirmation() {
        return text(CONFIRMATION);
    }

    /** Turns "Total: $32.39" into 32.39. */
    private BigDecimal amount(By locator) {
        String label = text(locator);
        return new BigDecimal(label.substring(label.indexOf('$') + 1));
    }
}
