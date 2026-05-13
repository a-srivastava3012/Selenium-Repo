package com.aashi.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * HomePage — represents the secure area after successful login.
 *
 * TARGET PAGE: https://the-internet.herokuapp.com/secure
 * (user lands here after logging in successfully)
 */
public class HomePage extends BasePage {

    // ─────────────────────────────────────────────────────────
    // LOCATORS
    // ─────────────────────────────────────────────────────────

    // Success message shown after login: "You logged into a secure area!"
    @FindBy(css = ".flash.success")
    private WebElement successMessage;

    // Logout link in the secure area
    @FindBy(css = "a[href='/logout']")
    private WebElement logoutLink;

    // Page heading: "Secure Area"
    @FindBy(tagName = "h2")
    private WebElement pageHeading;

    // ─────────────────────────────────────────────────────────
    // CONSTRUCTOR
    // ─────────────────────────────────────────────────────────

    public HomePage(WebDriver driver) {
        super(driver);  // calls BasePage constructor
    }

    // ─────────────────────────────────────────────────────────
    // getTitle() — MUST override because BasePage declares it abstract
    // ─────────────────────────────────────────────────────────

    @Override
    public String getTitle() {
        return driver.getTitle();
    }

    // ─────────────────────────────────────────────────────────
    // PAGE ACTIONS
    // ─────────────────────────────────────────────────────────

    /**
     * Checks if the success message is visible on screen.
     * Called after login to confirm we landed on the right page.
     */
    public boolean isSuccessMessageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(successMessage));
            return successMessage.isDisplayed();
        } catch (Exception e) {
            log.warn("Success message not visible: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets the text of the success message.
     * Returns: "You logged into a secure area!"
     */
    public String getSuccessMessage() {
        wait.until(ExpectedConditions.visibilityOf(successMessage));
        return successMessage.getText();
    }

    /**
     * Gets the page heading text.
     * Returns: "Secure Area"
     */
    public String getPageHeading() {
        wait.until(ExpectedConditions.visibilityOf(pageHeading));
        return pageHeading.getText();
    }

    /**
     * Clicks the Logout link.
     * After this, user is redirected back to LoginPage.
     */
    public void clickLogout() {
        log.info("Clicking logout");
        wait.until(ExpectedConditions.elementToBeClickable(logoutLink));
        logoutLink.click();
    }

    /**
     * Checks if the user is on the secure/home page
     * by verifying the URL contains "/secure"
     */
    public boolean isOnSecurePage() {
        return driver.getCurrentUrl().contains("/secure");
    }
}
