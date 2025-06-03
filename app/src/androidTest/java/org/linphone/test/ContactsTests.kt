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
import org.hamcrest.Matchers.`is`
import org.junit.Rule
import org.linphone.R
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
        } catch (e: Exception) {
            // Might already be on contacts list
        }
        onView(withId(R.id.title)).check(matches(withText(R.string.bottom_navigation_contacts_label)))

        // Make sure "All contacts" is selected
        onView(withId(R.id.extra_action)).perform(click())
        onView(withId(R.id.no_filter)).perform(click())
    }

    private fun navigateToNewContact() {
        navigateToContactsList()
        onView(withId(R.id.new_contact)).perform(click())
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_new_title)))
    }

    private fun navigateToEditContact(contactName: String) {
        navigateToContactsList()
        onView(withText(contactName)).perform(click())
        onView(withId(R.id.edit)).perform(click())
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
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
    }

    private fun saveContact() {
        onView(withId(R.id.save)).perform(click())
    }

    private fun checkThatContactExists(contactName: String) {
        try {
            // Go back
            onView(withId(R.id.back)).perform(click())
        } catch (e: Exception) {}
        navigateToContactsList()

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.contact_name),
                withText(contactName)
            )
        ).check(matches(isDisplayed())).perform(click())

        // Contact details view is displayed with expected contact name
        onView(
            allOf(
                withId(R.id.name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))

        // Go back
        onView(withId(R.id.back)).perform(click())
    }

    private fun checkThatContactExistsWithSipAddress(contactName: String, sipAddress: String) {
        try {
            // Go back
            onView(withId(R.id.back)).perform(click())
        } catch (e: Exception) {}
        navigateToContactsList()

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.contact_name),
                withText(contactName)
            )
        ).check(matches(isDisplayed())).perform(click())

        // Contact details view is displayed with expected contact name
        onView(
            allOf(
                withId(R.id.name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))

        // Make sure SIP address exists in phone numbers & SIP adresses list
        onView(withId(R.id.numbers_and_addresses)).perform(scrollTo())
        onView(
            allOf(
                withId(R.id.number_or_address),
                withText(sipAddress)
            )
        ).check(matches(isDisplayed()))

        // Go back
        onView(withId(R.id.back)).perform(click())
    }

    private fun checkThatContactExistsWithoutSipAddress(contactName: String, sipAddress: String) {
        try {
            // Go back
            onView(withId(R.id.back)).perform(click())
        } catch (e: Exception) {}
        navigateToContactsList()

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.contact_name),
                withText(contactName)
            )
        ).check(matches(isDisplayed())).perform(click())

        // Contact details view is displayed with expected contact name
        onView(
            allOf(
                withId(R.id.name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))

        // Make sure SIP address exists in phone numbers & SIP adresses list
        onView(withId(R.id.numbers_and_addresses)).perform(scrollTo())
        onView(
            allOf(
                withId(R.id.number_or_address),
                withText(sipAddress)
            )
        ).check(doesNotExist())

        // Go back
        onView(withId(R.id.back)).perform(click())
    }

    private fun checkThatContactExistsWithoutPhoneNumber(contactName: String, phoneNumber: String) {
        try {
            // Go back
            onView(withId(R.id.back)).perform(click())
        } catch (e: Exception) {}
        navigateToContactsList()

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.contact_name),
                withText(contactName)
            )
        ).check(matches(isDisplayed())).perform(click())

        // Contact details view is displayed with expected contact name
        onView(
            allOf(
                withId(R.id.name),
                withText(contactName)
            )
        ).check(matches(isDisplayed()))

        // Make sure SIP address exists in phone numbers & SIP adresses list
        onView(withId(R.id.numbers_and_addresses)).perform(scrollTo())
        onView(
            allOf(
                withId(R.id.number_or_address),
                withText(phoneNumber)
            )
        ).check(doesNotExist())

        // Go back
        onView(withId(R.id.back)).perform(click())
    }

    private fun navigateToCallsHistoryList() {
        try {
            onView(withId(R.id.bottom_nav_bar)).check(matches(isDisplayed()))
            onView(withId(R.id.calls)).perform(click())
        } catch (e: Exception) {
            // Might already be on contacts list
        }
        onView(withId(R.id.title)).check(matches(withText(R.string.bottom_navigation_calls_label)))
    }

    private fun makeACallToSipAddressWithDisplayName(sipAddress: String, displayName: String) {
        navigateToCallsHistoryList()
        onView(withId(R.id.new_call)).perform(click())
        onView(withId(R.id.title)).check(matches(withText(R.string.call_action_start_new_call)))
        onView(withId(R.id.search_bar)).perform(typeText("\"${displayName}\" $sipAddress"))
        Thread.sleep(1000)
        onView(
            allOf(
                withId(R.id.address_picker_suggestion_value),
                withText(sipAddress)
            )
        ).check(matches(isDisplayed())).perform(click())
        Thread.sleep(1000)
        onView(withId(R.id.hang_up)).perform(click())
        Thread.sleep(1000)
        onView(withId(R.id.title)).check(matches(withText(R.string.bottom_navigation_calls_label)))
    }

    private fun checkThatCallLogExistsWithSipAddressAndDisplayName(sipAddress: String, displayName: String) {
        try {
            // Go back
            onView(withId(R.id.back)).perform(click())
        } catch (e: Exception) {}
        navigateToCallsHistoryList()

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.call_log_display_name),
                withText(displayName)
            )
        ).check(matches(isDisplayed())).perform(click())

        // Contact details view is displayed with expected sip address & display name
        onView(
            allOf(
                withId(R.id.call_details_display_name),
                withText(displayName)
            )
        ).check(matches(isDisplayed()))

        onView(
            allOf(
                withId(R.id.call_details_sip_address),
                withText(sipAddress)
            )
        ).check(matches(isDisplayed()))

        // Go back
        onView(withId(R.id.back)).perform(click())
    }

    private fun addContactFromCallLog(sipAddress: String, displayName: String) {
        try {
            // Go back
            onView(withId(R.id.back)).perform(click())
        } catch (e: Exception) {}
        navigateToCallsHistoryList()

        // Check that contact exists in list
        onView(
            allOf(
                withId(R.id.call_log_display_name),
                withText(displayName)
            )
        ).check(matches(isDisplayed())).perform(click())

        // Contact details view is displayed with expected sip address & display name
        onView(
            allOf(
                withId(R.id.call_details_display_name),
                withText(displayName)
            )
        ).check(matches(isDisplayed()))

        onView(
            allOf(
                withId(R.id.call_details_sip_address),
                withText(sipAddress)
            )
        ).check(matches(isDisplayed()))

        // Add sip address to a new contact
        onView(withId(R.id.call_details_menu)).perform(click())
        onView(withId(R.id.add_to_contact)).perform(click())

        // Make sure fields are pre-filled correctly
        onView(withId(R.id.sip_addresses)).perform(scrollTo())
        onView(
            allOf(
                withId(R.id.sip_address_field),
                withText(sipAddress)
            )
        )

        saveContact()
    }

    // ========== Given steps ==========

    @Given("the address book contains a contact {string} with the SIP address {string}")
    fun addressBookContainsContactWithSipAddress(contactName: String, sipAddress: String) {
        checkThatContactExistsWithSipAddress(contactName, sipAddress)
    }

    @Given("the user is editing the contact {string}")
    fun userIsEditingContact(contactName: String) {
        navigateToEditContact(contactName)
    }

    @Given("the user is creating a new contact")
    fun userIsCreatingNewContact() {
        navigateToNewContact()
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
        when (origin) {
            "one-to-one conversation" -> {
                // TODO FIXME
            }
            "group conversation" -> {
                // TODO FIXME
            }
            "mention in a message" -> {
                // TODO FIXME
            }
            else -> {}
        }
    }

    @Given("the user has an entry in the call history from {string} at {string}")
    fun userHasCallHistoryEntryFromDisplayNameAtAddress(displayName: String, sipAddress: String) {
        navigateToCallsHistoryList()
        makeACallToSipAddressWithDisplayName(sipAddress, displayName)
        checkThatCallLogExistsWithSipAddressAndDisplayName(sipAddress, displayName)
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
    }

    @When("the user confirms")
    fun userConfirms() {
        onView(withText(R.string.dialog_continue)).perform(click())
    }

    @When("the user declines")
    fun userDeclines() {
        onView(withText(R.string.dialog_cancel)).perform(click())
    }

    @When("the user leaves the edition without making any change")
    fun userLeavesEditionWithoutChanges() {
        onView(withId(R.id.back)).perform(click())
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
        addSipAddress(sipAddress)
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

        @When("the user chooses to add address {string} to their contacts with name {string} through {string}")
        fun userChoosesToAddAddressToContacts(sipAddress: String, contactName: String, origin: String) {
            // TODO FIXME
        }

        @When("the user chooses to add address {string} to their contacts with name {string} from the call history")
        fun userChoosesToAddAddressToContactsFromTheCallHistory(sipAddress: String, contactName: String) {
            addContactFromCallLog(sipAddress, contactName)
        }

        // ========== Then steps ==========

        @Then("the contact {string} is part of the user address book")
        fun contactIsPartOfAddressBook(contactName: String) {
            checkThatContactExists(contactName)
        }

        @Then("the contact {string} is no longer part of the user address book")
        fun contactIsNoLongerPartOfAddressBook(contactName: String) {
        navigateToContactsList()
        onView(withText(contactName)).check(doesNotExist())
    }

    @Then("the contact {string} is reachable at {string}")
    fun contactIsReachableAt(contactName: String, sipAddress: String) {
        checkThatContactExistsWithSipAddress(contactName, sipAddress)
    }

    @Then("the contact {string} is not reachable at {string}")
    fun contactIsNotReachableAt(contactName: String, sipAddress: String) {
        checkThatContactExistsWithoutSipAddress(contactName, sipAddress)
    }

    @Then("the user is informed that the contact needs a name")
    fun userIsInformedContactNeedsName() {
        onView(withText(R.string.contact_editor_mandatory_field_not_filled_toast)).check(matches(isDisplayed()))
    }

    @Then("the contact {string} is unchanged")
    fun contactIsUnchanged(contactName: String) {
        // 0952636505 isn't present in contact phone numbers
        checkThatContactExistsWithoutPhoneNumber(contactName, "0952636505")
    }

    @Then("the user is asked to confirm that the changes will be lost")
    fun userIsAskedToConfirmChangesWillBeLost() {
        onView(withText(R.string.contact_editor_dialog_abort_confirmation_message)).check(matches(isDisplayed()))
    }

    @Then("the user is back to editing the contact")
    fun userIsBackToEditingContact() {
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
    }

    @Then("the pending changes are still there")
    fun pendingChangesAreStillThere() {
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_edit_title)))
        // Check that 0952636505 is still filled in phone number field
        onView(withId(R.id.phone_numbers)).perform(scrollTo())
        onView(
            allOf(
                withId(R.id.phone_number_field),
                withText("0952636505")
            )
        ).check(matches(isDisplayed()))
    }

    @Then("the user is not asked to confirm")
    fun userIsNotAskedToConfirm() {
        onView(withText(R.string.contact_editor_dialog_abort_confirmation_message)).check(doesNotExist())
    }

    @Then("the contact is not created")
    fun contactIsNotCreated() {
        // We haven't left the contact creation window
        onView(withId(R.id.contact_editor_title)).check(matches(withText(R.string.contact_new_title)))
    }

    @Then("the user is informed that the address is invalid")
    fun userIsInformedAddressIsInvalid() {
        onView(withText(R.string.assistant_login_cant_parse_address_toast)).check(matches(isDisplayed()))
    }
}
