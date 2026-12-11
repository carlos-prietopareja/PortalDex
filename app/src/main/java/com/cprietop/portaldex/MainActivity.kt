package com.cprietop.portaldex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cprietop.portaldex.presentation.PortalDexApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PortalDexApplication).container
        setContent {
            PortalDexApp(
                searchCharacters = container.searchCharacters,
                getCharacterDetails = container.getCharacterDetails,
            )
        }
    }
}
