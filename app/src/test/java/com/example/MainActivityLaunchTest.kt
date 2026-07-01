package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(instrumentedPackages = ["androidx.loader.content"])
class MainActivityLaunchTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testActivityLaunchesSuccessfully() {
        // If the activity crashes on launch (e.g. inside onCreate or in the initial compose rendering),
        // createAndroidComposeRule<MainActivity>() will fail during setup.
        // If it reaches here, the app successfully opened.
        assert(true)
    }
}
