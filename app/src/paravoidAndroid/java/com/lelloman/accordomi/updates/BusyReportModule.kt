package com.lelloman.accordomi.updates

import com.lelloman.paravoidandroid.runtime.ParavoidUpdates
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Tells the Paravoid shell, which holds automatic restarts and restart prompts while the app is
 * busy and forwards the state to the stores in `busyReportStores`, so LelloStore holds shell
 * installs too. Audio only runs in the main app process, where the shell expects the report.
 */
@Module
@InstallIn(SingletonComponent::class)
object BusyReportModule {
    @Provides
    fun busyReport(): BusyReport = BusyReport { busy -> ParavoidUpdates.get().setBusy(busy) }
}
