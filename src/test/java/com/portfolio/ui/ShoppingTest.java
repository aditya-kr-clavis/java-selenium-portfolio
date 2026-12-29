package com.portfolio.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.testng.annotations.Test;

import com.portfolio.pages.CartPage;
import com.portfolio.pages.CheckoutPage;
import com.portfolio.pages.ProductsPage;

public class ShoppingTest extends BaseUiTest {
    private static final String BACKPACK = "Sauce Labs Backpack";
    private static final String BIKE_LIGHT = "Sauce Labs Bike Light";

    @Test
    public void productsSortByPriceLowToHigh() {
        List<BigDecimal> prices = loggedIn().sortBy("Price (low to high)").prices();
        assertThat(prices).hasSizeGreaterThan(1).isSorted();
    }

    @Test
    public void addedProductsAppearInCart() {
        ProductsPage products = loggedIn().addToCart(BACKPACK).addToCart(BIKE_LIGHT);
        assertThat(products.cartCount()).isEqualTo("2");
        assertThat(products.openCart().itemNames()).containsExactly(BACKPACK, BIKE_LIGHT);
    }
    
 // new test
    @Test
    public void removedProductLeavesCart() {
        CartPage cart = loggedIn().addToCart(BACKPACK).addToCart(BIKE_LIGHT).openCart();
        cart.remove(BACKPACK);
        assertThat(cart.itemNames()).containsExactly(BIKE_LIGHT);
    }

    @Test
    public void customerCanPlaceOrder() {
        CheckoutPage checkout = loggedIn().addToCart(BACKPACK).openCart().checkout()
                .enterDetails("Test", "User", "560001");
        assertThat(checkout.total()).isEqualByComparingTo(checkout.subtotal().add(checkout.tax()));
        assertThat(checkout.finish().confirmation()).isEqualTo("Thank you for your order!");
    }

    @Test
    public void checkoutNeedsPostalCode() {
        CheckoutPage checkout = loggedIn().addToCart(BACKPACK).openCart().checkout()
                .enterDetails("Test", "User", "");
        assertThat(checkout.error()).isEqualTo("Error: Postal Code is required");
    }
}
