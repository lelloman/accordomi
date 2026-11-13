package com.lelloman.accordomi.updates

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** The regular APK has no shell to tell: LelloStore asks [UpdateConsentReceiver] instead. */
@Module
@InstallIn(SingletonComponent::class)
object BusyReportModule {
    @Provides
    fun busyReport(): BusyReport = BusyReport {}
}
