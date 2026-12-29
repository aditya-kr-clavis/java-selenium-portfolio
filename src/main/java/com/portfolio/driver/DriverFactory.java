package com.portfolio.driver;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.portfolio.config.Config;

/**
 * Opens and closes browsers. ThreadLocal gives each test thread its own browser,
 * so tests that run at the same time do not disturb each other.
 */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver start() {
        WebDriver driver = create(Config.get("browser").toLowerCase());
        DRIVER.set(driver);
        return driver;
    }

    /** Returns this thread's browser, or null when it has none (for example in API tests). */
    public static WebDriver current() {
        return DRIVER.get();
    }

    public static void stop() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            DRIVER.remove();
            driver.quit();
        }
    }

    private static WebDriver create(String browser) {
        return switch (browser) {
        	case "chrome" -> chrome();
            case "edge" -> new EdgeDriver(chromium(new EdgeOptions()));
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (Config.getBoolean("headless")) {
                    options.addArguments("-headless");
                }
                options.addArguments(extraArgs());
                yield new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException("Unknown browser: " + browser);
        };
    }
    private static WebDriver chrome() {
        ChromeOptions options = chromium(new ChromeOptions());
        String gridUrl = Config.get("grid.url");
        if (gridUrl.isEmpty()) {
            return new ChromeDriver(options);
        }
        try {
            return new RemoteWebDriver(new URL(gridUrl), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Wrong grid.url: " + gridUrl, e);
        }
    }

    private static <T extends ChromiumOptions<T>> T chromium(T options) {
        options.addArguments("--window-size=1400,1000");
        if (Config.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments(extraArgs());
        // Stops the "save password" and "password found in a breach" pop-ups from covering the page.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return options;
    }

    private static List<String> extraArgs() {
        return Arrays.stream(Config.get("browser.args").split(","))
                .map(String::trim)
                .filter(arg -> !arg.isEmpty())
                .toList();
    }
}
