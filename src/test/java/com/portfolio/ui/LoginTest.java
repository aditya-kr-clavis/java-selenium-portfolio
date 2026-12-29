package com.portfolio.ui;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseUiTest {

    @Test
    public void validUserSeesProducts() {
        assertThat(loggedIn().title()).isEqualTo("Products");
    }

    @DataProvider
    public Object[][] badLogins() {
        return new Object[][] {
                {"standard_user", "wrong_password", "Username and password do not match"},
                {"locked_out_user", "secret_sauce", "this user has been locked out"},
                {"", "secret_sauce", "Username is required"},
                {"standard_user", "", "Password is required"},
        };
    }

    @Test(dataProvider = "badLogins")
    public void badLoginShowsClearError(String username, String password, String expected) {
        String error = loginPage().loginExpectingError(username, password);
        assertThat(error).contains(expected);
    }
}
