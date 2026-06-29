package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.data.local.TransferDatabase
import com.example.data.repository.TransferRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TransferViewModel
import com.example.ui.viewmodel.TransferViewModelFactory

class MainActivity : ComponentActivity() {

    // Lazy Room Database setup
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            TransferDatabase::class.java,
            "mert_transfer_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    // Lazy Repository setup
    private val repository by lazy {
        TransferRepository(database)
    }

    // ViewModel initialized via Custom Factory
    private val viewModel: TransferViewModel by viewModels {
        TransferViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}
