package com.nileshgadgi.sparkstep.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class EnergyLevel(
    val label: String,
    val description: String,
    val weight: Int
) {
    LOW("Low Battery", "Easy wins when tired", 1),
    STEADY("Steady", "Normal everyday focus", 2),
    HIGH("Charged", "Deep focus & creative work", 3);

    companion object {
        fun fromName(value: String?): EnergyLevel =
            entries.firstOrNull { it.name == value } ?: STEADY
    }
}

enum class BatteryMood(
    val label: String,
    val subtitle: String
) {
    ALL("All", "Everything on your list"),
    LOW("Low", "Gentle, zero-friction wins"),
    STEADY("Steady", "Low & steady tasks"),
    CHARGED("Charged", "High-focus tasks prioritized");

    fun matches(taskEnergy: EnergyLevel): Boolean = when (this) {
        ALL -> true
        LOW -> taskEnergy == EnergyLevel.LOW
        STEADY -> taskEnergy == EnergyLevel.LOW || taskEnergy == EnergyLevel.STEADY
        CHARGED -> true
    }
}

enum class TaskCategory(val label: String) {
    PERSONAL("Personal"),
    WORK("Work"),
    ERRANDS("Errands"),
    HEALTH("Health"),
    LEARNING("Learning");

    companion object {
        fun fromName(value: String?): TaskCategory =
            entries.firstOrNull { it.name == value } ?: PERSONAL
    }
}

enum class DurationEstimate(
    val minutes: Int,
    val label: String
) {
    TWO_MIN(2, "2 min"),
    TEN_MIN(10, "10 min"),
    TWENTY_FIVE_MIN(25, "25 min"),
    FORTY_FIVE_PLUS(45, "45+ min");

    companion object {
        fun fromMinutes(minutes: Int): DurationEstimate =
            entries.firstOrNull { it.minutes == minutes } ?: TEN_MIN
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

data class TodoTask(
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val energy: EnergyLevel = EnergyLevel.STEADY,
    val duration: DurationEstimate = DurationEstimate.TEN_MIN,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val dueDateMillis: Long? = null,
    val starterStep: String = "",
    val starterDone: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null
)

fun filterAndSortTasks(
    tasks: List<TodoTask>,
    mood: BatteryMood,
    searchQuery: String,
    showCompleted: Boolean
): List<TodoTask> {
    val trimmedQuery = searchQuery.trim().lowercase()
    return tasks
        .asSequence()
        .filter { task -> task.isCompleted == showCompleted }
        .filter { task ->
            if (showCompleted) true else mood.matches(task.energy)
        }
        .filter { task ->
            if (trimmedQuery.isEmpty()) {
                true
            } else {
                task.title.lowercase().contains(trimmedQuery) ||
                    task.notes.lowercase().contains(trimmedQuery) ||
                    task.starterStep.lowercase().contains(trimmedQuery) ||
                    task.category.label.lowercase().contains(trimmedQuery)
            }
        }
        .sortedWith(
            compareByDescending<TodoTask> { task ->
                if (mood == BatteryMood.CHARGED && !showCompleted) {
                    task.energy.weight
                } else {
                    0
                }
            }.thenBy { task ->
                task.dueDateMillis ?: Long.MAX_VALUE
            }.thenByDescending { task ->
                task.createdAtMillis
            }
        )
        .toList()
}

/**
 * Formats Material 3 DatePicker UTC midnight timestamps without local timezone day-shift.
 */
fun formatDueDate(dueDateMillis: Long, pattern: String = "MMM d", locale: Locale = Locale.getDefault()): String {
    val formatter = SimpleDateFormat(pattern, locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(dueDateMillis))
}

