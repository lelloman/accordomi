package com.lelloman.accordomi.data.audio

import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

/** Whether the microphone is listening or a reference tone is playing, so an update can wait. */
@Singleton
class AudioInUse @Inject constructor() {
    private val users = AtomicInteger()

    val isInUse: Boolean get() = users.get() > 0

    suspend fun <T> during(block: suspend () -> T): T {
        users.incrementAndGet()
        try {
            return block()
        } finally {
            users.decrementAndGet()
        }
    }

    fun <T> whileCollecting(flow: Flow<T>): Flow<T> = flow
        .onStart { users.incrementAndGet() }
        .onCompletion { users.decrementAndGet() }
}
