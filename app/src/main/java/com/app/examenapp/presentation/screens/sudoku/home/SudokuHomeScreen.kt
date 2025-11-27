package com.app.examenapp.presentation.screens.sudoku.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.examenapp.presentation.screens.sudoku.SudokuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("ktlint:standard:function-naming")
@Composable
fun SudokuHomeScreen(
    onStartGame: () -> Unit,
    viewModel: SudokuViewModel,
) {
    var selectedSize by remember { mutableIntStateOf(9) }
    var selectedDifficulty by remember { mutableStateOf("easy") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sudoku") },
            )
        },
    ) { padding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // --- Tarjeta principal de configuración ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "Configura tu partida",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(16.dp))

                        // Tamaño del tablero
                        Text(
                            text = "Elige el tamaño del tablero",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // 4x4
                            val size4Selected = selectedSize == 4
                            if (size4Selected) {
                                FilledTonalButton(
                                    onClick = { selectedSize = 4 },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("4x4")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedSize = 4 },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("4x4")
                                }
                            }

                            // 9x9
                            val size9Selected = selectedSize == 9
                            if (size9Selected) {
                                FilledTonalButton(
                                    onClick = { selectedSize = 9 },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("9x9")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedSize = 9 },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("9x9")
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        // Dificultad (botones en lugar de tabs)
                        Text(
                            text = "Elige la dificultad",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(8.dp))

                        val difficulties = listOf("easy", "medium", "hard")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            difficulties.forEach { diff ->
                                val isSelected = selectedDifficulty == diff
                                val label = diff.replaceFirstChar { it.uppercase() }

                                if (isSelected) {
                                    FilledTonalButton(
                                        onClick = { selectedDifficulty = diff },
                                        enabled = !uiState.isLoading,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(label)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { selectedDifficulty = diff },
                                        enabled = !uiState.isLoading,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(label)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        // Botón principal: generar puzzle
                        Button(
                            onClick = {
                                viewModel.generateSudoku(
                                    size = selectedSize,
                                    difficulty = selectedDifficulty,
                                )
                                onStartGame()
                            },
                            enabled = !uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Comenzar nueva partida")
                        }

                        // Botón secundario: continuar guardada
                        if (uiState.hasSavedGame) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.loadSavedGame()
                                    onStartGame()
                                },
                                enabled = !uiState.isLoading,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                            ) {
                                Text("Continuar partida guardada")
                            }
                        }
                    }
                }

                // --- Estados debajo de la tarjeta ---

                if (uiState.isLoading) {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Cargando puzzle...",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                uiState.error?.let { error ->
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.retryLastGeneration() },
                                enabled = !uiState.isLoading,
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            }
        }
    }
}
