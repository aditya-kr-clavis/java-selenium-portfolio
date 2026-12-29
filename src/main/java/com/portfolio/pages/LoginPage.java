package com.portfolio.pages;

import com.portfolio.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USERNAME = dataTest("username");
    private static final By PASSWORD = dataTest("password");
    private static final By LOGIN = dataTest("login-button");
    private static final By ERROR = dataTest("error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(Config.get("ui.url"));
        visible(LOGIN);
        return this;
    }

    /** Use when the login should work. */
    public ProductsPage loginAs(String username, String password) {
        submit(username, password);
        return new ProductsPage(driver);
    }

    /** Use when the login should fail. */
    public String loginExpectingError(String username, String password) {
        submit(username, password);
        return text(ERROR);
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN);
    }
}
