package com.nabilakhairunnisa0028.picory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nabilakhairunnisa0028.picory.ui.screen.MainScreen
import com.nabilakhairunnisa0028.picory.ui.theme.PicoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PicoryTheme {
                MainScreen()
            }
        }
    }
}

