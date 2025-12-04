package com.smartaction.app

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smartaction.app.presentation.processtext.ProcessTextActivity
import org.hamcrest.Matchers.containsString
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Integration test for ProcessText functionality
 * Tests that the app can handle ProcessText intents without the 1.5GB AI model
 */
@RunWith(AndroidJUnit4::class)
class ProcessTextIntegrationTest {

    @Test
    fun processTextActivity_launchesWithParisText_showsNavigationCategory() {
        // Given: An intent with ProcessText action and "Fly to Paris" text
        val intent = Intent(ApplicationProvider.getApplicationContext(), ProcessTextActivity::class.java).apply {
            action = Intent.ACTION_PROCESS_TEXT
            putExtra(Intent.EXTRA_PROCESS_TEXT, "Fly to Paris")
        }

        // When: Launching ProcessTextActivity with this intent
        ActivityScenario.launch<ProcessTextActivity>(intent).use { scenario ->
            
            // Then: The bottom sheet should display the selected text
            onView(withId(R.id.tvSelectedText))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("Fly to Paris"))))

            // And: The status should show "NAVIGATION" category
            onView(withId(R.id.tvStatus))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("NAVIGATION"))))

            // And: The action button should be visible with "Open in Maps" text
            onView(withId(R.id.btnAction))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("Maps"))))
        }
    }

    @Test
    fun processTextActivity_launchesWithShoppingText_showsShoppingCategory() {
        // Given: An intent with shopping-related text
        val intent = Intent(ApplicationProvider.getApplicationContext(), ProcessTextActivity::class.java).apply {
            action = Intent.ACTION_PROCESS_TEXT
            putExtra(Intent.EXTRA_PROCESS_TEXT, "Buy iPhone 15")
        }

        // When: Launching ProcessTextActivity
        ActivityScenario.launch<ProcessTextActivity>(intent).use { scenario ->
            
            // Then: Should show SHOPPING category
            onView(withId(R.id.tvStatus))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("SHOPPING"))))

            // And: Should show Amazon action
            onView(withId(R.id.btnAction))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("Amazon"))))
        }
    }

    @Test
    fun processTextActivity_launchesWithCodingText_showsCodingCategory() {
        // Given: An intent with coding-related text
        val intent = Intent(ApplicationProvider.getApplicationContext(), ProcessTextActivity::class.java).apply {
            action = Intent.ACTION_PROCESS_TEXT
            putExtra(Intent.EXTRA_PROCESS_TEXT, "How to code in Kotlin")
        }

        // When: Launching ProcessTextActivity
        ActivityScenario.launch<ProcessTextActivity>(intent).use { scenario ->
            
            // Then: Should show CODING category
            onView(withId(R.id.tvStatus))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("CODING"))))

            // And: Should show Stack Overflow action
            onView(withId(R.id.btnAction))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("Stack Overflow"))))
        }
    }

    @Test
    fun processTextActivity_launchesWithGeneralText_showsGeneralCategory() {
        // Given: An intent with general text
        val intent = Intent(ApplicationProvider.getApplicationContext(), ProcessTextActivity::class.java).apply {
            action = Intent.ACTION_PROCESS_TEXT
            putExtra(Intent.EXTRA_PROCESS_TEXT, "Hello world")
        }

        // When: Launching ProcessTextActivity
        ActivityScenario.launch<ProcessTextActivity>(intent).use { scenario ->
            
            // Then: Should show GENERAL category
            onView(withId(R.id.tvStatus))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("GENERAL"))))

            // And: Should show Web Search action
            onView(withId(R.id.btnAction))
                .check(matches(isDisplayed()))
                .check(matches(withText(containsString("Search"))))
        }
    }

    @Test
    fun processTextActivity_showsInferenceTime() {
        // Given: An intent with any text
        val intent = Intent(ApplicationProvider.getApplicationContext(), ProcessTextActivity::class.java).apply {
            action = Intent.ACTION_PROCESS_TEXT
            putExtra(Intent.EXTRA_PROCESS_TEXT, "Test text")
        }

        // When: Launching ProcessTextActivity
        ActivityScenario.launch<ProcessTextActivity>(intent).use { scenario ->
            
            // Then: Should show inference time indicator
            onView(withId(R.id.tvInferenceTime))
                .check(matches(isDisplayed()))
        }
    }
}
