package com.example.bhashatranscript

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.bhashatranscript.ui.AppScreen
import com.example.bhashatranscript.ui.theme.BhashaTranscriptTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BhashaTranscriptTheme {
                AppScreen()
            }
        }
    }
}
