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

import android.content.Intent
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.filters.LargeTest
import androidx.test.rule.ActivityTestRule
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.Scenario
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.hamcrest.Matchers.not
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.R
import org.linphone.ui.assistant.AssistantActivity

@LargeTest
class LoginTests {
    companion object {
        private const val EXISTING_USERNAME = "android"
        private const val NOT_EXISTING_USERNAME = "fake_account"
        private const val PASSWORD = "secret"
    }

    var activityTestRule: ActivityTestRule<AssistantActivity> =
        ActivityTestRule(AssistantActivity::class.java, false, false)

    @Before
    fun before(scenario: Scenario) {
        // Hooks are global: only run them for the feature(s) this class implements
        if (!scenario.isFeature("login.feature")) return

        setupTestDnsEntries()
        Intents.init()
        activityTestRule.launchActivity(Intent())
    }

    @After
    fun after(scenario: Scenario) {
        if (!scenario.isFeature("login.feature")) return

        Intents.release()
        activityTestRule.finishActivity()
        clearTestDnsEntries()
    }

    // ========== Given steps ==========

    @Given("the user is on the login screen")
    fun userIsOnLoginScreen() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
    }

    @Given("the user provides no information on the login screen")
    fun userProvidesNoInformationOnLoginScreen() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
        onView(withId(R.id.sip_identity)).perform(replaceText(""))
        onView(withId(R.id.password)).perform(replaceText(""))
    }

    @Given("the user provides only the username on the login screen")
    fun userProvidesOnlyUsernameOnLoginScreen() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
        onView(withId(R.id.sip_identity)).perform(replaceText(EXISTING_USERNAME))
        onView(withId(R.id.password)).perform(replaceText(""))
    }

    @Given("the user provides only the password on the login screen")
    fun userProvidesOnlyPasswordOnLoginScreen() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
        onView(withId(R.id.sip_identity)).perform(replaceText(""))
        onView(withId(R.id.password)).perform(replaceText(PASSWORD))
    }

    @Given("the user provides well-formed but invalid Linphone account credentials")
    fun userProvidesWellFormedButInvalidCredentials() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
        onView(withId(R.id.sip_identity)).perform(replaceText(NOT_EXISTING_USERNAME))
        onView(withId(R.id.password)).perform(replaceText(PASSWORD))
    }

    @Given("the user provides valid Linphone account credentials")
    fun userProvidesValidCredentials() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
        onView(withId(R.id.sip_identity)).perform(replaceText(EXISTING_USERNAME))
        onView(withId(R.id.password)).perform(replaceText(PASSWORD))
    }

    // ========== When steps ==========

    @When("the user signs in")
    fun userSignIn() {
        onView(withId(R.id.login)).perform(click())
    }

    // ========== Then steps ==========

    @Then("the user cannot sign in")
    fun userCannotSignIn() {
        onView(withId(R.id.login)).check(matches(not(isEnabled())))
    }

    @Then("the user is informed that the credentials are incorrect")
    fun userIsInformedCredentialsAreIncorrect() {
        Thread.sleep(1000)
        onView(withText(R.string.assistant_account_login_forbidden_error)).check(matches(isDisplayed()))
    }

    @Then("the user is not logged in")
    fun userIsNotLoggedIn() {
        Thread.sleep(1000)
        assert(coreContext.core.accountList.size == 0)
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
    }

    @Then("the user is logged in with the Linphone account")
    fun userIsLoggedInWithTheLinphoneAccount() {
        Thread.sleep(1000)
        assert(coreContext.core.accountList.size == 1)
    }
}
