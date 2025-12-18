package com.abhinav.points

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize database
        val database = AppDatabase.getDataBase(this)
        val repository = PlayerRepository(database.playerDao())
        val viewModel = PlayerViewModel(repository) // Create ViewModel directly

        setContent {
            MaterialTheme {
                Surface {
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}