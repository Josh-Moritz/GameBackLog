package com.example.gamebacklog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun SteamImportDialog(
    isImporting: Boolean,
    importMessage: String?,
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {

    var steamId by remember {
        mutableStateOf("")
    }

    AlertDialog(

        onDismissRequest = {
            if (!isImporting) {
                onDismiss()
            }
        },

        title = {
            Text("Import Steam Library")
        },

        text = {
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    "Enter your SteamID64 to import " +
                            "your owned games and playtime."
                )

                OutlinedTextField(
                    value = steamId,

                    onValueChange = {
                        steamId = it
                            .filter { char -> char.isDigit() }
                            .take(17)
                    },

                    label = {
                        Text("SteamID64")
                    },

                    placeholder = {
                        Text("7656119...")
                    },

                    singleLine = true,

                    enabled = !isImporting,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),

                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Your Steam game details must be public.",
                    style = MaterialTheme.typography.bodySmall
                )

                if (isImporting) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Importing your games...")
                }

                if (importMessage != null) {
                    Text(importMessage)
                }
            }
        },

        confirmButton = {

            TextButton(
                enabled = steamId.length == 17 &&
                        !isImporting,

                onClick = {
                    onImport(steamId)
                }
            ) {
                Text("Import")
            }
        },

        dismissButton = {

            TextButton(
                enabled = !isImporting,
                onClick = onDismiss
            ) {
                Text("Close")
            }
        }
    )
}