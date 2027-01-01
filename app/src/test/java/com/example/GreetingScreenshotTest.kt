package com.example

import android.view.LayoutInflater
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GreetingScreenshotTest {

    @Test
    fun widgetLayoutsInflate() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val inflater = LayoutInflater.from(context)
        val layouts = listOf(
            R.layout.widget_battery,
            R.layout.widget_clock,
            R.layout.widget_moon,
            R.layout.widget_music,
            R.layout.widget_stats,
            R.layout.widget_sun,
            R.layout.widget_weather,
            R.layout.widget_chronos
        )
        layouts.forEach { layoutId ->
            val view = inflater.inflate(layoutId, null)
            assertNotNull(view.findViewById(R.id.widget_root))
        }
    }
}
