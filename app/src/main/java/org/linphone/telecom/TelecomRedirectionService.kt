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

import android.content.Context
import android.net.Uri
import android.os.Build
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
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

        val telecomManager: TelecomManager = coreContext.context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        val phoneAccountHandleList: List<PhoneAccountHandle> = telecomManager.selfManagedPhoneAccounts
        var found = false
        for (phoneAccountHandle in phoneAccountHandleList) {
            val phoneAccount: PhoneAccount =
                telecomManager.getPhoneAccount(phoneAccountHandle)
            Log.i("$TAG handle [$phoneAccountHandle] componentName = ${phoneAccountHandle.componentName}")
            if (phoneAccountHandle.componentName.packageName == coreContext.context.packageName) {
                Log.i("$TAG PLACING CALL!")
                redirectCall("sip:sylvain@sip.linphone.org".toUri(), phoneAccountHandle, allowInteractiveResponse)
                found = true
            }
        }
        if (!found) {
            Log.i("$TAG No matching phone account handle found :'(")
            placeCallUnmodified()
        }
    }
}
