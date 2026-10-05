/*
 * Copyright (c) 2010-2026 Belledonne Communications SARL.
 *
 * This file is part of linphone-android
 * (see https://www.linphone.org).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.linphone.test

import android.app.Instrumentation
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Spinner
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.espresso.matcher.RootMatchers.isPlatformPopup
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.ActivityTestRule
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.Scenario
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.Matcher
import org.hamcrest.Matchers.containsString
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.LinphoneApplication.Companion.corePreferences
import org.linphone.R
import org.linphone.ui.assistant.AssistantActivity

@LargeTest
class RegisterTests {

    companion object {
        // Account known by the account manager platform, see login.feature
        private const val ALREADY_TAKEN_USERNAME = "android"

        // Phone number of the SIM card in the test device.
        // It has to be able to receive the SMS with the account activation code.
        private const val PHONE_NUMBER_PREFIX = "33" // France
        private const val VALID_PHONE_NUMBER = "60102030405"

        // Phone number already attached to an account on the account manager platform
        private const val ALREADY_TAKEN_PHONE_NUMBER = "60102030405"

        private const val PASSWORD = "secret"

        private const val DEFAULT_TIMEOUT_MS = 10000L
        private const val NETWORK_TIMEOUT_MS = 30000L
    }

    // Username unique to this test run, to prevent "username already taken" errors
    private val username = "test" + System.currentTimeMillis()

    var activityTestRule: ActivityTestRule<AssistantActivity> =
        ActivityTestRule(AssistantActivity::class.java, false, false)

    @Before
    fun before(scenario: Scenario) {
        // Hooks are global: only run them for the feature(s) this class implements
        if (!scenario.isFeature("register.feature")) return

        setupTestDnsEntries()
        Intents.init()
        activityTestRule.launchActivity(Intent())
    }

    @After
    fun after(scenario: Scenario) {
        if (!scenario.isFeature("register.feature")) return

        Intents.release()
        activityTestRule.finishActivity()
        clearTestDnsEntries()
    }

    // ========== Utility functions ==========

    private fun goToLoginScreen() {
        // Skip the permissions page if it is displayed
        try {
            onView(withId(R.id.permissions_skip)).perform(click())
        } catch (e: Throwable) {
            // Permissions page isn't displayed
        }
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
    }

    private fun goToRegisterScreen() {
        goToLoginScreen()
        onView(withId(R.id.register)).perform(click())
        acceptTermsAndPrivacyPolicyIfAsked()
        waitUntilViewIsDisplayed(withId(R.id.register_title))
    }

    private fun setTermsAndPrivacyPolicyAccepted(accepted: Boolean) {
        corePreferences.conditionsAndPrivacyPolicyAccepted = accepted
        // Restart the assistant so its view models read the new flag value
        activityTestRule.finishActivity()
        activityTestRule.launchActivity(Intent())
        goToLoginScreen()
    }

    private fun acceptTermsAndPrivacyPolicyIfAsked() {
        try {
            onView(withText(R.string.assistant_dialog_general_terms_and_privacy_policy_title))
                .check(matches(isDisplayed()))
            onView(withId(R.id.confirm)).perform(click())
        } catch (e: Throwable) {
            // Terms & privacy policy have already been accepted
        }
    }

    private fun waitUntilViewIsDisplayed(
        matcher: Matcher<View>,
        timeout: Long = DEFAULT_TIMEOUT_MS
    ) {
        val deadline = System.currentTimeMillis() + timeout
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(matcher).check(matches(isDisplayed()))
                return
            } catch (e: Throwable) {
                // Espresso view assertion failures are Errors, not Exceptions
                lastError = e
                Thread.sleep(500)
            }
        }
        throw AssertionError("Expected view to be displayed", lastError)
    }

    private fun waitUntilPrefixSpinnerIsReady() {
        val deadline = System.currentTimeMillis() + DEFAULT_TIMEOUT_MS
        while (System.currentTimeMillis() < deadline) {
            var ready = false
            activityTestRule.runOnUiThread {
                val spinner = activityTestRule.activity.findViewById<Spinner>(R.id.prefix)
                ready = (spinner?.adapter?.count ?: 0) > 0
            }
            if (ready) return
            Thread.sleep(200)
        }
        throw AssertionError("Prefix spinner wasn't ready in time")
    }

    private fun selectPrefix(countryCallingCode: String) {
        waitUntilPrefixSpinnerIsReady()
        val deadline = System.currentTimeMillis() + DEFAULT_TIMEOUT_MS
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(withId(R.id.prefix)).perform(click())
                onData(containsString("+$countryCallingCode")).inRoot(isPlatformPopup()).perform(click())
                return
            } catch (e: Throwable) {
                // The dropdown popup might not have been opened, try again
                lastError = e
                Thread.sleep(500)
            }
        }
        throw AssertionError("Couldn't select prefix +$countryCallingCode", lastError)
    }

    private fun fillUsername(value: String) {
        onView(withId(R.id.username)).perform(replaceText(value))
    }

    private fun fillPhoneNumber(value: String) {
        onView(withId(R.id.phone_number)).perform(replaceText(value))
    }

    private fun fillPassword(value: String) {
        onView(withId(R.id.password)).perform(replaceText(value))
    }

    private fun waitUntilSmsWithActivationCodeIsReceived(): String {
        // TODO FIXME
        throw AssertionError("No SMS containing an activation code was received in time")
    }

    // ========== Given steps ==========

    @Given("the terms and privacy policy have never been accepted")
    fun termsAndPrivacyPolicyHaveNeverBeenAccepted() {
        setTermsAndPrivacyPolicyAccepted(false)
    }

    @Given("the terms and privacy policy have already been accepted")
    fun termsAndPrivacyPolicyHaveAlreadyBeenAccepted() {
        setTermsAndPrivacyPolicyAccepted(true)
    }

    @Given("the user is on the registration screen")
    fun userIsOnRegistrationScreen() {
        goToRegisterScreen()
    }

    @Given("the user chooses to register with a phone number")
    fun userChoosesToRegisterWithPhoneNumber() {
        onView(withId(R.id.prefix)).check(matches(isDisplayed()))
        onView(withId(R.id.phone_number)).check(matches(isDisplayed()))
        onView(withId(R.id.password)).check(matches(isDisplayed()))
    }

    @Given("the user chooses to register with an email")
    fun userChoosesToRegisterWithEmail() {
        // Prevent the web browser from actually opening, the intent will be recorded
        val url = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.web_platform_register_email_url)
        Intents.intending(allOf(hasAction(Intent.ACTION_VIEW), hasData(Uri.parse(url))))
            .respondWith(Instrumentation.ActivityResult(0, null))

        onView(withId(R.id.create_email_account)).perform(click())
    }

    @Given("the user provides no information on the registration screen")
    fun userProvidesNoInformationOnRegistrationScreen() {
        fillUsername("")
        fillPhoneNumber("")
        fillPassword("")
    }

    @Given("the user provides only the username on the registration screen")
    fun userProvidesOnlyTheUsernameOnRegistrationScreen() {
        fillPhoneNumber("")
        fillPassword("")
        fillUsername(username)
    }

    @Given("the user provides only the prefix on the registration screen")
    fun userProvidesOnlyThePrefixOnRegistrationScreen() {
        // The prefix (dial plan) is selected by default
        fillUsername("")
        fillPhoneNumber("")
        fillPassword("")
    }

    @Given("the user provides only the password on the registration screen")
    fun userProvidesOnlyThePasswordOnRegistrationScreen() {
        fillUsername("")
        fillPhoneNumber("")
        fillPassword(PASSWORD)
    }

    @Given("the user provides only the phone number on the registration screen")
    fun userProvidesOnlyThePhoneNumberOnRegistrationScreen() {
        fillUsername("")
        fillPassword("")
        fillPhoneNumber(VALID_PHONE_NUMBER)
    }

    @Given("the user provides all fields except the username on the registration screen")
    fun userProvidesAllFieldsExceptTheUsernameOnRegistrationScreen() {
        fillPhoneNumber(VALID_PHONE_NUMBER)
        fillPassword(PASSWORD)
    }

    @Given("the user provides all fields except the prefix on the registration screen")
    fun userProvidesAllFieldsExceptThePrefixOnRegistrationScreen() {
        // The prefix (dial plan) is selected by default
        fillUsername(username)
        fillPhoneNumber(VALID_PHONE_NUMBER)
        fillPassword(PASSWORD)
    }

    @Given("the user provides all fields except the phone number on the registration screen")
    fun userProvidesAllFieldsExceptThePhoneNumberOnRegistrationScreen() {
        fillUsername(username)
        fillPassword(PASSWORD)
    }

    @Given("the user provides all fields except the password on the registration screen")
    fun userProvidesAllFieldsExceptThePasswordOnRegistrationScreen() {
        fillUsername(username)
        fillPhoneNumber(VALID_PHONE_NUMBER)
    }

    @Given("the user provides a username that is already taken")
    fun userProvidesUsernameAlreadyTaken() {
        fillUsername(ALREADY_TAKEN_USERNAME)
    }

    @Given("the user provides a phone number that is already taken")
    fun userProvidesPhoneNumberAlreadyTaken() {
        selectPrefix(PHONE_NUMBER_PREFIX)
        fillPhoneNumber(ALREADY_TAKEN_PHONE_NUMBER)
    }

    @Given("the user provides a valid prefix, phone number and password")
    fun userProvidesValidPrefixPhoneNumberAndPassword() {
        selectPrefix(PHONE_NUMBER_PREFIX)
        fillPhoneNumber(VALID_PHONE_NUMBER)
        fillPassword(PASSWORD)
    }

    @Given("the user provides a valid username, prefix and password")
    fun userProvidesValidUsernamePrefixAndPassword() {
        fillUsername(username)
        fillPassword(PASSWORD)
    }

    @Given("the user provides a valid username, prefix, phone number and password")
    fun userProvidesValidUsernamePrefixPhoneNumberAndPassword() {
        selectPrefix(PHONE_NUMBER_PREFIX)
        fillUsername(username)
        fillPhoneNumber(VALID_PHONE_NUMBER)
        fillPassword(PASSWORD)
    }

    @Given("the user provides a valid email, password and password confirmation")
    fun userProvidesValidEmailPasswordAndPasswordConfirmation() {
        // There is no email nor password confirmation field on Android,
        // email registration is done through the web platform
        fillPassword(PASSWORD)
    }

    @Given("the user provides a valid username, password and password confirmation")
    fun userProvidesValidUsernamePasswordAndPasswordConfirmation() {
        fillUsername(username)
        fillPassword(PASSWORD)
    }

    @Given("the user provides a valid username, email, password and password confirmation")
    fun userProvidesValidUsernameEmailPasswordAndPasswordConfirmation() {
        // There is no email nor password confirmation field on Android,
        // email registration is done through the web platform
        fillUsername(username)
        fillPassword(PASSWORD)
    }

    // ========== When steps ==========

    @When("the user chooses to register")
    fun userChoosesToRegister() {
        onView(withId(R.id.register)).perform(click())
    }

    @When("the user declines the terms and privacy policy")
    fun userDeclinesTermsAndPrivacyPolicy() {
        onView(withId(R.id.cancel)).perform(click())
    }

    @When("the user accepts the terms and privacy policy")
    fun userAcceptsTermsAndPrivacyPolicy() {
        onView(withId(R.id.confirm)).perform(click())
    }

    @When("the user registers")
    fun userRegisters() {
        onView(withId(R.id.create)).perform(click())
    }

    @When("the user confirms the phone number")
    fun userConfirmsPhoneNumber() {
        waitUntilViewIsDisplayed(withText(R.string.assistant_dialog_confirm_phone_number_title))
        onView(withId(R.id.confirm)).perform(click())
    }

    @When("the user declines the phone number confirmation")
    fun userDeclinesPhoneNumberConfirmation() {
        waitUntilViewIsDisplayed(withText(R.string.assistant_dialog_confirm_phone_number_title))
        onView(withId(R.id.cancel)).perform(click())
    }

    @When("the user provides the code received by SMS")
    fun userProvidesCodeReceivedBySms() {
        val code = waitUntilSmsWithActivationCodeIsReceived()
        onView(withId(R.id.code_first_digit)).perform(replaceText(code[0].toString()))
        onView(withId(R.id.code_second_digit)).perform(replaceText(code[1].toString()))
        onView(withId(R.id.code_third_digit)).perform(replaceText(code[2].toString()))
        onView(withId(R.id.code_last_digit)).perform(replaceText(code[3].toString()))
    }

    // ========== Then steps ==========

    @Then("the user is asked to accept the terms and privacy policy")
    fun userIsAskedToAcceptTermsAndPrivacyPolicy() {
        waitUntilViewIsDisplayed(
            withText(R.string.assistant_dialog_general_terms_and_privacy_policy_title)
        )
    }

    @Then("the user is back on the login screen")
    fun userIsBackOnLoginScreen() {
        waitUntilViewIsDisplayed(withId(R.id.login_title))
    }

    @Then("the user proceeds to the registration screen")
    fun userProceedsToRegistrationScreen() {
        waitUntilViewIsDisplayed(withId(R.id.register_title))
    }

    @Then("the user proceeds directly to the registration screen")
    fun userProceedsDirectlyToRegistrationScreen() {
        onView(withId(R.id.register_title)).check(matches(isDisplayed()))
        // The terms & privacy policy dialog was never shown
        onView(
            withText(R.string.assistant_dialog_general_terms_and_privacy_policy_title)
        ).check(doesNotExist())
    }

    @Then("the user cannot register")
    fun userCannotRegister() {
        onView(withId(R.id.register_title)).check(matches(isDisplayed()))
    }

    @Then("the user is informed that the username is already taken")
    fun userIsInformedUsernameAlreadyTaken() {
        Thread.sleep(1000)
        waitUntilViewIsDisplayed(withId(R.id.username_error), NETWORK_TIMEOUT_MS)
    }

    @Then("the user is informed that the phone number is already taken")
    fun userIsInformedPhoneNumberAlreadyTaken() {
        waitUntilViewIsDisplayed(
            withText(R.string.assistant_dialog_phone_number_validation_not_available_title),
            NETWORK_TIMEOUT_MS
        )
    }

    @Then("the user is not asked for the code received by SMS")
    fun userIsNotAskedForCodeReceivedBySms() {
        onView(withId(R.id.register_code_confirmation_title)).check(doesNotExist())
    }

    @Then("the user is asked for the code received by SMS")
    fun userIsAskedForCodeReceivedBySms() {
        waitUntilViewIsDisplayed(withId(R.id.register_code_confirmation_title), NETWORK_TIMEOUT_MS)
    }

    @Then("the user is back on the registration form")
    fun userIsBackOnRegistrationForm() {
        waitUntilViewIsDisplayed(withId(R.id.register_title))
    }

    @Then("the user is registered and logged in")
    fun userIsRegisteredAndLoggedIn() {
        assert(coreContext.core.accountList.size == 1)
    }

    @Then("a web browser opens to complete the registration")
    fun webBrowserOpensToCompleteRegistration() {
        val url = InstrumentationRegistry.getInstrumentation().targetContext
            .getString(R.string.web_platform_register_email_url)
        Intents.intended(allOf(hasAction(Intent.ACTION_VIEW), hasData(Uri.parse(url))))
    }

    @Then("the user is not registered")
    fun userIsNotRegistered() {
        assert(coreContext.core.accountList.isEmpty())
        onView(withId(R.id.register_title)).check(matches(isDisplayed()))
    }
}
