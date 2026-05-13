# login.feature
# Written in Gherkin — plain English that anyone can read and understand.
# Business analysts, developers, testers all read this same file.
#
# This file describes WHAT to test. Not HOW.
# The HOW is in LoginSteps.java (step definitions).
#
# TARGET: https://the-internet.herokuapp.com/login

Feature: Login Functionality
  As a registered user
  I want to log into the application
  So that I can access the secure area

  # Background runs before EVERY scenario in this file
  # Like a @Before that's written in Gherkin
  Background:
    Given user is on the login page

  # ─── Happy Path ───────────────────────────────────────
  @smoke @regression
  Scenario: Successful login with valid credentials
    When user enters username "tomsmith" and password "SuperSecretPassword!"
    And user clicks the login button
    Then user should land on the secure page
    And user should see success message containing "You logged into a secure area"

  # ─── Negative Test: Wrong Username ────────────────────
  @regression
  Scenario: Failed login with invalid username
    When user enters username "wronguser" and password "SuperSecretPassword!"
    And user clicks the login button
    Then user should see error message containing "Your username is invalid"

  # ─── Negative Test: Wrong Password ────────────────────
  @regression
  Scenario: Failed login with invalid password
    When user enters username "tomsmith" and password "wrongpassword"
    And user clicks the login button
    Then user should see error message containing "Your password is invalid"

  # ─── Data Driven: Multiple Users ──────────────────────
  # Scenario Outline runs the same scenario with different data
  # Each row in Examples = one test execution
  @regression
  Scenario Outline: Login with multiple credential combinations
    When user enters username "<username>" and password "<password>"
    And user clicks the login button
    Then user should see message "<expected_message>"

    Examples:
      | username  | password             | expected_message              |
      | tomsmith  | SuperSecretPassword! | You logged into a secure area |
      | wronguser | anypassword          | Your username is invalid      |
      | tomsmith  | wrongpassword        | Your password is invalid      |

  # ─── Logout Flow ──────────────────────────────────────
  @smoke
  Scenario: User can log out after login
    When user enters username "tomsmith" and password "SuperSecretPassword!"
    And user clicks the login button
    Then user should land on the secure page
    When user clicks the logout button
    Then user should be redirected to the login page
