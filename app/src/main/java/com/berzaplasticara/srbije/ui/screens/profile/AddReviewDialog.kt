package com.berzaplasticara.srbije.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddReviewDialog(
    sellerName: String,
    onDismiss: () -> Unit,
    onSubmitReview: (isPositive: Boolean, comment: String) -> Unit
) {
    var isPositive by remember { mutableStateOf(true) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ocenite oglašivača: $sellerName", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column {
                Text("Izaberite utisak:", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FilterChip(
                        selected = isPositive,
                        onClick = { isPositive = true },
                        leadingIcon = { Icon(Icons.Default.ThumbUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        label = { Text("Pozitivna", fontSize = 15.sp) }
                    )

                    FilterChip(
                        selected = !isPositive,
                        onClick = { isPositive = false },
                        leadingIcon = { Icon(Icons.Default.ThumbDown, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        label = { Text("Negativna", fontSize = 15.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Komentar utiska", fontSize = 14.sp) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitReview(isPositive, comment) },
                enabled = comment.isNotBlank()
            ) {
                Text("Pošalji utisak")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Odustani")
            }
        }
    )
}
