package com.northfield.coupesmith

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = CoupesmithApp::class)
class CoupesmithUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_rendersSpecLabAndInteractiveCanvas() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("txt_active_spec_name").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("txt_active_spec_name").assertIsDisplayed()
        composeRule.onNodeWithTag("canvas_ternary_balance").assertIsDisplayed()
        composeRule.onNodeWithTag("txt_balance_zone").assertIsDisplayed()
    }

    @Test
    fun tabNavigation_switchesBetweenBarMatrixAndBatchPrep() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("tab_BAR_MATRIX").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tab_BAR_MATRIX").performClick()
        composeRule.onNodeWithTag("list_bar_matrix").assertIsDisplayed()
        composeRule.onNodeWithTag("chip_filter_zero_proof").performClick()

        composeRule.onNodeWithTag("tab_BATCH_PREP").performClick()
        composeRule.onNodeWithTag("list_batch_prep").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_batch_inc").performClick()
        composeRule.onNodeWithTag("txt_batch_servings").assertIsDisplayed()
    }

    @Test
    fun shareImportSheet_importsSampleSpecIntoLab() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("btn_open_share_import").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_open_share_import").performClick()
        composeRule.onNodeWithTag("btn_fill_sample_import").performClick()
        composeRule.onNodeWithTag("btn_commit_import").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("txt_active_spec_name").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("txt_active_spec_name").assertIsDisplayed()
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertTrueCheck(app.packageName == "com.northfield.coupesmith")
    }

    private fun assertTrueCheck(cond: Boolean) {
        if (!cond) error("Expected condition to be true")
    }
}
