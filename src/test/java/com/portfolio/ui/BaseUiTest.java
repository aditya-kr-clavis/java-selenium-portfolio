package com.portfolio.ui;

import com.portfolio.config.Config;
import com.portfolio.driver.DriverFactory;
import com.portfolio.pages.LoginPage;
import com.portfolio.pages.ProductsPage;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Gives every UI test a fresh browser, so no test depends on another. */
public abstract class BaseUiTest {

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        DriverFactory.start();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverFactory.stop();
    }

    protected LoginPage loginPage() {
        return new LoginPage(DriverFactory.current()).open();
    }

    protected ProductsPage loggedIn() {
        return loginPage().loginAs(Config.get("ui.user"), Config.get("ui.password"));
    }
}
