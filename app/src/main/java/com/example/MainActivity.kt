package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.SeriesRepository
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.screens.MainAppScreen

class MainActivity : ComponentActivity() {
    
    // Lazy initialize Room Database
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "yabancidizi_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    // Lazy initialize Repository
    private val repository by lazy {
        SeriesRepository(
            watchlistDao = database.watchlistDao(),
            watchedEpisodeDao = database.watchedEpisodeDao()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                // Compile the main ViewModel using constructor repository injection factory
                val mainViewModel: MainViewModel = viewModel(
                    factory = MainViewModel.Factory(repository)
                )

                // Main screen container layout
                MainAppScreen(viewModel = mainViewModel)
            }
        }
    }
}
