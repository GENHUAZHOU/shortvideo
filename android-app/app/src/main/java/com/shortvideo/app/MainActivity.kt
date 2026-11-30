package com.shortvideo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.shortvideo.app.presentation.ShortVideoApp
import com.shortvideo.app.presentation.theme.ShortVideoTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 单一 Activity 架构：所有页面由 Compose Navigation 承载。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ShortVideoTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    ShortVideoApp()
                }
            }
        }
    }
}
