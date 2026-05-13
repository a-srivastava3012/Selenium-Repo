package com.aashi.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestRunner — the entry point for running ALL Cucumber tests.
 *
 * HOW IT WORKS:
 *   1. Maven runs: mvn test
 *   2. Surefire plugin finds TestRunner (configured in testng.xml)
 *   3. TestRunner scans 'features' folder for .feature files
 *   4. TestRunner finds step definitions in 'glue' packages
 *   5. Hooks.@Before runs → browser opens
 *   6. Each scenario executes
 *   7. Hooks.@After runs → browser closes, screenshot on failure
 *   8. Reports generated in target/allure-results/
 *
 * TO RUN SPECIFIC TAGS:
 *   mvn test -Dcucumber.filter.tags="@smoke"
 *   mvn test -Dcucumber.filter.tags="@regression and not @slow"
 *
 * TO RUN SPECIFIC FEATURE:
 *   mvn test -Dcucumber.features="src/test/resources/features/login.feature"
 */
@CucumberOptions(

    // WHERE ARE THE .feature FILES?
    features = "src/test/resources/features",

    // WHERE ARE THE STEP DEFINITIONS AND HOOKS?
    // Cucumber scans these packages to find @Given @When @Then @Before @After
    glue = {
        "com.aashi.stepdefinitions",   // LoginSteps, HomeSteps, etc.
        "com.aashi.hooks"              // Hooks.java (@Before @After)
    },

    // REPORTING PLUGINS
    plugin = {
        "pretty",                                          // readable console output
        "html:target/cucumber-reports/report.html",        // Cucumber HTML report
        "json:target/cucumber-reports/report.json",        // JSON for CI tools
        "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm" // Allure report
    },

    // Show full step details in console (not just . for pass, F for fail)
    monochrome = true,

    // Run ONLY scenarios tagged with @smoke or @regression
    // Comment this out to run ALL scenarios
    // tags = "@smoke or @regression"

    // Show step snippets for unimplemented steps in console
    publish = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * This DataProvider controls PARALLEL execution.
     *
     * parallel = true  → each scenario runs in its own thread
     * parallel = false → scenarios run one by one (default)
     *
     * For parallel: ensure DriverManager uses ThreadLocal (already done)
     * For parallel: set thread-count in testng.xml
     */
    @Override
    @DataProvider(parallel = false) // Change to true when ready for parallel
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
