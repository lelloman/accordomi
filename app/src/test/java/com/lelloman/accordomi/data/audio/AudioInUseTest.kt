package com.lelloman.accordomi.data.audio

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AudioInUseTest {
    @Test
    fun inUseOnlyWhilePlaying() = runTest {
        val audio = AudioInUse {}
        val release = CompletableDeferred<Unit>()
        val playing = launch(UnconfinedTestDispatcher(testScheduler)) { audio.during { release.await() } }

        assertTrue(audio.isInUse)
        release.complete(Unit)
        playing.join()
        assertFalse(audio.isInUse)
    }

    @Test
    fun failedPlaybackIsNoLongerInUse() = runTest {
        val audio = AudioInUse {}

        runCatching { audio.during { error("Audio output failed") } }

        assertFalse(audio.isInUse)
    }

    @Test
    fun inUseWhileListeningUntilCancelled() = runTest {
        val audio = AudioInUse {}
        val listening = launch(UnconfinedTestDispatcher(testScheduler)) {
            audio.whileCollecting(flow<Int> { awaitCancellation() }).collect {}
        }

        assertTrue(audio.isInUse)
        listening.cancel()
        listening.join()
        assertFalse(audio.isInUse)
    }

    @Test
    fun reportsOnlyBecomingBusyAndIdle() = runTest {
        val reports = mutableListOf<Boolean>()
        val audio = AudioInUse { reports += it }
        val releaseTone = CompletableDeferred<Unit>()
        val tone = launch(UnconfinedTestDispatcher(testScheduler)) { audio.during { releaseTone.await() } }
        val listening = launch(UnconfinedTestDispatcher(testScheduler)) {
            audio.whileCollecting(flow<Int> { awaitCancellation() }).collect {}
        }

        releaseTone.complete(Unit)
        tone.join()
        assertEquals(listOf(true), reports)
        listening.cancel()
        listening.join()
        assertEquals(listOf(true, false), reports)
    }
}
