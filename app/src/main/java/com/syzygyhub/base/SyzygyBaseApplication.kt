package com.syzygyhub.base

import android.app.Application
import com.syzygy.services.crashreporting.CrashReporter
import com.syzygyhub.base.crash.installCrashHandler
import com.syzygyhub.base.di.AppModule
import com.syzygyhub.core.lifecycle.AppLifecycleTracker
import com.syzygyhub.core.lifecycle.android.bindToProcessLifecycle
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class SyzygyBaseApplication : Application() {
    lateinit var appModule: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
        // Installed before anything else starts, so that a failure during start-up is reported too.
        runBlocking { installCrashHandler(appModule.container.resolve(CrashReporter::class)) }
        MainScope().launch {
            appModule.start()
            appModule.container.resolve(AppLifecycleTracker::class).bindToProcessLifecycle()
        }
    }
}
