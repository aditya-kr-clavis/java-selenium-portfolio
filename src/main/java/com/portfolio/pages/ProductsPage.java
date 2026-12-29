package com.portfolio.pages;

import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class ProductsPage extends BasePage {
    private static final By TITLE = dataTest("title");
    private static final By PRICES = dataTest("inventory-item-price");
    private static final By SORT = dataTest("product-sort-container");
    private static final By CART = dataTest("shopping-cart-link");
    private static final By CART_COUNT = dataTest("shopping-cart-badge");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public String title() {
        return text(TITLE);
    }

    /** Example: "Sauce Labs Backpack". */
    public ProductsPage addToCart(String productName) {
        click(dataTest("add-to-cart-" + productName.toLowerCase().replace(' ', '-')));
        return this;
    }

    public String cartCount() {
        return text(CART_COUNT);
    }

    public ProductsPage sortBy(String visibleText) {
        new Select(visible(SORT)).selectByVisibleText(visibleText);
        return this;
    }

    public List<BigDecimal> prices() {
        visible(PRICES);
        return texts(PRICES).stream().map(price -> new BigDecimal(price.replace("$", ""))).toList();
    }

    public CartPage openCart() {
        click(CART);
        return new CartPage(driver);
    }
}
