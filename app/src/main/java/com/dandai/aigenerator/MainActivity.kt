package com.dandai.aigenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dandai.aigenerator.ui.navigation.AppNavHost
import com.dandai.aigenerator.ui.theme.AiImageGeneratorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AiImageGeneratorTheme {
                AppNavHost()
            }
        }
    }
}
