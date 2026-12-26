package com.syzygyhub.base

import android.app.Application
import com.syzygy.services.crashreporting.CrashReporter
import com.syzygyhub.base.crash.installCrashHandler
import com.syzygyhub.base.di.AppModule
import com.syzygyhub.core.lifecycle.AppLifecycleTracker
import com.syzygyhub.core.lifecycle.android.bindToProcessLifecycle
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class SyzygyBaseApplication : Application() {
    lateinit var appModule: AppModule
        private set

    override fun onCreate() {
        super.onCreate()
        appModule = AppModule(this)
        MainScope().launch {
            installCrashHandler(appModule.container.resolve(CrashReporter::class))
            appModule.start()
            appModule.container.resolve(AppLifecycleTracker::class).bindToProcessLifecycle()
        }
    }
}
