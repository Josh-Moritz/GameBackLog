package com.example.gamebacklog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.example.gamebacklog.data.Game
import com.example.gamebacklog.viewmodel.GameViewModel

private val statuses = listOf(
    "Backlog", "Playing", "Completed", "Dropped"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GameBacklogApp()
        }
    }
}

@Composable
fun GameBacklogApp(
    gameViewModel: GameViewModel = viewModel()
) {
    val games by gameViewModel.games.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var randomPick by remember { mutableStateOf<String?>(null) }

    var gameToEdit by remember { mutableStateOf<Game?>(null) }
    var gameToDelete by remember { mutableStateOf<Game?>(null) }

    var showSteamDialog by remember {
        mutableStateOf(false)
    }

    val isImporting by gameViewModel.isImporting
        .collectAsStateWithLifecycle()

    val importMessage by gameViewModel.importMessage
        .collectAsStateWithLifecycle()

    var selectedGameId by remember {
        mutableStateOf<Int?>(null)
    }

    val selectedGame = games.firstOrNull {
        it.id == selectedGameId
    }

    BackHandler(enabled = selectedGameId != null) {
        selectedGameId = null
    }

    val colorScheme = darkColorScheme(
        primary = Color(0xFFB69CFF),
        secondary = Color(0xFF80CBC4),
        background = Color(0xFF101116),
        surface = Color(0xFF1B1C24)
    )

    MaterialTheme(colorScheme = colorScheme) {

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,

            bottomBar = {
                NavigationBar {
                    listOf("Home", "Library").forEach { tab ->

                        NavigationBarItem(
                            selected = selectedTab == tab,

                            onClick = {
                                selectedGameId = null
                                selectedTab = tab
                            },

                            icon = {
                                Text(if (tab == "Home") "H" else "G")
                            },

                            label = {
                                Text(tab)
                            }
                        )
                    }
                }
            },

            floatingActionButton = {
                if (
                    selectedTab == "Library" &&
                    selectedGameId == null
                ) {
                    FloatingActionButton(
                        onClick = {
                            showAddDialog = true
                        }
                    ) {
                        Text("+")
                    }
                }
            }

        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "GAME BACKLOG",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = "Your games. Your progress.",
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {

                    if (selectedGame != null) {

                        GameDetailsScreen(
                            game = selectedGame,

                            onBack = {
                                selectedGameId = null
                            },

                            onSave = { updatedGame ->
                                gameViewModel.updateGame(updatedGame)
                            },

                            onEdit = {
                                gameToEdit = selectedGame
                            },

                            onDelete = {
                                gameToDelete = selectedGame
                            }
                        )

                    } else if (selectedTab == "Home") {

                        Dashboard(
                            games = games,

                            onOpenLibrary = {
                                selectedTab = "Library"
                            },

                            onPickGame = {
                                randomPick = games
                                    .filter {
                                        it.status == "Backlog"
                                    }
                                    .randomOrNull()?.title
                            },

                            randomPick = randomPick
                        )

                    } else {

                        Library(
                            games = games,

                            search = search,

                            onSearchChange = {
                                search = it
                            },

                            filter = filter,

                            onFilterChange = {
                                filter = it
                            },

                            onCycleStatus = { game ->

                                val nextStatus = statuses[
                                    (statuses.indexOf(game.status) + 1)
                                        .mod(statuses.size)
                                ]

                                gameViewModel.updateGame(
                                    game.copy(status = nextStatus)
                                )
                            },

                            onEditGame = { game ->
                                gameToEdit = game
                            },

                            onDeleteGame = { game ->
                                gameToDelete = game
                            },

                            onOpenGame = { game ->
                                selectedGameId = game.id
                            },

                            onImportSteam = {
                                gameViewModel.clearImportMessage()
                                showSteamDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Add game dialog
        if (showAddDialog) {
            AddGameDialog(
                onDismiss = {
                    showAddDialog = false
                },
                onAdd = { title, platform ->
                    gameViewModel.addGame(
                        Game(
                            title = title,
                            platform = platform,
                            status = "Backlog",
                            hours = 0
                        )
                    )
                    showAddDialog = false
                }
            )
        }

        // Edit game dialog
        gameToEdit?.let { game ->

            EditGameDialog(
                game = game,

                onDismiss = {
                    gameToEdit = null
                },

                onSave = { updatedGame ->
                    gameViewModel.updateGame(updatedGame)
                    gameToEdit = null
                }
            )
        }

        // Delete game dialog
        gameToDelete?.let { game ->

            DeleteGameDialog(
                game = game,

                onDismiss = {
                    gameToDelete = null
                },

                onConfirm = {

                    gameViewModel.deleteGame(game)

                    if (selectedGameId == game.id) {
                        selectedGameId = null
                    }

                    gameToDelete = null
                }
            )
        }

        // Steam import dialog
        if (showSteamDialog) {

            SteamImportDialog(
                isImporting = isImporting,

                importMessage = importMessage,

                onDismiss = {
                    showSteamDialog = false
                    gameViewModel.clearImportMessage()
                },

                onImport = { steamId ->
                    gameViewModel.importSteamLibrary(steamId)
                }
            )
        }
    }
}


// DASHBOARD

@Composable
fun Dashboard(
    games: List<Game>,
    onOpenLibrary: () -> Unit,
    onPickGame: () -> Unit,
    randomPick: String?
) {

    val backlog = games.count {
        it.status == "Backlog"
    }

    val playing = games.count {
        it.status == "Playing"
    }

    val completed = games.count {
        it.status == "Completed"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),

        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        Text(
            "Your Dashboard",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                "Total Games",
                games.size.toString(),
                Modifier.weight(1f)
            )

            StatCard(
                "Backlog",
                backlog.toString(),
                Modifier.weight(1f)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                "Playing",
                playing.toString(),
                Modifier.weight(1f)
            )

            StatCard(
                "Completed",
                completed.toString(),
                Modifier.weight(1f)
            )
        }

        val completion = if (games.isEmpty()) {
            0
        } else {
            completed * 100 / games.size
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {

            Column(Modifier.padding(16.dp)) {

                Text(
                    "Library Completion",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { completion / 100f },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "$completion% of your tracked games completed"
                )
            }
        }

        Button(
            onClick = onOpenLibrary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View My Library")
        }

        OutlinedButton(
            onClick = onPickGame,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🎲  Pick a Game for Me")
        }

        if (randomPick != null) {

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(Modifier.padding(16.dp)) {

                    Text(
                        "Your next game:",
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        randomPick,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}


// STAT CARD

@Composable
fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                label,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                value,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}


// GAME LIBRARY

@Composable
fun Library(
    games: List<Game>,
    search: String,
    onSearchChange: (String) -> Unit,
    filter: String,
    onFilterChange: (String) -> Unit,
    onCycleStatus: (Game) -> Unit,
    onEditGame: (Game) -> Unit,
    onDeleteGame: (Game) -> Unit,
    onOpenGame: (Game) -> Unit,
    onImportSteam: () -> Unit
) {

    val filteredGames = games.filter { game ->

        game.title.contains(
            search,
            ignoreCase = true
        ) && (filter == "All" || game.status == filter)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),

        verticalArrangement = Arrangement.spacedBy(10.dp),

        contentPadding = PaddingValues(bottom = 80.dp)
    ) {

        // Steam import button
        item {

            OutlinedButton(
                onClick = onImportSteam,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Import Steam Library")
            }
        }

        // Search bar
        item {

            OutlinedTextField(
                value = search,

                onValueChange = onSearchChange,

                label = {
                    Text("Search games")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true
            )
        }

        // Filter heading
        item {

            Text(
                "Filter by status",
                style = MaterialTheme.typography.titleSmall
            )
        }

        // Status filters
        item {

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),

                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                listOf(
                    "All",
                    "Backlog",
                    "Playing",
                    "Completed",
                    "Dropped"
                ).forEach { status ->

                    FilterChip(
                        selected = filter == status,

                        onClick = {
                            onFilterChange(status)
                        },

                        label = {
                            Text(status)
                        }
                    )
                }
            }
        }

        // Number of games
        item {

            Text(
                "${filteredGames.size} games",
                color = MaterialTheme.colorScheme.secondary
            )
        }

        // Empty library message
        if (filteredGames.isEmpty()) {

            item {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),

                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            if (games.isEmpty()) {
                                "Your library is empty."
                            } else {
                                "No matching games found."
                            }
                        )

                        if (games.isEmpty()) {

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Add a game or import your Steam library.",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }

        // Scrollable game cards
        items(
            items = filteredGames,
            key = { game -> game.id }
        ) { game ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenGame(game)
                    },

                shape = RoundedCornerShape(16.dp)
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),

                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        game.title,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "${game.platform}  •  ${game.hours} hours played",

                        color = MaterialTheme.colorScheme.secondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = Arrangement.SpaceBetween,

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        AssistChip(
                            onClick = {
                                onCycleStatus(game)
                            },

                            label = {
                                Text(game.status)
                            }
                        )

                        Row {

                            TextButton(
                                onClick = {
                                    onEditGame(game)
                                }
                            ) {
                                Text("Edit")
                            }

                            TextButton(
                                onClick = {
                                    onDeleteGame(game)
                                }
                            ) {

                                Text(
                                    "Delete",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// ADD GAME DIALOG

@Composable
fun AddGameDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var platform by remember {
        mutableStateOf("PC")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Add a Game")
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = title,

                    onValueChange = {
                        title = it
                    },

                    label = {
                        Text("Game title")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth()
                )

                Box {

                    OutlinedButton(
                        onClick = {
                            expanded = true
                        }
                    ) {
                        Text("Platform: $platform")
                    }

                    DropdownMenu(
                        expanded = expanded,

                        onDismissRequest = {
                            expanded = false
                        }
                    ) {

                        listOf(
                            "PC",
                            "PlayStation",
                            "Xbox",
                            "Nintendo",
                            "Other"
                        ).forEach { option ->

                            DropdownMenuItem(
                                text = {
                                    Text(option)
                                },

                                onClick = {
                                    platform = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                enabled = title.isNotBlank(),

                onClick = {
                    onAdd(title.trim(), platform)
                }
            ) {
                Text("Add")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}


// EDIT GAME DIALOG

@Composable
fun EditGameDialog(
    game: Game,
    onDismiss: () -> Unit,
    onSave: (Game) -> Unit
) {

    var title by remember(game.id) {
        mutableStateOf(game.title)
    }

    var platform by remember(game.id) {
        mutableStateOf(game.platform)
    }

    var status by remember(game.id) {
        mutableStateOf(game.status)
    }

    var hours by remember(game.id) {
        mutableStateOf(game.hours.toString())
    }

    var platformExpanded by remember {
        mutableStateOf(false)
    }

    var statusExpanded by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Edit Game")
        },

        text = {

            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                ),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = title,

                    onValueChange = {
                        title = it
                    },

                    label = {
                        Text("Game title")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hours,

                    onValueChange = {
                        hours = it
                    },

                    label = {
                        Text("Hours played")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth(),

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                // Platform dropdown
                Box {

                    OutlinedButton(
                        onClick = {
                            platformExpanded = true
                        }
                    ) {
                        Text("Platform: $platform")
                    }

                    DropdownMenu(
                        expanded = platformExpanded,

                        onDismissRequest = {
                            platformExpanded = false
                        }
                    ) {

                        listOf(
                            "PC",
                            "PlayStation",
                            "Xbox",
                            "Nintendo",
                            "Other"
                        ).forEach { option ->

                            DropdownMenuItem(
                                text = {
                                    Text(option)
                                },

                                onClick = {
                                    platform = option
                                    platformExpanded = false
                                }
                            )
                        }
                    }
                }

                // Status dropdown
                Box {

                    OutlinedButton(
                        onClick = {
                            statusExpanded = true
                        }
                    ) {
                        Text("Status: $status")
                    }

                    DropdownMenu(
                        expanded = statusExpanded,

                        onDismissRequest = {
                            statusExpanded = false
                        }
                    ) {

                        statuses.forEach { option ->

                            DropdownMenuItem(
                                text = {
                                    Text(option)
                                },

                                onClick = {
                                    status = option
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                enabled = title.isNotBlank() &&
                        (hours.toIntOrNull() ?: -1) >= 0,

                onClick = {

                    onSave(
                        game.copy(
                            title = title.trim(),
                            platform = platform,
                            status = status,
                            hours = hours.toInt()
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}


// DELETE GAME DIALOG

@Composable
fun DeleteGameDialog(
    game: Game,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Delete Game")
        },

        text = {

            Text(
                "Are you sure you want to delete " +
                        "${game.title} from your library? " +
                        "This cannot be undone."
            )
        },

        confirmButton = {

            TextButton(
                onClick = onConfirm
            ) {

                Text(
                    "Delete",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}