/*
 * Copyright (c) 2010-2023 Belledonne Communications SARL.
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
package org.linphone.ui.assistant.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.linphone.LinphoneApplication
import org.linphone.core.CoreContext
import org.linphone.core.CorePreferences

class AccountLoginViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: AccountLoginViewModel
    private val coreContext: CoreContext = mockk(relaxed = true)
    private val corePreferences: CorePreferences = mockk(relaxed = true)

    @Before
    fun setUp() {
        mockkObject(LinphoneApplication.Companion)
        every { LinphoneApplication.coreContext } returns coreContext
        every { LinphoneApplication.corePreferences } returns corePreferences

        // Mock postOnCoreThread to execute the lambda immediately
        every { coreContext.postOnCoreThread(any()) } answers {
            val lambda = invocation.args[0] as (org.linphone.core.Core) -> Unit
            lambda(mockk(relaxed = true))
        }

        viewModel = AccountLoginViewModel()
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun testLoginButtonEnabledOnlyWhenBothFieldsAreFilled() {
        // MediatorLiveData needs an observer to be active and trigger its logic
        viewModel.loginEnabled.observeForever { }

        // Initial state: both empty
        viewModel.sipIdentity.value = ""
        viewModel.password.value = ""
        assertEquals("Login button should be disabled when both fields are empty", false, viewModel.loginEnabled.value)

        // Only username filled
        viewModel.sipIdentity.value = "testuser"
        viewModel.password.value = ""
        assertEquals("Login button should be disabled when password is empty", false, viewModel.loginEnabled.value)

        // Only password filled
        viewModel.sipIdentity.value = ""
        viewModel.password.value = "testpassword"
        assertEquals("Login button should be disabled when username is empty", false, viewModel.loginEnabled.value)

        // Both filled
        viewModel.sipIdentity.value = "testuser"
        viewModel.password.value = "testpassword"
        assertEquals("Login button should be enabled when both fields are filled", true, viewModel.loginEnabled.value)

        // Username with only spaces
        viewModel.sipIdentity.value = "   "
        viewModel.password.value = "testpassword"
        assertEquals("Login button should be disabled when username is only whitespace", false, viewModel.loginEnabled.value)
    }
}
