package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import com.example.R
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetProviderRobolectricTest {

    @Test
    fun batteryProviderUpdateDoesNotThrow() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        BatteryWidgetProvider().onUpdate(context, AppWidgetManager.getInstance(context), intArrayOf(1))
        val views = RemoteViews(context.packageName, R.layout.widget_battery)
        assertNotNull(views)
    }

    @Test
    fun allProvidersUpdateWithoutThrowing() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = AppWidgetManager.getInstance(context)
        val ids = intArrayOf(11)
        BatteryWidgetProvider().onUpdate(context, manager, ids)
        MoonWidgetProvider().onUpdate(context, manager, ids)
        MusicWidgetProvider().onUpdate(context, manager, ids)
        SunWidgetProvider().onUpdate(context, manager, ids)
        ClockWidgetProvider().onUpdate(context, manager, ids)
        WeatherWidgetProvider().onUpdate(context, manager, ids)
        StatsWidgetProvider().onUpdate(context, manager, ids)
        ChronosWidgetProvider().onUpdate(context, manager, ids)
    }
}
