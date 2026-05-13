package com.aashi.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;

/**
 * DriverManager — single place that creates and destroys WebDriver.
 *
 * WHY ThreadLocal<WebDriver>?
 *   When tests run in PARALLEL, each thread needs its OWN browser.
 *   ThreadLocal gives each thread its own copy of the WebDriver.
 *   Without ThreadLocal, Thread 1 might close Thread 2's browser!
 *
 * HOW TO USE:
 *   DriverManager.initDriver()       — in @Before / Hooks
 *   DriverManager.getDriver()        — in page classes and step definitions
 *   DriverManager.quitDriver()       — in @After / Hooks
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    // ThreadLocal: each test thread gets its OWN driver instance
    private static final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    // Private constructor — nobody should create DriverManager objects
    // All methods are static. Usage: DriverManager.getDriver() not new DriverManager().getDriver()
    private DriverManager() {}

    /**
     * Creates a new WebDriver based on the 'browser' system property.
     *
     * How browser is set:
     *   - Default: "chrome" (from pom.xml <browser> property)
     *   - From command line: mvn test -Dbrowser=firefox
     *   - From Jenkins: pass as build parameter
     *
     * How headless is set:
     *   - mvn test -Dheadless=true  → browser runs without UI (faster in CI)
     */
    public static void initDriver() {
        String browser  = System.getProperty("browser", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        log.info("Initialising {} browser. Headless: {}", browser, headless);

        WebDriver driver;

        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                }
                chromeOptions.addArguments("--start-maximized");
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        // Store this driver in ThreadLocal for THIS thread only
        driverThread.set(driver);
        log.info("Browser started: {}", browser);
    }

    /**
     * Returns the WebDriver for the CURRENT thread.
     * Called by page classes: new LoginPage(DriverManager.getDriver())
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThread.get();
        if (driver == null) {
            throw new RuntimeException(
                "WebDriver not initialised. Call DriverManager.initDriver() in @Before hook first."
            );
        }
        return driver;
    }

    /**
     * Closes the browser and removes driver from ThreadLocal.
     * ALWAYS call this in @After hook to prevent browser leaks.
     */
    public static void quitDriver() {
        WebDriver driver = driverThread.get();
        if (driver != null) {
            log.info("Closing browser");
            driver.quit();
            driverThread.remove();  // CRITICAL: removes from ThreadLocal to prevent memory leak
        }
    }
}
