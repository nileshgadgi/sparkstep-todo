package com.nileshgadgi.sparkstep

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nileshgadgi.sparkstep.data.TaskRepository
import com.nileshgadgi.sparkstep.ui.SparkStepApp
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SparkStepUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private val dbName = "sparkstep_ui_test.db"
    private val prefsName = "sparkstep_ui_test_prefs"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun mainActivityLaunchesCleanly() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assert(!activity.isFinishing)
            }
        }
    }

    @Test
    fun fullUserJourney_createEditStarterCompleteUndoAndTabs() {
        val repository = TaskRepository(context, dbName, prefsName)
        composeRule.setContent {
            SparkStepApp(repository = repository)
        }

        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Pick up groceries for dinner").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Battery mood filter works ("Low" hides "Draft project status update")
        composeRule.onNodeWithText("Low").performClick()
        composeRule.onNodeWithText("Pick up groceries for dinner").assertIsDisplayed()
        composeRule.onNodeWithText("Draft project status update").assertDoesNotExist()
        composeRule.onNodeWithText("All").performClick()

        // 2. Create a new task with empty-title validation + Shrink It helper
        composeRule.onNodeWithContentDescription("New task").performClick()
        composeRule.onNodeWithText("Add Task").performScrollTo().performClick()
        composeRule.onNodeWithText("Please enter a task title").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("What needs to get done?").performScrollTo().performTextInput("Build release checklist")
        composeRule.onNodeWithText("Shrink It").performScrollTo().performClick()
        composeRule.onNodeWithText("Add Task").performScrollTo().performClick()

        // Wait until repository persists (Active count becomes 5), then scroll LazyColumn to the new task
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Active (5)").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_task_list").performScrollToNode(hasText("Build release checklist"))
        composeRule.onNodeWithText("Build release checklist").assertIsDisplayed()

        // 3. Toggle 2-min starter step on the task card
        composeRule.onNodeWithText("Open the target file and leave a quick TODO on the next line").performClick()
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("2-min starter done!").fetchSemanticsNodes().isNotEmpty()
        }

        // 4. Edit the created task
        composeRule.onNodeWithTag("home_task_list").performScrollToNode(hasText("Build release checklist"))
        composeRule.onNodeWithContentDescription("Edit Build release checklist").performClick()
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Edit Task").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Edit Task").assertIsDisplayed()
        composeRule.onNodeWithText("Build release checklist").performScrollTo().performTextClearance()
        composeRule.onNodeWithText("What needs to get done?").performScrollTo().performTextInput("Build Play Store checklist")
        composeRule.onNodeWithText("Save Changes").performScrollTo().performClick()

        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Tasks").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_task_list").performScrollToNode(hasText("Build Play Store checklist"))
        composeRule.onNodeWithText("Build Play Store checklist").assertIsDisplayed()

        // 5. Delete task and verify Undo restores it
        composeRule.onNodeWithContentDescription("Edit Build Play Store checklist").performClick()
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Edit Task").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Delete task").performClick()
        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Undo").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.waitUntil(3_000L) {
            composeRule.onAllNodesWithText("Active (5)").fetchSemanticsNodes().isNotEmpty()
        }

        // 6. Switch across Insights and Privacy tabs
        composeRule.onNodeWithText("Insights").performClick()
        composeRule.onNodeWithText("Momentum Snapshot").assertIsDisplayed()
        composeRule.onNodeWithText("Active Workload by Energy").assertIsDisplayed()

        composeRule.onNodeWithText("Privacy").performClick()
        composeRule.onNodeWithText("Privacy Policy (Offline-First)").assertIsDisplayed()
        composeRule.onNodeWithText("Dark").performClick()
        composeRule.onNodeWithText("Light").performClick()
    }
}
