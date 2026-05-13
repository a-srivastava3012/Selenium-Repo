package com.aashi.hooks;

import com.aashi.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    private static final Logger log = LogManager.getLogger(Hooks.class);

    @Before
    public void setUp(Scenario scenario) {
        log.info("══════════════════════════════════════════");
        log.info("STARTING SCENARIO: {}", scenario.getName());
        log.info("TAGS: {}", scenario.getSourceTagNames());
        log.info("══════════════════════════════════════════");

        DriverManager.initDriver();
    }
    @After(order = 1)
    public void tearDown(Scenario scenario) {
        log.info("══════════════════════════════════════════");
        log.info("FINISHED SCENARIO: {} — STATUS: {}", scenario.getName(), scenario.getStatus());

        // Take screenshot if the scenario FAILED
        if (scenario.isFailed()) {
            log.warn("Scenario FAILED. Capturing screenshot...");
            try {
                byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                        .getScreenshotAs(OutputType.BYTES);

                // Attach screenshot to Cucumber HTML report
                // Also picked up by Allure automatically
                scenario.attach(screenshot, "image/png", scenario.getName());
                log.info("Screenshot attached to report");
            } catch (Exception e) {
                log.error("Could not take screenshot: {}", e.getMessage());
            }
        }

        // ALWAYS close the browser after each scenario
        DriverManager.quitDriver();

        log.info("══════════════════════════════════════════");
    }
}
