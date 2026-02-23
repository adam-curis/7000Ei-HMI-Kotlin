package com.curissystem.curishmi.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.curissystem.curishmi.ui.theme.CurisLoading

/** MAUI parity: white rounded card, indicator #0A6CBF, "Initializing…" 20sp Semibold #0A6CBF */
@Composable
fun LoadingOverlay(message: String = "Initializing…") {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6FFFFFF)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.padding(30.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(30.dp)
            ) {
                CircularProgressIndicator(
                    color = CurisLoading,
                    modifier = Modifier.size(80.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CurisLoading
                )
            }
        }
    }
}
