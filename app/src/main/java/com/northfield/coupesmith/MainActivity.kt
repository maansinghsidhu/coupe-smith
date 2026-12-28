package com.northfield.coupesmith

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.coupesmith.ui.screens.CoupesmithAppRoot
import com.northfield.coupesmith.ui.state.CoupesmithViewModel
import com.northfield.coupesmith.ui.state.MatrixTab
import com.northfield.coupesmith.ui.theme.CoupesmithTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CoupesmithViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleLaunchIntent(intent)
        }
        setContent {
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.onResumeLifecycle()
            }
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            CoupesmithTheme(dynamicColor = uiState.prefs.useDynamicColor) {
                CoupesmithAppRoot(
                    state = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            CoupesmithApp.ACTION_OPEN_TAB -> {
                val rawTab = intent.getStringExtra(CoupesmithApp.EXTRA_TAB) ?: return
                runCatching { MatrixTab.valueOf(rawTab) }.getOrNull()?.let { tab ->
                    viewModel.selectTab(tab)
                }
            }

            Intent.ACTION_SEND -> {
                val shared = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!shared.isNullOrBlank()) {
                    viewModel.handleIncomingSharedText(shared)
                }
            }
        }
    }
}
