package com.paras.layouts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.paras.layouts.ui.theme.ValoTheme

/**
 * The only Activity. It just hands the screen over to Compose.
 *
 * Old way (XML views):
 *   setContentView(R.layout.activity_main)
 *   The layout lives in res/layout/activity_main.xml (LinearLayout, FrameLayout, ...).
 *
 * New way (Compose, this app):
 *   setContent { ... }
 *   The layout is Kotlin code: Column, Row, Box, ... No XML layout files at all.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Draw behind the status and navigation bars. LayoutApp adds padding so nothing hides under them.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ValoTheme {
                LayoutApp()
            }
        }
    }
}
