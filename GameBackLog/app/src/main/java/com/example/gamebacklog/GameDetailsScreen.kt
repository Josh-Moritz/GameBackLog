package com.example.gamebacklog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gamebacklog.data.Game

@Composable
fun GameDetailsScreen(
    game: Game,
    onBack: () -> Unit,
    onSave: (Game) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var notes by remember(game.id, game.notes) {
        mutableStateOf(game.notes)
    }

    var genre by remember(game.id, game.genre) {
        mutableStateOf(game.genre)
    }

    var rating by remember(game.id, game.rating) {
        mutableIntStateOf(game.rating)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Back to Library")
        }

        Text(
            text = game.title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = game.platform,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Playtime")

                    Text(
                        "${game.hours} hours",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Status")

                    Text(
                        game.status,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        Text(
            "Your Rating",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            (1..5).forEach { star ->
                TextButton(
                    onClick = {
                        rating = if (rating == star) 0 else star
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Text(
                        text = if (star <= rating) "★" else "☆",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Text(
            if (rating == 0) "Not rated"
            else "$rating out of 5 stars"
        )

        OutlinedTextField(
            value = genre,
            onValueChange = { genre = it },
            label = { Text("Genre") },
            placeholder = { Text("Action RPG, Adventure, etc.") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Personal Notes") },
            placeholder = { Text("Write your thoughts about this game...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 8
        )

        Button(
            onClick = {
                onSave(
                    game.copy(
                        genre = genre.trim(),
                        notes = notes.trim(),
                        rating = rating
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Details")
        }

        HorizontalDivider()

        OutlinedButton(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Game Information")
        }

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Delete Game")
        }
    }
}