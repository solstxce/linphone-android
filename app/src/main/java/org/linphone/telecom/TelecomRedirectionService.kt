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
package org.linphone.telecom

import android.net.Uri
import android.os.Build
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import org.linphone.LinphoneApplication.Companion.coreContext
import org.linphone.core.tools.Log

@RequiresApi(Build.VERSION_CODES.Q)
class TelecomRedirectionService : CallRedirectionService() {
    companion object {
        private const val TAG = "[Telecom Redirection Service]"
    }

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean
    ) {
        Log.i("$TAG onPlaceCall called with URI [$handle]")

        if (handle.scheme != "tel") {
            placeCallUnmodified()
            return
        }

        val number = handle.toString().substring("tel:".length)
        Log.i("$TAG Extracted number [$number] from tel: URI")

        if (TelecomHelper.exists()) {
            val telecomHelper = TelecomHelper.get()
            val phoneAccount = telecomHelper.findExistingAccount(coreContext.context)
            val handle = phoneAccount?.accountHandle
            if (handle != null) {
                redirectCall(
                    "sip:sylvain@sip.linphone.org".toUri(),
                    handle,
                    allowInteractiveResponse
                )
            } else {
                placeCallUnmodified()
            }
        } else {
            placeCallUnmodified()
        }
    }
}
