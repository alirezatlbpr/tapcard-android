package com.tapcard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.tapcard.app.ui.TapCardApp
import com.tapcard.app.ui.TapCardController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val controller = remember { TapCardController(context.applicationContext) }
            DisposableEffect(Unit) {
                onDispose { controller.dispose() }
            }
            TapCardApp(controller)
        }
    }
}
