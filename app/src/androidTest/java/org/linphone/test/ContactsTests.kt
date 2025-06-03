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
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.espresso.matcher.ViewMatchers.withTagValue
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.ActivityTestRule
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.CoreMatchers.containsString
import org.hamcrest.Matchers.`is`
import org.junit.Rule
import org.linphone.R
import org.linphone.core.tools.Log
import org.linphone.ui.main.MainActivity

@LargeTest
class ContactsTests {
    @JvmField
    @Rule
    var activityTestRule: ActivityTestRule<MainActivity> =
        ActivityTestRule(MainActivity::class.java, false, false)

    @JvmField
    @Rule
    var grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.READ_CONTACTS
    )

    @Before
    fun setup() {
        Intents.init()
        activityTestRule.launchActivity(Intent())

        // Make sure welcome page is dismissed if any
        try {
            onView(withId(R.id.title_first_line)).check(matches(isDisplayed()))
            onView(withId(R.id.skip)).perform(click())
            onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
        } catch (e: Exception) {
            // If the view is not found, welcome page might already been skipped
        }

        // Make sure permissions are granted
        try {
            val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
            onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
            onView(withId(R.id.grant_all_permissions)).check(matches(isDisplayed()))
            onView(withId(R.id.grant_all_permissions)).perform(click())

            // Handle system permission dialogs if they appear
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

        // Make sure at least an account is connected
        try {
            onView(withId(R.id.login_title)).check(matches(isDisplayed()))
            val username = "dummy_account"
            onView(withId(R.id.sip_identity)).perform(replaceText(username))
            val password = "3V3ee@dummy!"
            onView(withId(R.id.password)).perform(replaceText(password))
            onView(withId(R.id.login)).perform(click())

            onView(withId(R.id.history_list)).check(matches(isDisplayed()))

            navigateToContactsList()
        } catch (e: Exception) {
            // If the view is not found, an account might already be configured
        }
    }

    @After
    fun finish() {
        Intents.release()
        activityTestRule.finishActivity()
    }

    // ========== Utility functions ==========

    private fun navigateToContactsList() {
        try {
            onView(withId(R.id.bottom_nav_bar)).check(matches(isDisplayed()))
            onView(withId(R.id.contacts)).perform(click())
            Thread.sleep(1000)
        } catch (e: Exception) {
            // Might already be on contacts list
        }
        onView(withId(R.id.title)).check(matches(withText(R.string.bottom_navigation_contacts_label)))
    }

    private fun navigateToNewContact() {
        navigateToContactsList()
        onView(withId(R.id.new_contact)).perform(click())
        Thread.sleep(1000)
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_new_title)))
    }

    private fun navigateToEditContact(contactName: String) {
        navigateToContactsList()
        try {
            onView(withText(contactName)).perform(click())
            Thread.sleep(500)
            onView(withId(R.id.edit)).perform(click())
            Thread.sleep(1000)
            onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
        } catch (e: Exception) {
            Log.e("ContactsTests", "Failed to navigate to edit contact: $e")
        }
    }

    private fun fillContactName(name: String, isEdit: Boolean = false, checkTitle: Boolean = true) {
        if (checkTitle) {
            if (isEdit) {
                onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
            } else {
                onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_new_title)))
            }
        }

        val parts = name.split(" ")
        onView(withId(R.id.first_name)).perform(scrollTo(), replaceText(parts[0]))
        if (parts.size > 1) {
            onView(withId(R.id.last_name)).perform(scrollTo(), replaceText(parts.drop(1).joinToString(" ")))
        } else {
            onView(withId(R.id.last_name)).perform(scrollTo(), replaceText(""))
        }
    }

    private fun clearAllNamingFields() {
        onView(withId(R.id.first_name)).perform(scrollTo(), replaceText(""))
        onView(withId(R.id.last_name)).perform(scrollTo(), replaceText(""))
        try {
            onView(withId(R.id.company)).perform(scrollTo(), replaceText(""))
        } catch (e: Exception) {
            // Company field might not be visible
        }
    }

    private fun addSipAddress(sipAddress: String) {
        onView(withId(R.id.sip_addresses)).perform(scrollTo())
        
        // Find the field and enter text
        onView(
            allOf(
                withId(R.id.sip_address_field),
                withText("")
            )
        ).perform(typeText(sipAddress), closeSoftKeyboard())

        Thread.sleep(500)
    }

    private fun removeSipAddress(sipAddress: String) {
        onView(withId(R.id.sip_addresses)).perform(scrollTo())
        
        // Find and click the remove button for this SIP address
        onView(
            allOf(
                withId(R.id.sip_address_field),
                withText(sipAddress)
            )
        ).perform(scrollTo())
        
        onView(
            allOf(
                withId(R.id.remove_sip_address),
                withTagValue(`is`(sipAddress))
            )
        ).perform(click())

        Thread.sleep(500)
    }

    private fun saveContact() {
        onView(withId(R.id.save)).perform(click())
    }

    // ========== Given steps ==========

    @Given("the address book contains a contact {string} with the SIP address {string}")
    fun addressBookContainsContactWithSipAddress(contactName: String, sipAddress: String) {
        // TODO FIXME
    }

    @Given("the user is editing the contact {string}")
    fun userIsEditingContact(contactName: String) {
        navigateToEditContact(contactName)
    }

    @Given("the user is creating a new contact")
    fun userIsCreatingNewContact() {
        navigateToNewContact()
    }

    @Given("the contact {string} has SIP address {string}")
    fun contactHasSipAddress(contactName: String, sipAddress: String) {
        // TODO FIXME
    }

    @Given("the contact has unsaved changes")
    fun contactHasUnsavedChanges() {
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
        onView(withId(R.id.phone_numbers)).perform(scrollTo())
        onView(
            allOf(
                withId(R.id.phone_number_field),
                withText("")
            )
        ).perform(typeText("0952636505"), closeSoftKeyboard())
    }

    @Given("the user has been in touch with {string} through a {string}")
    fun userHasBeenInTouchWithAddressThroughOrigin(address: String, origin: String) {
        // TODO FIXME
    }

    @Given("the user has an entry in the call history from {string} at {string}")
    fun userHasCallHistoryEntryFromDisplayNameAtAddress(displayName: String, address: String) {
        // TODO FIXME
    }

    // ========== When steps ==========

    @When("the user renames the contact to {string}")
    fun userRenamesContactTo(newName: String) {
        fillContactName(newName, isEdit = true)
    }

    @When("the user adds the SIP address {string} to the contact")
    fun userAddsSipAddressToContact(sipAddress: String) {
        addSipAddress(sipAddress)
    }

    @When("the user removes the SIP address {string} from the contact")
    fun userRemovesSipAddressFromContact(sipAddress: String) {
        removeSipAddress(sipAddress)
    }

    @When("the user saves the contact")
    fun userSavesContact() {
        saveContact()
    }

    @When("the user clears the first name, the last name and the organisation")
    fun userClearsAllNamingInformation() {
        clearAllNamingFields()
    }

    @When("the user tries to leave the edition")
    fun userTriesToLeaveEdition() {
        onView(withId(R.id.back)).perform(click())
        Thread.sleep(500)
    }

    @When("the user confirms")
    fun userConfirms() {
        onView(withText(R.string.dialog_continue)).perform(click())
        Thread.sleep(500)
    }

    @When("the user declines")
    fun userDeclines() {
        onView(withText(R.string.dialog_cancel)).perform(click())
        Thread.sleep(500)
    }

    @When("the user leaves the edition without making any change")
    fun userLeavesEditionWithoutChanges() {
        onView(withId(R.id.back)).perform(click())
        Thread.sleep(500)
    }

    @When("the user sets the contact name to {string}")
    fun userSetsContactNameTo(name: String) {
        fillContactName(name, isEdit = false)
    }

    @When("the user saves the contact without any naming information")
    fun userSavesContactWithoutNamingInformation() {
        clearAllNamingFields()
        saveContact()
    }

    @When("the user saves the contact without any SIP address or phone number")
    fun userSavesContactWithoutSipAddressOrPhoneNumber() {
        saveContact()
    }

    @When("the user adds the invalid SIP address {string} to the contact")
    fun userAddsInvalidSipAddressToContact(sipAddress: String) {
        fillContactName("John Doe", checkTitle = false)
        addSipAddress(sipAddress)
        Thread.sleep(500)
        saveContact()
    }

    @When("the user sets only the {string} to {string}")
    fun userSetsOnlyFieldToValue(field: String, value: String) {
        when (field.lowercase()) {
            "first name" -> onView(withId(R.id.first_name)).perform(scrollTo(), replaceText(value))
            "last name" -> onView(withId(R.id.last_name)).perform(scrollTo(), replaceText(value))
            "organisation" -> onView(withId(R.id.company)).perform(scrollTo(), replaceText(value))
        }
    }

    @When("the user chooses to add address {string} to their contacts with name {string}")
    fun userChoosesToAddAddressToContacts(sipAddress: String, name: String) {
        navigateToNewContact()
        // TODO FIXME
    }

    // ========== Then steps ==========

    @Then("the contact {string} is part of the user address book")
    fun contactIsPartOfAddressBook(contactName: String) {
        // Contact details view is displayed with expected contact name
        onView(
            allOf(
                withId(R.id.name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))

        // Go back
        onView(withId(R.id.back)).perform(click())

        // Make sure "All contacts" is selected
        onView(withId(R.id.extra_action)).perform(click())
        onView(withId(R.id.no_filter)).perform(click())

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.contact_name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))
    }

    @Then("the contact {string} is no longer part of the user address book")
    fun contactIsNoLongerPartOfAddressBook(contactName: String) {
        navigateToContactsList()
        onView(withText(contactName)).check(doesNotExist())
    }

    @Then("the contact {string} is reachable at {string}")
    fun contactIsReachableAt(contactName: String, sipAddress: String) {
        // TODO FIXME
    }

    @Then("the contact {string} is not reachable at {string}")
    fun contactIsNotReachableAt(contactName: String, sipAddress: String) {
        // TODO FIXME
    }

    @Then("the user is informed that the contact needs a name")
    fun userIsInformedContactNeedsName() {
        try {
            onView(withText(R.string.contact_editor_mandatory_field_not_filled_toast)).check(matches(isDisplayed()))
        } catch (e: Exception) {
            // Toast might have disappeared, check for the text in the view hierarchy
            onView(withText(containsString("Please fill"))).check(matches(isDisplayed()))
        }
    }

    @Then("the contact {string} is unchanged")
    fun contactIsUnchanged(contactName: String) {
        // TODO FIXME
    }

    @Then("the user is asked to confirm that the changes will be lost")
    fun userIsAskedToConfirmChangesWillBeLost() {
        try {
            onView(withText(R.string.contact_editor_dialog_abort_confirmation_message)).check(matches(isDisplayed()))
        } catch (e: Exception) {
            // Try with the title
            onView(withText(R.string.contact_editor_dialog_abort_confirmation_title)).check(matches(isDisplayed()))
        }
    }

    @Then("the user is back to editing the contact")
    fun userIsBackToEditingContact() {
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
    }

    @Then("the pending changes are still there")
    fun pendingChangesAreStillThere() {
        // TODO FIXME
    }

    @Then("the user is not asked to confirm")
    fun userIsNotAskedToConfirm() {
        onView(withText(R.string.contact_editor_dialog_abort_confirmation_message)).check(doesNotExist())
    }

    @Then("the contact is not created")
    fun contactIsNotCreated() {
        // TODO FIXME
    }

    @Then("the contact being created has the SIP address {string} and contact name {string}")
    fun contactBeingCreatedHasSipAddress(sipAddress: String, contactName: String) {
        // TODO FIXME
    }

    @Then("the contact {string} is still part of the user address book")
    fun contactIsStillPartOfAddressBook(contactName: String) {
        navigateToContactsList()
        onView(
            allOf(
                withId(R.id.contact_name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))
    }

    @Then("the user is informed that the address is invalid")
    fun userIsInformedAddressIsInvalid() {
        onView(withText(R.string.assistant_login_cant_parse_address_toast)).check(matches(isDisplayed()))
    }
}
