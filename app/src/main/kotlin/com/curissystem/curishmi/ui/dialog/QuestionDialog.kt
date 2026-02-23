package com.curissystem.curishmi.ui.dialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.curissystem.curishmi.ui.theme.CurisBodyText
import com.curissystem.curishmi.ui.theme.CurisBorderCyan
import com.curissystem.curishmi.ui.theme.CurisButton

/** MAUI QuestionPopup parity: 647×400, White, CornerRadius 10, Stroke #1DACDD. Title 40sp Bold #595959, Question 25sp. No: White, Stroke #1C4CA1 3; Yes: #1C4CA1 bg, 75dp height. */
@Composable
fun QuestionDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .width(647.dp)
                .height(400.dp)
                .border(1.dp, CurisBorderCyan, MaterialTheme.shapes.medium),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(48.dp)) {
                Text(title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = CurisBodyText)
                Text(message, style = MaterialTheme.typography.titleLarge, color = CurisBodyText)
                Row(
                    Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(75.dp),
                        border = BorderStroke(3.dp, CurisButton),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CurisButton)
                    ) { Text("No", style = MaterialTheme.typography.titleLarge) }
                    Spacer(Modifier.width(16.dp))
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(75.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CurisButton)
                    ) { Text("Yes", style = MaterialTheme.typography.titleLarge) }
                }
            }
        }
    }
}
