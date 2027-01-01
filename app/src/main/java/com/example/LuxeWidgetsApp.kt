package com.example

import android.app.Application
import com.example.widget.WidgetScheduler

class LuxeWidgetsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WidgetScheduler.ensureScheduled(this)
    }
}
