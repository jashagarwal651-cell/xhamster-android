package com.siteforge.xhamstercom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.siteforge.xhamstercom.ui.screens.AppScreens
import com.siteforge.xhamstercom.ui.theme.XhamsterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XhamsterTheme {
                AppScreens()
            }
        }
    }
}