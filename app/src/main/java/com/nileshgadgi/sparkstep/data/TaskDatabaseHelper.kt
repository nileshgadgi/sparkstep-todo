package com.nileshgadgi.sparkstep.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class TaskDatabaseHelper(
    context: Context,
    databaseName: String = DATABASE_NAME
) : SQLiteOpenHelper(
    context.applicationContext,
    databaseName,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_TASKS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_NOTES TEXT NOT NULL DEFAULT '',
                $COL_ENERGY TEXT NOT NULL DEFAULT 'STEADY',
                $COL_DURATION_MIN INTEGER NOT NULL DEFAULT 10,
                $COL_CATEGORY TEXT NOT NULL DEFAULT 'PERSONAL',
                $COL_DUE_DATE INTEGER,
                $COL_STARTER_STEP TEXT NOT NULL DEFAULT '',
                $COL_STARTER_DONE INTEGER NOT NULL DEFAULT 0,
                $COL_COMPLETED INTEGER NOT NULL DEFAULT 0,
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_COMPLETED_AT INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future schema migrations go here.
    }

    fun getAllTasks(): List<TodoTask> {
        val tasks = mutableListOf<TodoTask>()
        val db = readableDatabase
        db.query(
            TABLE_TASKS,
            null,
            null,
            null,
            null,
            null,
            "$COL_CREATED_AT DESC"
        ).use { cursor ->
            val idxId = cursor.getColumnIndexOrThrow(COL_ID)
            val idxTitle = cursor.getColumnIndexOrThrow(COL_TITLE)
            val idxNotes = cursor.getColumnIndexOrThrow(COL_NOTES)
            val idxEnergy = cursor.getColumnIndexOrThrow(COL_ENERGY)
            val idxDuration = cursor.getColumnIndexOrThrow(COL_DURATION_MIN)
            val idxCategory = cursor.getColumnIndexOrThrow(COL_CATEGORY)
            val idxDueDate = cursor.getColumnIndexOrThrow(COL_DUE_DATE)
            val idxStarter = cursor.getColumnIndexOrThrow(COL_STARTER_STEP)
            val idxStarterDone = cursor.getColumnIndexOrThrow(COL_STARTER_DONE)
            val idxCompleted = cursor.getColumnIndexOrThrow(COL_COMPLETED)
            val idxCreatedAt = cursor.getColumnIndexOrThrow(COL_CREATED_AT)
            val idxCompletedAt = cursor.getColumnIndexOrThrow(COL_COMPLETED_AT)

            while (cursor.moveToNext()) {
                tasks.add(
                    TodoTask(
                        id = cursor.getLong(idxId),
                        title = cursor.getString(idxTitle),
                        notes = cursor.getString(idxNotes),
                        energy = EnergyLevel.fromName(cursor.getString(idxEnergy)),
                        duration = DurationEstimate.fromMinutes(cursor.getInt(idxDuration)),
                        category = TaskCategory.fromName(cursor.getString(idxCategory)),
                        dueDateMillis = if (cursor.isNull(idxDueDate)) null else cursor.getLong(idxDueDate),
                        starterStep = cursor.getString(idxStarter),
                        starterDone = cursor.getInt(idxStarterDone) == 1,
                        isCompleted = cursor.getInt(idxCompleted) == 1,
                        createdAtMillis = cursor.getLong(idxCreatedAt),
                        completedAtMillis = if (cursor.isNull(idxCompletedAt)) null else cursor.getLong(idxCompletedAt)
                    )
                )
            }
        }
        return tasks
    }

    fun insertTask(task: TodoTask): Long {
        val values = task.toContentValues()
        return writableDatabase.insert(TABLE_TASKS, null, values)
    }

    fun updateTask(task: TodoTask) {
        val values = task.toContentValues()
        writableDatabase.update(
            TABLE_TASKS,
            values,
            "$COL_ID = ?",
            arrayOf(task.id.toString())
        )
    }

    fun deleteTask(taskId: Long) {
        writableDatabase.delete(
            TABLE_TASKS,
            "$COL_ID = ?",
            arrayOf(taskId.toString())
        )
    }

    fun deleteCompletedTasks() {
        writableDatabase.delete(
            TABLE_TASKS,
            "$COL_COMPLETED = 1",
            null
        )
    }

    private fun TodoTask.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_TITLE, title)
        put(COL_NOTES, notes)
        put(COL_ENERGY, energy.name)
        put(COL_DURATION_MIN, duration.minutes)
        put(COL_CATEGORY, category.name)
        if (dueDateMillis != null) put(COL_DUE_DATE, dueDateMillis) else putNull(COL_DUE_DATE)
        put(COL_STARTER_STEP, starterStep)
        put(COL_STARTER_DONE, if (starterDone) 1 else 0)
        put(COL_COMPLETED, if (isCompleted) 1 else 0)
        put(COL_CREATED_AT, createdAtMillis)
        if (completedAtMillis != null) put(COL_COMPLETED_AT, completedAtMillis) else putNull(COL_COMPLETED_AT)
    }

    companion object {
        private const val DATABASE_NAME = "sparkstep_tasks.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TASKS = "tasks"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_NOTES = "notes"
        private const val COL_ENERGY = "energy"
        private const val COL_DURATION_MIN = "duration_min"
        private const val COL_CATEGORY = "category"
        private const val COL_DUE_DATE = "due_date"
        private const val COL_STARTER_STEP = "starter_step"
        private const val COL_STARTER_DONE = "starter_done"
        private const val COL_COMPLETED = "completed"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_COMPLETED_AT = "completed_at"
    }
}

