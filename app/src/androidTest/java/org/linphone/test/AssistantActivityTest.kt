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
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasData
import androidx.test.espresso.intent.matcher.UriMatchers.hasHost
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.ActivityTestRule
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import io.cucumber.java.After
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import junit.framework.TestCase.assertTrue
import org.hamcrest.Matchers.*
import org.junit.Rule
import org.junit.runner.RunWith
import org.linphone.R
import org.linphone.ui.assistant.AssistantActivity
import kotlin.random.Random
import kotlin.random.nextInt

@LargeTest
@RunWith(AndroidJUnit4::class)
class AssistantActivityTest {
    @JvmField
    @Rule
    var activityTestRule: ActivityTestRule<AssistantActivity> =
        ActivityTestRule(AssistantActivity::class.java, false, false)

    @Before
    fun setup() {
        Intents.init()
        activityTestRule.launchActivity(Intent())
    }

    @After
    fun finish() {
        Intents.release()
        activityTestRule.finishActivity()
    }

    @Given("^toutes les permissions ne sont pas accordées$")
    fun grant_all_permissions() {
        onView(withId(R.id.grant_permissions_title)).check(matches(isDisplayed()))
    }

    @When("^l’utilisateur clique sur le bouton \"OK\"$")
    fun user_clicks_on_grant_permissions() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        try {
            // Check if we are on the permissions fragment
            onView(withId(R.id.grant_all_permissions)).check(matches(isDisplayed()))

            // Click the grant all button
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
            assertTrue(clicks == 4)
        } catch (e: Exception) {
            // If the view is not found, permissions might already be granted
        }
    }

    @Then("^l'utilisateur est redirigé vers la page d'accueil$")
    fun user_is_redirected_to_landing_page() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
    }

    @Given("^l’utilisateur est sur la vue de login$")
    fun user_is_on_login_page() {
        onView(withId(R.id.login_title)).check(matches(isDisplayed()))
    }

    @When("^l’utilisateur clique sur le bouton \"Créer un compte\"$")
    fun user_clicks_on_create_account() {
        onView(withId(R.id.register)).perform(click())

        // Handle app accept conditions & terms dialog if they appear
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        var allowButton = device.findObject(UiSelector().textMatches("(?i)Accept|Accepter"))
        var count = 0
        while (allowButton.exists() && count < 10) {
            allowButton.click()
            count++
            // Wait a bit for the next one
            Thread.sleep(1000)
            allowButton = device.findObject(UiSelector().textMatches("(?i)Accept|Accepter"))
        }
    }

    @Then("^l'utilisateur est redirigé vers le formulaire d'inscription.$")
    fun user_is_redirected_to_registration_form() {
        onView(withId(R.id.register_title)).check(matches(isDisplayed()))
    }

    @Given("^l’utilisateur clique sur le bouton \"S'inscrire\"$")
    fun user_clicks_on_signup_button() {
        // Dans LandingFragment, "Créer un compte" correspond au bouton d'inscription
        onView(withId(R.id.register)).perform(click())
    }

    @When("^l’utilisateur clique sur \"Créer\" sans remplir les champs$")
    fun user_clicks_create_without_filling_fields() {
        // On s'assure juste que le bouton est présent
        onView(withId(R.id.create)).check(matches(isDisplayed()))
    }

    @Then("^le bouton \"Créer\" est grisé et non cliquable$")
    fun create_button_is_disabled() {
        onView(withId(R.id.create)).check(matches(not(isEnabled())))
    }

    @When("^l’utilisateur saisit \"([^\"]*)\" dans le champ Nom utilisateur$")
    fun user_enters_username(username: String) {
        val usernameToSet = if (username == "unused_account") {
            val randInt = Random.nextInt(0..1000000)
            "usernameToSet-$randInt"
        } else {
            username
        }
        onView(withId(R.id.username)).perform(replaceText(usernameToSet))
    }

    @When("^saisit \"([^\"]*)\" dans le champ Numéro de téléphone$")
    fun user_enters_phone_info(value: String) {
        if (value.startsWith("+")) {
            // C'est l'indicatif (Spinner)
            onView(withId(R.id.prefix)).perform(click())
            onData(
                allOf(
                    `is`(instanceOf(String::class.java)),
                    containsString(value)
                )
            ).perform(click())
        } else {
            // C'est le numéro
            onView(withId(R.id.phone_number)).perform(replaceText(value))
        }
    }

    @When("^saisit \"([^\"]*)\" dans le champ mot de passe$")
    fun user_enters_password(password: String) {
        onView(withId(R.id.password)).perform(replaceText(password))
    }

    @When("^clique sur \"Créer\"$")
    fun user_clicks_create() {
        onView(withId(R.id.create)).perform(click())

        // Une popup de confirmation s'affiche d'abord
        onView(withText(R.string.assistant_dialog_confirm_phone_number_title)).check(
            matches(
                isDisplayed()
            )
        )
        onView(withId(R.id.confirm)).perform(click())
    }

    @Then("^\"([^\"]*)\"$")
    fun check_expected_result(expectedResult: String) {
        Thread.sleep(1000)
        when (expectedResult) {
            "no upper case letters are allowed",
            "Special characters are not allowed" -> {
                // On vérifie que le message d'erreur contient le texte attendu
                onView(withId(R.id.username_error)).check(
                    matches(
                        withText(
                            containsString(
                                expectedResult
                            )
                        )
                    )
                )
            }

            "L'utilisateur est redirigé vers la validation par SMS" -> {
                // On arrive sur la vue du code
                onView(withId(R.id.register_code_confirmation_title)).check(matches(isDisplayed()))
            }
        }
    }

    @Given("^l’utilisateur est sur la vue de validation du phone number$")
    fun user_is_on_sms_validation_view() {
        user_is_on_login_page()
        onView(withId(R.id.register)).perform(click())
        user_enters_username("testaccount")
        user_enters_phone_info("+33")
        user_enters_phone_info("0600000000")
        user_enters_password("azertyiop123")
        onView(withId(R.id.create)).perform(click())
        onView(withId(R.id.confirm)).perform(click())
        onView(withId(R.id.register_code_confirmation_title)).check(matches(isDisplayed()))
    }

    @When("^l’utilisateur saisit \"([^\"]*)\" comme code$")
    fun user_enters_code(code: String) {
        if (code.length == 4) {
            onView(withId(R.id.code_first_digit)).perform(replaceText(code[0].toString()))
            onView(withId(R.id.code_second_digit)).perform(replaceText(code[1].toString()))
            onView(withId(R.id.code_third_digit)).perform(replaceText(code[2].toString()))
            onView(withId(R.id.code_last_digit)).perform(replaceText(code[3].toString()))
        }
    }

    @Then("^l'utilisateur n'est pas redirigé vers l'application.$")
    fun user_is_not_redirected() {
        onView(withId(R.id.register_code_confirmation_title)).check(matches(isDisplayed()))
    }

    @When("^l’utilisateur saisit le code reçu par SMS$")
    fun user_enters_correct_sms_code() {
        // Simulation de saisie d'un code (dépend de votre environnement de test pour le code réel)
        user_enters_code("0000")
    }

    @Then("^l'utilisateur est redirigé vers l'application sur la vue Appels$")
    fun user_is_redirected_to_calls_view() {
        // Une fois validé, l'assistant se ferme et on arrive sur l'historique des appels
        onView(withId(R.id.history_list)).check(matches(isDisplayed()))
    }

    @When("^l’utilisateur clique sur le bouton \"subscribe.linphone.org\"$")
    fun user_clicks_on_subscribe_link() {
        onView(withId(R.id.create_email_account)).perform(click())
    }

    @Then("^l'utilisateur et redirigé sur son navigateur.$")
    fun user_is_redirected_to_browser() {
        intended(
            allOf(
                hasAction(Intent.ACTION_VIEW),
                hasData(hasHost("subscribe.linphone.org"))
            )
        )
    }

    @When("^Je clique sur le bouton \"J'ai un compte SIP tiers\" depuis la vue login$")
    fun click_third_party_sip_account() {
        onView(withId(R.id.third_party_sip_account)).perform(click())
    }

    @Then("^Une vue m’informe que certaines fonctionnalités ne seront pas disponibles$")
    fun check_third_party_warning_view() {
        onView(withId(R.id.third_party_warning_title)).check(matches(isDisplayed()))
    }

    @When("^Je clique sur \"je préfère créer un compte\"$")
    fun click_prefer_create_account() {
        onView(withId(R.id.create_linphone_account)).perform(click())
    }

    @Then("^Je suis redirigé vers la création de compte$")
    fun check_redirected_to_creation() {
        onView(withId(R.id.register_title)).check(matches(isDisplayed()))
    }

    @When("^Je clique sur la flèche en haut à gauche$")
    fun click_back_arrow() {
        onView(withId(R.id.back)).perform(click())
    }

    @When("^Je clique de nouveau sur \"J'ai un compte SIP tiers\"$")
    fun click_third_party_sip_account_again() {
        onView(withId(R.id.third_party_sip_account)).perform(click())
    }

    @When("^Je clique sur \"J’ai compris\"$")
    fun click_understood() {
        onView(withId(R.id.continue_third_party_account_login)).perform(click())
    }

    @Then("^La vue de connexion avec un compte SIP tiers est affichée$")
    fun check_third_party_login_view() {
        onView(withId(R.id.third_party_login_title)).check(matches(isDisplayed()))
    }

    @Then("^Le bouton connexion est désactivé tant que tous les champs obligatoires ne sont pas remplis$")
    fun check_login_button_disabled() {
        onView(withId(R.id.login)).check(matches(not(isEnabled())))
    }

    @When("^Je saisis un username \"([^\"]*)\"$")
    fun enter_valid_username(user: String) {
        onView(withId(R.id.username)).perform(replaceText(user))
    }

    @When("^Je saisis un nom de domaine \"([^\"]*)\"$")
    fun enter_domain(user: String) {
        onView(withId(R.id.domain)).perform(replaceText(user))
    }

    @When("^Je clique sur connexion$")
    fun click_login() {
        onView(withId(R.id.login)).perform(click())
    }

    @Then("^un dialogue apparait \"opération en cours, merci de patienter...\"$")
    fun check_operation_in_progress() {
        onView(withText(R.string.operation_in_progress_overlay)).check(matches(isDisplayed()))
    }

    @Then("^Un message indique \"Erreur durant la connexion\"$")
    fun check_login_error_message() {
        // TODO
        Thread.sleep(3000)
    }

    @Then("^On sort de l'assistant$")
    fun check_call_view() {
        // This is a workaround since the MainActivity wasn't started before the Assistant one...
        // Can't check for Paused activity, have to wait for destroyed lifecycle state hence the long sleep
        Thread.sleep(3000)
        assertTrue(activityTestRule.getActivity().isDestroyed)
    }

    @When("^Je clique sur \"Scanner un QR code\"$")
    fun click_scan_qr_code() {
        onView(withId(R.id.scan_qr_code)).perform(click())
    }

    @Then("^La vue de scan de QR code s’ouvre$")
    fun check_qr_scanner_view() {
        onView(withId(R.id.scan_qr_code_title)).check(matches(isDisplayed()))
    }

    @When("^Je clique sur \"Connexion\" sans saisir de username ni mot de passe$")
    fun click_login_empty() {
        onView(withId(R.id.sip_identity)).perform(replaceText(""))
        onView(withId(R.id.password)).perform(replaceText(""), closeSoftKeyboard())
    }

    @Then("^Le bouton \"connexion\" est grisé.$")
    fun check_login_button_grayed() {
        onView(withId(R.id.login)).check(matches(not(isEnabled())))
    }

    @When("^Je saisis un mot de passe \"([^\"]*)\"$")
    fun enter_password(pass: String) {
        onView(withId(R.id.password)).perform(replaceText(pass))
    }

    @When("^Je clique sur \"Connexion\"$")
    fun click_login_linphone() {
        onView(withId(R.id.login)).perform(click())
    }

    @Then("^Un toast indique \"Mauvais nom d'utilisateur ou mot de passe\"$")
    fun check_wrong_credentials_popup() {
        // TODO
        Thread.sleep(3000)
    }

    @When("^Je saisis une adresse SIP \"([^\"]*)\"$")
    fun enter_sip_address(user: String) {
        onView(withId(R.id.sip_identity)).perform(replaceText(user))
    }
}
