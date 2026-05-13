package com.aashi.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * LoginPage — represents the login page of the application.
 *
 * RULE: This class only contains:
 *   1. Locators for elements ON THE LOGIN PAGE
 *   2. Methods that perform actions ON THE LOGIN PAGE
 *
 * No test assertions here. No driver.get() here.
 * Tests call methods. Methods interact with the page. Clean separation.
 *
 * TARGET SITE: https://the-internet.herokuapp.com/login
 */
public class LoginPage extends BasePage {

    // ─────────────────────────────────────────────────────────
    // LOCATORS — @FindBy annotation finds the element on page
    // PageFactory.initElements() in BasePage activates these
    // ─────────────────────────────────────────────────────────

    @FindBy(id = "username")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    // Flash message shown after login attempt (success or failure)
    @FindBy(id = "flash")
    private WebElement flashMessage;

    // ─────────────────────────────────────────────────────────
    // CONSTRUCTOR
    // ─────────────────────────────────────────────────────────

    /**
     * Constructor — MUST call super(driver).
     *
     * super(driver) runs BasePage's constructor which:
     *   - sets this.driver
     *   - sets this.wait
     *   - calls PageFactory.initElements() to activate @FindBy fields
     *
     * Without super(driver): compile error.
     */
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ─────────────────────────────────────────────────────────
    // OVERRIDING getTitle() — mandatory because BasePage declares it abstract
    // ─────────────────────────────────────────────────────────

    /**
     * Returns the browser tab title for the login page.
     * Expected: "The Internet" on the-internet.herokuapp.com
     *
     * @Override tells Java: "I am implementing the abstract method from BasePage"
     * If you misspell this method name, @Override will show a compile error.
     */
    @Override
    public String getTitle() {
        return driver.getTitle();
    }

    // ─────────────────────────────────────────────────────────
    // PAGE ACTIONS — what a user can DO on the login page
    // ─────────────────────────────────────────────────────────

    /**
     * Types username into the username field.
     * wait.until ensures the field is visible before typing.
     */
    public void enterUsername(String username) {
        log.info("Entering username: {}", username);
        wait.until(ExpectedConditions.visibilityOf(usernameField));
        usernameField.clear();
        usernameField.sendKeys(username);
    }

    /**
     * Types password into the password field.
     */
    public void enterPassword(String password) {
        log.info("Entering password");
        wait.until(ExpectedConditions.visibilityOf(passwordField));
        passwordField.clear();
        passwordField.sendKeys(password);
    }

    /**
     * Clicks the Login button.
     */
    public void clickLogin() {
        log.info("Clicking login button");
        wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginButton.click();
    }

    /**
     * Combines enterUsername + enterPassword + clickLogin.
     * This is the method your step definitions will call most often.
     * Usage: loginPage.login("tomsmith", "SuperSecretPassword!")
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /**
     * Gets the flash/alert message text shown after login attempt.
     * Used to verify: "You logged in!" or "Your username is invalid!"
     */
    public String getFlashMessage() {
        wait.until(ExpectedConditions.visibilityOf(flashMessage));
        return flashMessage.getText();
    }

    /**
     * Returns true if a flash message is currently displayed.
     */
    public boolean isFlashMessageDisplayed() {
        try {
            return flashMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
