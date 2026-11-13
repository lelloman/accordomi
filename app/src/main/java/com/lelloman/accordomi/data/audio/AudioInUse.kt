package com.lelloman.accordomi.data.audio

import com.lelloman.accordomi.updates.BusyReport
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

/** Whether the microphone is listening or a reference tone is playing, so an update can wait. */
@Singleton
class AudioInUse @Inject constructor(private val busyReport: BusyReport) {
    private val lock = Any()
    @Volatile
    private var users = 0

    val isInUse: Boolean get() = users > 0

    suspend fun <T> during(block: suspend () -> T): T {
        acquire()
        try {
            return block()
        } finally {
            release()
        }
    }

    fun <T> whileCollecting(flow: Flow<T>): Flow<T> = flow
        .onStart { acquire() }
        .onCompletion { release() }

    // Reported under the lock, so busy and idle reach the report in the order they happened.
    private fun acquire() = synchronized(lock) {
        if (users++ == 0) busyReport.busyChanged(true)
    }

    private fun release() = synchronized(lock) {
        if (--users == 0) busyReport.busyChanged(false)
    }
}
