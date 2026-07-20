package com.ant.intelligence

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val view = LocalView.current
            AntApp(onSuccessHaptic = { view.performHapticFeedback(HapticFeedbackConstants.CONFIRM) })
        }
    }
}
