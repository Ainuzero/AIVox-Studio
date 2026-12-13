package com.aivox.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AIVoxApp() }
    }
}

@Composable
private fun AIVoxApp() {
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF9B8CFF),
        secondary = Color(0xFF62C8F2),
        background = Color(0xFF101116),
        surface = Color(0xFF1A1C25)
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF101116)) {
            Column(
                modifier = Modifier.fillMaxSize().background(Color(0xFF101116)).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text("AIVOX STUDIO", color = Color(0xFF9B8CFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Your music starts here.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(
                    "M0 foundation build\n\nThe Android shell is ready for the DAW core milestone.",
                    color = Color(0xFFB9BBC8), fontSize = 15.sp, modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}
