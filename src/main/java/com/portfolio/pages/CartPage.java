package com.portfolio.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {
    private static final By CHECKOUT = dataTest("checkout");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public List<String> itemNames() {
        visible(CHECKOUT);
        return texts(ITEM_NAMES);
    }
    
 // new method
    public CartPage remove(String productName) {
        click(dataTest("remove-" + productName.toLowerCase().replace(' ', '-')));
        return this;
    }

    public CheckoutPage checkout() {
        click(CHECKOUT);
        return new CheckoutPage(driver);
    }
}
