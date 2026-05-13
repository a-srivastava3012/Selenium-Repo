package com.aashi.stepdefinitions;

import com.aashi.pages.HomePage;
import com.aashi.pages.LoginPage;
import com.aashi.utils.DriverManager;
import io.cucumber.java.en.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

/**
 * LoginSteps — the BRIDGE between feature file and page classes.
 *
 * Each method here matches exactly one step in login.feature.
 *
 * FLOW:
 *   login.feature says:  "When user enters username "tomsmith""
 *   Cucumber finds:      @When("user enters username {string}...")  ← this class
 *   Which calls:         loginPage.enterUsername(username)          ← page class
 *   Which uses Selenium: driver.findElement(By.id("username")).sendKeys(username)
 *
 * KEY RULES:
 *   ✓ Step definitions call PAGE METHODS — not Selenium directly
 *   ✓ Assertions go HERE (not in page classes)
 *   ✓ Business logic goes in page classes (not here)
 *   ✓ {string} in step matches "text in quotes" in feature file
 */
public class LoginSteps {

    private static final Logger log = LogManager.getLogger(LoginSteps.class);

    // Page objects — created using DriverManager.getDriver()
    // DriverManager started the browser in Hooks.@Before
    // We just ask for the same driver here
    private LoginPage loginPage;
    private HomePage  homePage;

    // ─────────────────────────────────────────────────────────
    // GIVEN steps — preconditions / setup
    // ─────────────────────────────────────────────────────────

    @Given("user is on the login page")
    public void userIsOnLoginPage() {
        // Create page objects here — driver is ready because @Before already ran
        loginPage = new LoginPage(DriverManager.getDriver());
        homePage  = new HomePage(DriverManager.getDriver());

        // Open the login URL
        // In real project: loginPage.open(ConfigReader.get("base.url") + "/login")
        loginPage.open("https://the-internet.herokuapp.com/login");

        log.info("User is on login page. Title: {}", loginPage.getTitle());
    }

    // ─────────────────────────────────────────────────────────
    // WHEN steps — actions performed by the user
    // ─────────────────────────────────────────────────────────

    @When("user enters username {string} and password {string}")
    public void userEntersCredentials(String username, String password) {
        // {string} in the step matches "text in double quotes" from feature file
        // Cucumber automatically extracts and passes it as parameters
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
    }

    @And("user clicks the login button")
    public void userClicksLoginButton() {
        loginPage.clickLogin();
    }

    @When("user clicks the logout button")
    public void userClicksLogoutButton() {
        homePage.clickLogout();
    }

    // ─────────────────────────────────────────────────────────
    // THEN steps — assertions / verifications
    // ─────────────────────────────────────────────────────────

    @Then("user should land on the secure page")
    public void userShouldLandOnSecurePage() {
        Assert.assertTrue(
            homePage.isOnSecurePage(),
            "Expected URL to contain '/secure' but was: " + DriverManager.getDriver().getCurrentUrl()
        );
    }

    @Then("user should see success message containing {string}")
    public void userShouldSeeSuccessMessage(String expectedText) {
        String actualMessage = homePage.getSuccessMessage();
        Assert.assertTrue(
            actualMessage.contains(expectedText),
            "Expected success message to contain '" + expectedText + "' but got: " + actualMessage
        );
    }

    @Then("user should see error message containing {string}")
    public void userShouldSeeErrorMessage(String expectedText) {
        String actualMessage = loginPage.getFlashMessage();
        Assert.assertTrue(
            actualMessage.contains(expectedText),
            "Expected error message to contain '" + expectedText + "' but got: " + actualMessage
        );
    }

    @Then("user should see message {string}")
    public void userShouldSeeMessage(String expectedText) {
        // Works for both success and error — checks flash message
        String actualMessage;
        if (homePage.isOnSecurePage()) {
            actualMessage = homePage.getSuccessMessage();
        } else {
            actualMessage = loginPage.getFlashMessage();
        }
        Assert.assertTrue(
            actualMessage.contains(expectedText),
            "Expected message containing '" + expectedText + "' but got: " + actualMessage
        );
    }

    @Then("user should be redirected to the login page")
    public void userShouldBeRedirectedToLoginPage() {
        Assert.assertTrue(
            DriverManager.getDriver().getCurrentUrl().contains("/login"),
            "Expected URL to contain '/login' after logout"
        );
    }
}
