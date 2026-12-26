package com.syzygyhub.base.crash

import com.syzygy.services.crashreporting.CrashReporter

/**
 * The default crash reporter does nothing. Replace it in `AppModule` with an implementation
 * of [CrashReporter] that forwards to your crash-reporting backend.
 */
class NoOpCrashReporter : CrashReporter {
    override fun recordError(
        error: Throwable,
        metadata: Map<String, String>,
    ) = Unit

    override fun reportCrash(
        message: String,
        metadata: Map<String, String>,
    ) = Unit

    override fun setUserContext(
        userId: String,
        email: String?,
    ) = Unit

    override fun setCustomKey(
        key: String,
        value: String,
    ) = Unit

    override fun leaveBreadcrumb(
        message: String,
        metadata: Map<String, String>?,
    ) = Unit

    override fun clearBreadcrumbs() = Unit
}

/**
 * Reports uncaught exceptions to [reporter], then hands them to the previous handler.
 * Only the exception type and stack trace location are passed on, never its message.
 */
fun installCrashHandler(reporter: CrashReporter) {
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
        runCatching {
            reporter.reportCrash(
                error.javaClass.name,
                mapOf("location" to error.stackTrace.firstOrNull().toString()),
            )
        }
        previous?.uncaughtException(thread, error)
    }
}
