package com.syzygyhub.base

import com.syzygy.services.crashreporting.CrashReporter
import com.syzygy.services.testing.ConsoleCrashReporter
import com.syzygyhub.base.crash.installCrashHandler
import org.junit.Assert.assertEquals
import org.junit.Test

class CrashReportingTest {
    @Test
    fun `an uncaught exception reaches the crash reporter and then the previous handler`() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        val handled = mutableListOf<Throwable>()
        val reported = mutableListOf<String>()
        val reporter =
            object : CrashReporter by ConsoleCrashReporter() {
                override fun reportCrash(
                    message: String,
                    metadata: Map<String, String>,
                ) {
                    reported.add(message)
                }
            }
        try {
            Thread.setDefaultUncaughtExceptionHandler { _, error -> handled.add(error) }
            installCrashHandler(reporter)

            val thread = Thread { error("boom") }
            thread.start()
            thread.join()

            assertEquals(listOf("java.lang.IllegalStateException"), reported)
            assertEquals(listOf("boom"), handled.map { it.message })
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original)
        }
    }
}
