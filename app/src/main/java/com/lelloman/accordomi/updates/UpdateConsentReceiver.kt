package com.lelloman.accordomi.updates

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lelloman.accordomi.data.audio.AudioInUse
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * LelloStore asks before an automatic update, which would cut off someone tuning or listening
 * to a reference tone. It keeps asking until this stops answering busy, and gives up after a
 * day. See lellostore's docs/APP_UPDATE_CONSENT.md.
 */
@AndroidEntryPoint
class UpdateConsentReceiver : BroadcastReceiver() {
    @Inject
    lateinit var audio: AudioInUse

    override fun onReceive(context: Context, intent: Intent) {
        if (audio.isInUse) resultCode = RESULT_BUSY
    }

    private companion object {
        const val RESULT_BUSY = 1
    }
}
