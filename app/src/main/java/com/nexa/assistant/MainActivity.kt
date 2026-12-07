package com.nexa.assistant

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.nexa.assistant.core.AppForeground
import com.nexa.assistant.ui.screens.NexaCompleteApp
import com.nexa.assistant.ui.theme.NexaTheme
import com.nexa.assistant.ui.viewmodel.NexaViewModel

class MainActivity : ComponentActivity() {
    private val vm: NexaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        vm.attachActivity(this)
        handleIncomingIntent(intent)
        setContent {
            NexaTheme {
                NexaCompleteApp(vm = vm)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        AppForeground.visible = true
    }

    override fun onStop() {
        AppForeground.visible = false
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val quickCmd = intent?.getStringExtra("nexa_quick_cmd")?.trim().orEmpty()
        if (quickCmd.isNotEmpty()) {
            intent?.removeExtra("nexa_quick_cmd")
            if (intent?.getBooleanExtra("nexa_from_wake", false) == true) {
                intent?.removeExtra("nexa_from_wake")
                vm.markWakeTriggered()
            }
            vm.submitCommand(quickCmd, fromVoice = false)
        }
    }
}
