package com.lelloman.accordomi.updates

/**
 * Told each time the app becomes busy (listening or playing a tone) or idle again, so an update
 * that would restart the app can wait. Each flavor binds its own: see `BusyReportModule`.
 */
fun interface BusyReport {
    fun busyChanged(busy: Boolean)
}
