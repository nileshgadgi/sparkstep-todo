package com.nileshgadgi.sparkstep

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nileshgadgi.sparkstep.data.DurationEstimate
import com.nileshgadgi.sparkstep.data.EnergyLevel
import com.nileshgadgi.sparkstep.data.TaskCategory
import com.nileshgadgi.sparkstep.data.TaskDatabaseHelper
import com.nileshgadgi.sparkstep.data.TaskRepository
import com.nileshgadgi.sparkstep.data.ThemeMode
import com.nileshgadgi.sparkstep.data.TodoTask
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskPersistenceTest {

    private lateinit var context: Context
    private val testDbName = "sparkstep_persistence_test.db"
    private val testPrefsName = "sparkstep_persistence_test_prefs"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(testDbName)
        context.getSharedPreferences(testPrefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        context.deleteDatabase(testDbName)
        context.getSharedPreferences(testPrefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun databaseHelperCrudPreservesAllFieldsAndNulls() {
        val db = TaskDatabaseHelper(context, testDbName)
        val original = TodoTask(
            title = "Write integration test",
            notes = "Verify SQLite round trip",
            energy = EnergyLevel.HIGH,
            duration = DurationEstimate.TWENTY_FIVE_MIN,
            category = TaskCategory.WORK,
            dueDateMillis = 1_797_120_000_000L,
            starterStep = "Create test file",
            starterDone = true,
            isCompleted = false,
            createdAtMillis = 123_456L,
            completedAtMillis = null
        )

        val insertedId = db.insertTask(original)
        assertTrue(insertedId > 0L)

        val loaded = db.getAllTasks().single()
        assertEquals(insertedId, loaded.id)
        assertEquals(original.title, loaded.title)
        assertEquals(original.notes, loaded.notes)
        assertEquals(original.energy, loaded.energy)
        assertEquals(original.duration, loaded.duration)
        assertEquals(original.category, loaded.category)
        assertEquals(original.dueDateMillis, loaded.dueDateMillis)
        assertEquals(original.starterStep, loaded.starterStep)
        assertTrue(loaded.starterDone)
        assertFalse(loaded.isCompleted)
        assertNull(loaded.completedAtMillis)

        val updated = loaded.copy(
            title = "Updated title",
            dueDateMillis = null,
            isCompleted = true,
            completedAtMillis = 999_999L
        )
        db.updateTask(updated)

        val reloaded = db.getAllTasks().single()
        assertEquals("Updated title", reloaded.title)
        assertNull(reloaded.dueDateMillis)
        assertTrue(reloaded.isCompleted)
        assertEquals(999_999L, reloaded.completedAtMillis)

        db.insertTask(TodoTask(title = "Keep active", createdAtMillis = 200_000L))
        db.deleteCompletedTasks()
        val remaining = db.getAllTasks()
        assertEquals(1, remaining.size)
        assertEquals("Keep active", remaining.single().title)

        db.deleteTask(remaining.single().id)
        assertTrue(db.getAllTasks().isEmpty())
        db.close()
    }

    @Test
    fun repositorySeedsOnceAndPersistsThemeAndTasksAcrossInstances() {
        val repo1 = TaskRepository(context, testDbName, testPrefsName)
        waitUntil { repo1.tasks.value.size == 4 }

        repo1.setThemeMode(ThemeMode.DARK)
        repo1.saveTask(
            TodoTask(
                title = "Persisted custom task",
                energy = EnergyLevel.LOW,
                starterStep = "Take one step"
            )
        )
        waitUntil { repo1.tasks.value.any { it.title == "Persisted custom task" } }

        val repo2 = TaskRepository(context, testDbName, testPrefsName)
        waitUntil { repo2.tasks.value.size == 5 }

        assertEquals(ThemeMode.DARK, repo2.themeMode.value)
        assertEquals(5, repo2.tasks.value.size)
        assertTrue(repo2.tasks.value.any { it.title == "Persisted custom task" })
    }

    private fun waitUntil(timeoutMs: Long = 3_000L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > deadline) {
                throw AssertionError("Timed out waiting for repository state")
            }
            Thread.sleep(25)
        }
    }
}

