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
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SmallTest
import androidx.test.rule.ActivityTestRule
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import junit.framework.TestCase.assertNotNull
import org.junit.Rule
import org.junit.runner.RunWith
import org.linphone.ui.welcome.WelcomeActivity

@SmallTest
@RunWith(AndroidJUnit4::class)
class WelcomeActivityTest {
    @JvmField
    @Rule
    var activityTestRule: ActivityTestRule<WelcomeActivity> = ActivityTestRule(WelcomeActivity::class.java)

    @Rule
    lateinit var activity: WelcomeActivity

    @Before()
    fun setup() {
        activityTestRule.launchActivity(Intent())
        activity = activityTestRule.activity
    }

    @After()
    fun finish() {
        activityTestRule.finishActivity()
    }

    @Given("^I have a welcome Activity")
    fun I_have_a_login_activity() {
        assertNotNull(activity)
    }

    @When("^I press skip")
    fun I_press_skip() {

    }

    @Then("^I should be sent to the assistant Activity")
    fun I_should_be_sent_to_the_assistant_activity() {

    }
}
