package com.abhinav.points.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssistantPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.abhinav.points.Player
import com.abhinav.points.PlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerListScreen(
    viewModel: PlayerViewModel,
    navController: NavController
) {
    // Use collectAsState to collect the Flow as State
    val players by viewModel.allPlayers.collectAsState()
    val targetPoints by viewModel.targetPoints.collectAsState()

    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var showResetPointsDialog by remember { mutableStateOf(false) }
    var showPointsLimitDialog by remember { mutableStateOf(false) }
    var tempTargetPoints by remember { mutableStateOf(targetPoints.toString()) } // Temporary input


    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Player Points") },

            actions = {
                    // Delete all button - only show if there are players
                    if (players.isNotEmpty()) {
                       Row {
                           IconButton(
                               onClick = {
                                   showPointsLimitDialog = true
                               }
                           ) {
                               Icon(
                                   Icons.Default.AssistantPhoto,
                                   contentDescription = "Reset All Points"
                               )
                           }
                           IconButton(
                               onClick = {
                                   showResetPointsDialog = true
                               }
                           ) {
                               Icon(
                                   Icons.Default.Refresh,
                                   contentDescription = "Reset All Points"
                               )
                           }

                           IconButton(
                               onClick = { showDeleteAllDialog = true }
                           ) {
                               Icon(
                                   imageVector = Icons.Default.Delete,
                                   contentDescription = "Delete All Players"
                               )
                           }
                       }
                    }
                })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("addPlayer") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Player")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (players.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No players yet. Add some using the + button!")
                }
            } else {
                LazyColumn {
                    items(players.size) { index ->
                        val currentPlayer = players[index]
                        PlayerCard(
                            player = currentPlayer,
                            onUpdatePoints = { newPoints ->
                                val validatedPoints = maxOf(0, newPoints)

                                val updatedPlayer = currentPlayer.copy(points = newPoints)
                                viewModel.updatePlayer(updatedPlayer)
                                if (viewModel.checkForWinner(currentPlayer, validatedPoints)) {
                                    navController.navigate("winnerScreen/${currentPlayer.id}")
                                }
                            },
                            onDelete = {
                                viewModel.deletePlayer(currentPlayer.id)
                            },
                            navController = navController, // Pass navController
                            viewModel = viewModel // Pass viewModel
                        )
                    }
                }
            }
        }
        if (showPointsLimitDialog){
            AlertDialog(
                onDismissRequest = {showPointsLimitDialog = false
                    tempTargetPoints = targetPoints.toString()},
                title = {Text("Set limit for points")},
                text = {Column {
                    Text("Points needed to win:")
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = tempTargetPoints,
                        onValueChange = { tempTargetPoints = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }},
                confirmButton = {
                    Button(
                        onClick = {
                            tempTargetPoints.toIntOrNull()?.let { newTarget ->
                                if(newTarget>0) {
                                    viewModel.setTargetPoints(newTarget)
                                    showPointsLimitDialog = false
                                    players.forEach { player ->
                                        if (viewModel.checkForWinner(player)) {
                                            navController.navigate("winnerScreen/${player.id}")
                                        }
                                    }
                                }

                            }
                        }
                    ) {
                        Text("Set Target")
                        }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            showPointsLimitDialog = false
                            tempTargetPoints = targetPoints.toString()
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
        if (showResetPointsDialog){
            AlertDialog(
                onDismissRequest = {
                    showResetPointsDialog = false
                },
                title = {
                    Text("Reset All Points")
                },
                text = {
                    Text("Are you sure you want to reset all points?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetAllPoints()
                            showResetPointsDialog = false
                        }
                    ){
                        Text("Reset All")
                    }
                },
                dismissButton = {
                    Button(onClick = {
                        showResetPointsDialog = false
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }


        if (showDeleteAllDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteAllDialog = false },
                title = { Text("Delete All Players") },
                text = { Text("Are you sure you want to delete all players? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteAllPlayers()
                            showDeleteAllDialog = false
                        }
                    ) {
                        Text("Delete All")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showDeleteAllDialog = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}


@Composable
fun PlayerCard(
    player: Player,
    onUpdatePoints: (Int) -> Unit,
    onDelete: () -> Unit,
    navController: NavController, // Add this parameter
    viewModel: PlayerViewModel // Add this parameter to check for winners
) {
//    var points by remember { mutableStateOf(player.points.toString()) }
    var showIncrementDialog by remember { mutableStateOf(false) }
    var incrementValue by remember { mutableStateOf("") }


    var showDecrementDialog by remember { mutableStateOf(false) }
    var decrementValue by remember { mutableStateOf("") }

    val targetPoints by viewModel.targetPoints.collectAsState()
    val progress = player.points.toFloat() / targetPoints.toFloat()
    val isCloseToWin = progress > 0.7f // 70% of target

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("points")
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "${player.points}")


//                TextField(
//                    value = points,
//                    onValueChange = {
//                        points = it
//                        it.toIntOrNull()?.let { pointsValue ->
//                            onUpdatePoints(pointsValue)
//                        }
//                    },
//                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
//                    label = { Text("Points") },
//                    modifier = Modifier.width(120.dp),
//
//             )
            }

            IconButton(onClick = {
                showIncrementDialog = true
            }, Modifier.size(48.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add points")
            }

            IconButton(onClick = {showDecrementDialog = true},Modifier.size(48.dp)) {
                Icon(Icons.Default.Remove, contentDescription = "Delete Player", Modifier.size(24.dp))
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Player", Modifier.size(24.dp))
            }
        }
    }

    if(showIncrementDialog){
        AlertDialog(
            onDismissRequest = {
                showIncrementDialog = false
                incrementValue = ""
            },
            title = {
                Text("Add Points")
            },
            text = {
                TextField(
                    value = incrementValue,
                    onValueChange = {
                        incrementValue = it
                    },
                    label = {
                        Text("Enter points to add")
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        incrementValue.toIntOrNull()?.let { values ->
                           if(values>0) {val newPoints = player.points + values
                            onUpdatePoints(newPoints)
                               if (viewModel.checkForWinner(player,newPoints = newPoints )) {
                                   navController.navigate("winnerScreen/${player.id}")
                               }}

                        }
                        showIncrementDialog = false
                        incrementValue = ""
                    }

                )
                {Text("Add")}

            },
            dismissButton = {
                Button(onClick = {
                    showIncrementDialog = false
                    incrementValue = ""
                }) {Text("Cancel") }
            }
        )
    }


    if (showDecrementDialog){
        AlertDialog(onDismissRequest = {
            showDecrementDialog = false
            decrementValue = ""
        },
            title = {
                Text(text = "Remove points")
            },
            text = {
                TextField(value = decrementValue,
                    onValueChange = {
                        decrementValue = it
                    },
                    label = {
                        Text("Enter points to remove")
                    })
            },
            confirmButton = {
                Button(onClick = {
                    decrementValue.toIntOrNull()?.let { values ->
                        if(values > 0 ){
                            var newPoints = player.points - values
                            newPoints = maxOf(0,newPoints)
                            onUpdatePoints(newPoints)
                            if (viewModel.checkForWinner(player, newPoints)) {
                                navController.navigate("winnerScreen/${player.id}")
                            }
                        }
                        showDecrementDialog = false
                        decrementValue=""
                    }
                }) {
                    Text("Remove")
                }
            },
            dismissButton = {
                Button(onClick = {
                    showDecrementDialog = false
                    decrementValue =""
                }) {
                    Text("Cancel")
                }
            }
            )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlayerScreen(
    viewModel: PlayerViewModel,
    navController: NavController
) {
    var name by remember { mutableStateOf("") }
    var points by remember { mutableStateOf("0") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Player") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Show error message if any
            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            TextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMessage = null // Clear error when user types
                },
                label = { Text("Player Name") },
                modifier = Modifier.fillMaxWidth(),
                isError = errorMessage != null
            )

            TextField(
                value = points,
                onValueChange = {
                    points = it
                    errorMessage = null // Clear error when user types
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text("Initial Points") },
                modifier = Modifier.fillMaxWidth(),
                isError = errorMessage != null
            )

            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Please enter a player name"
                        return@Button
                    }

                    val pointsValue = points.toIntOrNull()
                    if (pointsValue == null) {
                        errorMessage = "Please enter valid points"
                        return@Button
                    }

                    // Add player and navigate back
                    viewModel.addPlayer(name = name, points = pointsValue)
                    navController.popBackStack()
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Add Player")
            }
        }
    }
}

