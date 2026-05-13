# Aashi SDET — Selenium + Cucumber Framework

Java | Selenium 4 | Cucumber 7 | TestNG | Allure Reports | Log4j2

---

## Project Structure

```
selenium-framework/
│
├── pom.xml                            ← All dependencies (Selenium, Cucumber, TestNG, Allure)
├── testng.xml                         ← TestNG suite config (parallel, thread-count)
│
├── src/
│   ├── main/java/com/aashi/
│   │   ├── pages/
│   │   │   ├── BasePage.java          ← Parent of all pages (driver, wait, open, close)
│   │   │   ├── LoginPage.java         ← Login page locators + actions
│   │   │   └── HomePage.java          ← Secure/home page locators + actions
│   │   ├── utils/
│   │   │   └── DriverManager.java     ← Creates/destroys WebDriver (ThreadLocal for parallel)
│   │   └── config/
│   │       └── ConfigReader.java      ← Reads environment config from .properties files
│   │
│   └── test/
│       ├── java/com/aashi/
│       │   ├── stepdefinitions/
│       │   │   └── LoginSteps.java    ← Connects feature file steps to page class methods
│       │   ├── hooks/
│       │   │   └── Hooks.java         ← @Before (start browser) @After (screenshot + close)
│       │   └── runners/
│       │       └── TestRunner.java    ← Entry point: tells Cucumber where features/glue are
│       │
│       └── resources/
│           ├── features/
│           │   └── login.feature      ← BDD scenarios in plain English (Gherkin)
│           ├── config/
│           │   └── test.properties    ← URLs, credentials for test environment
│           └── log4j2.xml             ← Logging configuration
```

---

## How the Layers Connect

```
login.feature          "When user enters username 'tomsmith'"
      ↓
LoginSteps.java        @When → loginPage.enterUsername(username)
      ↓
LoginPage.java         usernameField.sendKeys(username)
      ↓
BasePage.java          driver + wait (inherited by LoginPage)
      ↓
DriverManager.java     Provides the WebDriver instance
```

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Chrome browser installed
- IntelliJ IDEA (recommended)

---

## How to Run

```bash
# Run all tests
mvn clean test

# Run only smoke tests
mvn clean test -Dcucumber.filter.tags="@smoke"

# Run on Firefox
mvn clean test -Dbrowser=firefox

# Run headlessly (no browser UI — for CI/CD)
mvn clean test -Dheadless=true

# View Allure report after tests
mvn allure:serve
```

---

## Where is the Application Hosted?

**Practice site (free):** https://the-internet.herokuapp.com

This is a deliberately built website for Selenium practice.
It has: login, alerts, frames, drag-and-drop, file upload, and more.

**In your real job:** Replace `base.url` in `test.properties` with your application URL.
No code changes needed — just change the config file.

---

## Adding a New Page

1. Create `YourPage.java` in `src/main/java/com/aashi/pages/`
2. Extend `BasePage`
3. Add `@FindBy` locators
4. Add action methods
5. Create `yourpage.feature` in `src/test/resources/features/`
6. Create `YourPageSteps.java` in `src/test/java/com/aashi/stepdefinitions/`
