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
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.ActivityTestRule
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.Scenario
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.linphone.LinphoneApplication.Companion.corePreferences
import org.linphone.R
import org.linphone.ui.welcome.WelcomeActivity

@LargeTest
class WelcomeTests {

    var activityTestRule: ActivityTestRule<WelcomeActivity> =
        ActivityTestRule(WelcomeActivity::class.java, false, false)

    @Before
    fun before(scenario: Scenario) {
        // Hooks are global: only run them for the feature(s) this class implements
        if (!scenario.isFeature("welcome.feature")) return

        setupTestDnsEntries()
        Intents.init()
        activityTestRule.launchActivity(Intent())
    }

    @After
    fun after(scenario: Scenario) {
        if (!scenario.isFeature("welcome.feature")) return

        Intents.release()
        activityTestRule.finishActivity()
        clearTestDnsEntries()
    }

    // ========== Given steps ==========

    @Given("the app is launched for the first time")
    fun appIsLaunchedForTheFirstTime() {
        assert(corePreferences.firstLaunch)
    }

    @Given("the welcome page is visible")
    fun welcomePageIsVisible() {
        onView(withId(R.id.welcome_title_first_line)).check(matches(isDisplayed()))
    }

    @Given("the user is on the permissions page")
    fun userIsOnPermissionsPage() {
        try {
            onView(withId(R.id.welcome_skip)).perform(click())
        } catch (e: Exception) {
            // Might already be on contacts list
        }
        onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
    }

    // ========== When steps ==========

    @When("the user navigates through the welcome page carousel")
    fun userNavigatesThroughWelcomePageCarousel() {
        onView(withId(R.id.welcome_title_first_line)).check(matches(isDisplayed()))
        onView(withId(R.id.welcome_page_1_title)).check(matches(isDisplayed()))
        onView(withId(R.id.welcome_next)).check(matches(withText(R.string.next))).perform(click())
        onView(withId(R.id.welcome_page_2_title)).check(matches(isDisplayed()))
        onView(withId(R.id.welcome_next)).check(matches(withText(R.string.next))).perform(click())
        onView(withId(R.id.welcome_page_3_title)).check(matches(isDisplayed()))
        onView(withId(R.id.welcome_next)).check(matches(withText(R.string.start))).perform(click())
        onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
    }

    @When("the user skips the welcome page")
    fun userSkipsWelcomePage() {
        onView(withId(R.id.welcome_skip)).perform(click())
    }

    @When("the user skips the permissions page")
    fun userSkipsPermissionsPage() {
        onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
        onView(withId(R.id.grant_all_permissions)).check(matches(isDisplayed()))
        onView(withId(R.id.permissions_skip)).perform(click())
    }

    @When("the user accepts the permissions")
    fun userAcceptsPermissions() {
        // Make sure permissions are granted
        try {
            onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
            onView(withId(R.id.grant_all_permissions)).check(matches(isDisplayed()))
            onView(withId(R.id.grant_all_permissions)).perform(click())

            // Handle system permission dialogs if they appear
            val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
            var allowButton =
                device.findObject(UiSelector().textMatches("(?i)ALLOW|AUTORISER|ACCEPTER|WHILE USING THE APP|LORSQUE VOUS UTILISEZ L'APPLI"))
            var tries = 0
            var clicks = 0
            while (allowButton.exists() && tries < 10) {
                allowButton.click()
                clicks += 1
                tries++
                // Wait a bit for the next one
                Thread.sleep(1000)
                allowButton =
                    device.findObject(UiSelector().textMatches("(?i)ALLOW|AUTORISER|ACCEPTER|WHILE USING THE APP|LORSQUE VOUS UTILISEZ L'APPLI"))
            }
        } catch (e: Exception) {
            // If the view is not found, permissions might already be granted
        }
    }

    // ========== Then steps ==========

    @Then("the user is redirected to the login page")
    fun userIsRedirectedToLoginPage() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
    }
}
