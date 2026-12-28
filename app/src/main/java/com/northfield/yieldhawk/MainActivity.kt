package com.northfield.yieldhawk

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.yieldhawk.ui.YieldHawkApp
import com.northfield.yieldhawk.ui.YieldHawkViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: YieldHawkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            dispatchOneShotIntent(intent)
        }

        setContent {
            YieldHawkApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchOneShotIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    private fun dispatchOneShotIntent(incoming: Intent?) {
        if (incoming == null) return
        if (incoming.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val sharedText = incoming.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            if (sharedText.isNotBlank()) {
                viewModel.handleIncomingShareText(sharedText)
            }
            incoming.action = null
            incoming.removeExtra(Intent.EXTRA_TEXT)
            return
        }

        val dealId = incoming.getStringExtra(EXTRA_DEAL_ID)
        if (!dealId.isNullOrBlank()) {
            viewModel.selectDeal(dealId)
            incoming.removeExtra(EXTRA_DEAL_ID)
        }

        val mode = incoming.getStringExtra(EXTRA_OPEN_MODE)
        if (!mode.isNullOrBlank()) {
            viewModel.handleOpenMode(mode)
            incoming.removeExtra(EXTRA_OPEN_MODE)
        }
    }

    companion object {
        const val EXTRA_DEAL_ID = "extra_deal_id"
        const val EXTRA_OPEN_MODE = "extra_open_mode"
    }
}
