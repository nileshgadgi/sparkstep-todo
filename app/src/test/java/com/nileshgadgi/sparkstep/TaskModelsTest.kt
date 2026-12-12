package com.nileshgadgi.sparkstep

import com.nileshgadgi.sparkstep.data.BatteryMood
import com.nileshgadgi.sparkstep.data.DurationEstimate
import com.nileshgadgi.sparkstep.data.EnergyLevel
import com.nileshgadgi.sparkstep.data.TaskCategory
import com.nileshgadgi.sparkstep.data.ThemeMode
import com.nileshgadgi.sparkstep.data.TodoTask
import com.nileshgadgi.sparkstep.data.filterAndSortTasks
import com.nileshgadgi.sparkstep.data.formatDueDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class TaskModelsTest {

    private val sampleTasks = listOf(
        TodoTask(id = 1, title = "Water plants", energy = EnergyLevel.LOW, createdAtMillis = 100),
        TodoTask(id = 2, title = "Write spec", energy = EnergyLevel.HIGH, createdAtMillis = 200),
        TodoTask(id = 3, title = "Reply to Maya", energy = EnergyLevel.STEADY, createdAtMillis = 300),
        TodoTask(id = 4, title = "Archived chore", energy = EnergyLevel.LOW, isCompleted = true, createdAtMillis = 400)
    )

    @Test
    fun lowBatteryMoodReturnsOnlyLowEnergyActiveTasks() {
        val result = filterAndSortTasks(sampleTasks, BatteryMood.LOW, "", showCompleted = false)
        assertEquals(listOf(1L), result.map { it.id })
    }

    @Test
    fun steadyMoodExcludesHighEnergyTasks() {
        val result = filterAndSortTasks(sampleTasks, BatteryMood.STEADY, "", showCompleted = false)
        assertEquals(listOf(3L, 1L), result.map { it.id })
    }

    @Test
    fun chargedMoodPrioritizesHighEnergyFirst() {
        val result = filterAndSortTasks(sampleTasks, BatteryMood.CHARGED, "", showCompleted = false)
        assertEquals(2L, result.first().id)
        assertEquals(3, result.size)
    }

    @Test
    fun searchFiltersByTitleNotesStarterAndCategory() {
        val enriched = listOf(
            TodoTask(id = 1, title = "Water plants", category = TaskCategory.HEALTH),
            TodoTask(id = 2, title = "Plan week", notes = "Check dentist reminder"),
            TodoTask(id = 3, title = "Organize desk", starterStep = "Clear coffee mug")
        )
        assertEquals(listOf(1L), filterAndSortTasks(enriched, BatteryMood.ALL, "health", false).map { it.id })
        assertEquals(listOf(2L), filterAndSortTasks(enriched, BatteryMood.ALL, "DENTIST", false).map { it.id })
        assertEquals(listOf(3L), filterAndSortTasks(enriched, BatteryMood.ALL, "coffee", false).map { it.id })
    }

    @Test
    fun whitespaceSearchMatchesAllActiveTasks() {
        val result = filterAndSortTasks(sampleTasks, BatteryMood.ALL, "   ", showCompleted = false)
        assertEquals(3, result.size)
    }

    @Test
    fun tasksSortByEarliestDueDateBeforeNullDueDates() {
        val tasks = listOf(
            TodoTask(id = 1, title = "No date", dueDateMillis = null, createdAtMillis = 999),
            TodoTask(id = 2, title = "Later", dueDateMillis = 2_000L, createdAtMillis = 100),
            TodoTask(id = 3, title = "Sooner", dueDateMillis = 1_000L, createdAtMillis = 50)
        )
        val result = filterAndSortTasks(tasks, BatteryMood.ALL, "", showCompleted = false)
        assertEquals(listOf(3L, 2L, 1L), result.map { it.id })
    }

    @Test
    fun completedFilterIgnoresMoodFilter() {
        val result = filterAndSortTasks(sampleTasks, BatteryMood.CHARGED, "", showCompleted = true)
        assertEquals(listOf(4L), result.map { it.id })
    }

    @Test
    fun formatDueDateUsesUtcCalendarDayRegardlessOfLocalTimezone() {
        val utcMidnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 15)
        }.timeInMillis

        val originalTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            assertEquals("Dec 15", formatDueDate(utcMidnight, "MMM d", Locale.US))
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun enumFallbacksHandleUnknownValuesSafely() {
        assertEquals(EnergyLevel.STEADY, EnergyLevel.fromName("UNKNOWN"))
        assertEquals(TaskCategory.PERSONAL, TaskCategory.fromName(null))
        assertEquals(DurationEstimate.TEN_MIN, DurationEstimate.fromMinutes(999))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromName("INVALID"))
    }
}
