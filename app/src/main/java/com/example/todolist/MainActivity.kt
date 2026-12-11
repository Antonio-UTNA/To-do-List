package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.todolist.ui.MainViewModel
import com.example.todolist.ui.navigation.AppNavigation
import com.example.todolist.ui.theme.TodoListTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            TodoListTheme(darkTheme = settings.isDarkMode) {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
