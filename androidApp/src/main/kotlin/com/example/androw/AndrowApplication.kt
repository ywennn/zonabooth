package com.example.androw

import android.app.Application
import com.example.androw.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application entry point.
 *
 * Besides initialising [AppContainer], this performs the session-recovery pass
 * required by SRS §10.3: any session left in an active state by a crash or
 * process death is flagged RECOVERY_REQUIRED so the operator can resume or
 * discard it. Recovery failures must never prevent app start, so the result is
 * deliberately not surfaced here.
 */
class AndrowApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
        appScope.launch {
            AppContainer.sessionManager.recoverUnfinished()
        }
    }
}
