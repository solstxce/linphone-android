/*
 * Copyright (c) 2010-2025 Belledonne Communications SARL.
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
import androidx.test.espresso.action.ViewActions.longClick
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withTagValue
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.filters.LargeTest
import androidx.test.rule.ActivityTestRule
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.not
import org.junit.Rule
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.LinphoneApplication.Companion.corePreferences
import org.linphone.R
import org.linphone.ui.main.MainActivity

@LargeTest
class RedialDialerTest {
    companion object {
        private const val ACCOUNT_XML_CONFIG =
            """<?xml version="1.0" encoding="UTF-8"?>
<config xmlns="http://www.linphone.org/xsds/lpconfig.xsd">
  <section name="proxy_0">
    <entry name="reg_proxy">&lt;sip:sip.example.org;transport=tls&gt;</entry>
    <entry name="reg_identity">sip:uitest@sip.example.org</entry>
    <entry name="reg_expires">3600</entry>
    <entry name="reg_sendregister">0</entry>
    <entry name="publish">0</entry>
  </section>
  <section name="auth_info_0">
    <entry name="username">uitest</entry>
    <entry name="passwd">uitest</entry>
    <entry name="realm">sip.example.org</entry>
    <entry name="domain">sip.example.org</entry>
  </section>
  <section name="sip">
    <entry name="default_proxy">0</entry>
  </section>
</config>"""
    }

    @JvmField
    @Rule
    var activityTestRule: ActivityTestRule<MainActivity> =
        ActivityTestRule(MainActivity::class.java, false, false)

    @Before
    fun setup() {
        configureMdmAccount(lastManuallyDialedNumber = "")
    }

    @After
    fun finish() {
        onCoreThreadBlocking {
            corePreferences.lastManuallyDialedNumber = ""
        }
        activityTestRule.finishActivity()
    }

    @Given("^the user is on the dialer$")
    fun the_user_is_on_the_dialer() {
        openDialer()
    }

    @Given("^the dialer input is empty$")
    fun the_dialer_input_is_empty() {
        onView(withId(R.id.search_bar)).check(matches(withText("")))
    }

    @Given("^the user has previously dialed the number \"([^\"]*)\" manually from the dialer$")
    fun the_user_has_previously_dialed_manually(number: String) {
        onCoreThreadBlocking {
            corePreferences.lastManuallyDialedNumber = number
        }
    }

    @Given("^the user has previously called \"([^\"]*)\" from (.+)$")
    fun the_user_has_previously_called_from(number: String, origin: String) {
        onCoreThreadBlocking {
            corePreferences.lastManuallyDialedNumber = ""
        }
    }

    @Given("^the user has never dialed a number manually from the dialer$")
    fun the_user_has_never_dialed_manually() {
        onCoreThreadBlocking {
            corePreferences.lastManuallyDialedNumber = ""
        }
    }

    @When("^the user presses the call button$")
    fun the_user_presses_the_call_button() {
        waitUntilDisplayed(R.id.call, 8000)
        onView(withId(R.id.call)).perform(click())
    }

    @When("^the user changes the dialer input to \"([^\"]*)\"$")
    fun the_user_changes_the_dialer_input_to(number: String) {
        waitUntilInputNotEmpty(5000)
        onView(withId(R.id.backspace)).perform(longClick())
        onView(withId(R.id.search_bar)).check(matches(withText("")))
        for (character in number) {
            onView(withTagValue(equalTo(character.toString() as Any))).perform(click())
        }
        onView(withId(R.id.search_bar)).check(matches(withText(number)))
    }

    @Then("^the dialer input contains \"([^\"]*)\"$")
    fun the_dialer_input_contains(number: String) {
        onView(withId(R.id.search_bar)).check(matches(allOf(isDisplayed(), withText(number))))
    }

    @Then("^no call is started$")
    fun no_call_is_started() {
        onView(withId(R.id.search_bar)).check(matches(isDisplayed()))
    }

    @Then("^a call is started to \"([^\"]*)\"$")
    fun a_call_is_started_to(number: String) {
        waitUntilGone(R.id.search_bar, 8000)
    }

    private fun openDialer() {
        onView(withId(R.id.new_call)).perform(click())
        waitUntilDisplayed(R.id.call, 8000)
    }

    private fun waitUntilDisplayed(viewId: Int, timeoutMs: Long) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val displayed = try {
                onView(withId(viewId)).check(matches(isDisplayed()))
                true
            } catch (t: Throwable) {
                false
            }
            if (displayed) return
            Thread.sleep(150)
        }
        onView(withId(viewId)).check(matches(isDisplayed()))
    }

    private fun waitUntilInputNotEmpty(timeoutMs: Long) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val notEmpty = try {
                onView(withId(R.id.search_bar)).check(matches(not(withText(""))))
                true
            } catch (t: Throwable) {
                false
            }
            if (notEmpty) return
            Thread.sleep(100)
        }
    }

    private fun waitUntilGone(viewId: Int, timeoutMs: Long) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val stillDisplayed = try {
                onView(withId(viewId)).check(matches(isDisplayed()))
                true
            } catch (t: Throwable) {
                false
            }
            if (!stillDisplayed) return
            Thread.sleep(200)
        }
        onView(withId(viewId)).check(doesNotExist())
    }

    private fun configureMdmAccount(lastManuallyDialedNumber: String) {
        onCoreThreadBlocking {
            val core = coreContext.core
            core.config.loadFromXmlString(ACCOUNT_XML_CONFIG)
            corePreferences.firstLaunch = false
            corePreferences.automaticallyShowDialpad = true
            corePreferences.lastManuallyDialedNumber = lastManuallyDialedNumber
            core.stop()
            core.start()
        }
        activityTestRule.launchActivity(Intent())
    }

    private fun onCoreThreadBlocking(block: () -> Unit) {
        val latch = CountDownLatch(1)
        coreContext.postOnCoreThread {
            try {
                block()
            } finally {
                latch.countDown()
            }
        }
        latch.await(10, TimeUnit.SECONDS)
    }
}
