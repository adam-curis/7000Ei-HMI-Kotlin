package com.curissystem.curishmi

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import io.sentry.android.core.SentryAndroid

@HiltAndroidApp
class CurisHMIApp : Application() {

    override fun onCreate() {
        super.onCreate()
        SentryAndroid.init(this) { options ->
            options.dsn = "https://9aef9b8a026814d33eda99458db27825@o4504996797480960.ingest.us.sentry.io/4509588973420544"
            options.isDebug = BuildConfig.DEBUG
            options.tracesSampleRate = 0.1
            options.isAutoSessionTrackingEnabled = true
        }
    }
}
