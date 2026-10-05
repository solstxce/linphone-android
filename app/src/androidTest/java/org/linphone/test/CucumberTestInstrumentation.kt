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

import android.app.Application
import android.content.Context
import android.util.Log
import io.cucumber.android.runner.CucumberAndroidJUnitRunner
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.Scenario
import io.cucumber.junit.CucumberOptions
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.linphone.LinphoneApplication
import org.linphone.LinphoneApplication.Companion.coreContext

/**
 * The CucumberOptions annotation is mandatory for exactly one of the classes in the test project.
 * Only the first annotated class that is found will be used, others are ignored. If no class is
 * annotated, an exception is thrown. This annotation does not have to placed in runner class
 */
@CucumberOptions(
    features = [
        "0_welcome/",
        "1_assistant/",
        "contacts/"
    ],
    tags = "@android"
)
class CucumberTestInstrumentation : CucumberAndroidJUnitRunner() {
    @Throws(
        ClassNotFoundException::class,
        IllegalAccessException::class,
        InstantiationException::class
    )
    @Override
    override fun newApplication(
        cl: ClassLoader,
        className: String,
        context: Context
    ): Application {
        return super.newApplication(cl, LinphoneApplication::class.java.getName(), context)
    }

    @Before
    fun before(scenario: Scenario) {
        Log.i("Cucumber", "Starting [${scenario.name}]")
    }

    @After
    fun after(scenario: Scenario) {
        Log.i("Cucumber", " Status [${scenario.status}] for scenario [${scenario.name}]")
    }
}

fun Scenario.isFeature(path: String): Boolean {
    return uri.toString().contains(path)
}

private const val TEST_SERVER_HOST = "apps-tests1.linphone.org"
private const val TEST_SERVER_IPv4 = "54.36.13.218"
private const val TEST_SERVER_IPv6 = "2001:41d0:203:4b57::c/64 "

/**
 * Make sure sip.linphone.org is resolved as the test server (apps-tests1.linphone.org),
 * so tests don't hit the production platform.
 */
fun setupTestDnsEntries() {
    val latch = CountDownLatch(1)
    coreContext.postOnCoreThread { core ->
        core.addDnsAEntry("apps-tests1.linphone.org", TEST_SERVER_IPv4, 0)
        core.addDnsAEntry("sip.linphone.org", TEST_SERVER_IPv4, 0)
        core.addDnsAEntry("lime.linphone.org", TEST_SERVER_IPv4, 0)
        core.addDnsAEntry("subscribe.linphone.org", TEST_SERVER_IPv4, 0)
        core.addDnsAaaaEntry("apps-tests1.linphone.org", TEST_SERVER_IPv6, 0)
        core.addDnsAaaaEntry("sip.linphone.org", TEST_SERVER_IPv6, 0)
        core.addDnsAaaaEntry("lime.linphone.org", TEST_SERVER_IPv6, 0)
        core.addDnsAaaaEntry("subscribe.linphone.org", TEST_SERVER_IPv6, 0)
        core.addDnsSrvEntry("sip", "udp", "sip.linphone.org", TEST_SERVER_HOST, 5060, 0, 0, 0)
        core.addDnsSrvEntry("sip", "tcp", "sip.linphone.org", TEST_SERVER_HOST, 5060, 0, 0, 0)
        core.addDnsSrvEntry("sip", "tls", "sip.linphone.org", TEST_SERVER_HOST, 5061, 0, 0, 0)
        latch.countDown()
    }
    latch.await(10, TimeUnit.SECONDS)
}

/**
 * Remove the custom DNS entries added by [setupTestDnsEntries], to be called once the test has ended.
 */
fun clearTestDnsEntries() {
    val latch = CountDownLatch(1)
    coreContext.postOnCoreThread { core ->
        core.clearCustomDnsEntries()
        latch.countDown()
    }
    latch.await(10, TimeUnit.SECONDS)
}
