package com.nileshgadgi.sparkstep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nileshgadgi.sparkstep.data.TaskRepository
import com.nileshgadgi.sparkstep.ui.SparkStepApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = TaskRepository(applicationContext)
        setContent {
            SparkStepApp(repository = repository)
        }
    }
}

