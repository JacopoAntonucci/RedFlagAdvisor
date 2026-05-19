package com.example.redflagadvisor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.redflagadvisor.data.remote.SupabaseProvider
import com.example.redflagadvisor.di.ViewModelFactory
import com.example.redflagadvisor.ui.navigation.AppNavGraph
import com.example.redflagadvisor.ui.theme.RedFlagAdvisorTheme

class MainActivity : ComponentActivity() {

  private val appContainer by lazy { (application as RedFlagAdvisorApp).container }
    private val viewModelFactory by lazy { ViewModelFactory(appContainer) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleInviteIntent(intent)

        setContent {
            RedFlagAdvisorTheme {
                if (!SupabaseProvider.isConfigured) {
                    Scaffold { padding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Configura SUPABASE_URL e SUPABASE_ANON_KEY in local.properties\n" +
                                    "(vedi local.properties.example)",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                } else {
                    AppNavGraph(
                        factory = viewModelFactory,
                        startInviteToken = extractInviteToken(intent),
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleInviteIntent(intent)
    }

    private fun handleInviteIntent(intent: Intent?) {
        extractInviteToken(intent)
    }

    private fun extractInviteToken(intent: Intent?): String? {
        val data: Uri? = intent?.data ?: return null
        if (data?.scheme == "redflagadvisor" && data.host == "invite") {
            return data.lastPathSegment
        }
        return null
    }
}
