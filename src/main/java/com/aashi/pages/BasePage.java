package com.aashi.pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * BasePage — the parent class of ALL page classes.
 *
 * Every page in your application will extend this class.
 * This means every page automatically gets:
 *   - the WebDriver (to control the browser)
 *   - the WebDriverWait (for explicit waits)
 *   - the Logger (for professional logging)
 *   - common methods: open(), close(), getTitle()
 *
 * WHY abstract?
 *   Because you never "open BasePage" — it is not a real page.
 *   abstract prevents anyone writing: new BasePage(driver) by mistake.
 *   You only ever open LoginPage, HomePage, etc.
 */
public abstract class BasePage {

    // protected = accessible in this class AND all child classes
    // private   = only in this class (child classes couldn't use driver)
    protected WebDriver driver;
    protected WebDriverWait wait;

    // Logger: professional logging instead of System.out.println
    // Each class gets its own logger with its class name as identifier
    protected static final Logger log = LogManager.getLogger(BasePage.class);

    // DEFAULT WAIT TIME — all pages use 10 seconds unless overridden
    private static final int DEFAULT_WAIT_SECONDS = 10;

    /**
     * Constructor — runs every time a page object is created.
     *
     * super(driver) in child classes calls this constructor.
     * PageFactory.initElements() initialises all @FindBy annotations.
     */
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_WAIT_SECONDS));

        // This line activates @FindBy annotations in child page classes
        // Without this, @FindBy fields will be null and throw NullPointerException
        PageFactory.initElements(driver, this);

        log.info("Initialised page: {}", this.getClass().getSimpleName());
    }

    // ─────────────────────────────────────────────────────────
    // COMMON METHODS — available in every page class for free
    // ─────────────────────────────────────────────────────────

    /**
     * Opens a URL in the browser.
     * Used like: loginPage.open("https://the-internet.herokuapp.com/login")
     */
    public void open(String url) {
        log.info("Opening URL: {}", url);
        driver.get(url);
    }

    /**
     * Closes the entire browser (all tabs).
     * Use this in @After hook, not in individual tests.
     */
    public void close() {
        log.info("Closing browser");
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Gets the current browser tab title.
     *
     * WHY abstract?
     *   Each page has a different title. LoginPage shows "Login",
     *   HomePage shows "Dashboard", etc.
     *   By making this abstract, we FORCE every page class
     *   to implement its own version. No page can forget.
     *
     * @return the text shown in the browser tab
     */
    public abstract String getTitle();

    /**
     * Gets the current URL from the browser address bar.
     * Useful for asserting redirects after login.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Checks if the current page title contains the given text.
     * Usage: Assert.assertTrue(loginPage.titleContains("Login"))
     */
    public boolean titleContains(String text) {
        return driver.getTitle().contains(text);
    }
}
