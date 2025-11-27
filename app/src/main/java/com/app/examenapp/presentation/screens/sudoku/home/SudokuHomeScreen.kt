package com.app.examenapp.presentation.screens.sudoku.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
        ) {
            Text("1. Elige el tamaño del tablero")
            Spacer(Modifier.height(8.dp))

            Row {
                OutlinedButton(
                    onClick = { selectedSize = 4 },
                    enabled = !uiState.isLoading,
                ) {
                    Text(if (selectedSize == 4) "✔ 4x4" else "4x4")
                }
                Spacer(Modifier.height(0.dp).weight(1f, false))
                OutlinedButton(
                    onClick = { selectedSize = 9 },
                    enabled = !uiState.isLoading,
                ) {
                    Text(if (selectedSize == 9) "✔ 9x9" else "9x9")
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("2. Elige la dificultad")
            Spacer(Modifier.height(8.dp))

            val difficultyTabs = listOf("easy", "medium", "hard")
            val selectedIndex = difficultyTabs.indexOf(selectedDifficulty).coerceAtLeast(0)

            TabRow(selectedTabIndex = selectedIndex) {
                difficultyTabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedIndex == index,
                        onClick = { selectedDifficulty = label },
                        text = { Text(label.replaceFirstChar { it.uppercase() }) },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = {
                    viewModel.generateSudoku(
                        size = selectedSize,
                        difficulty = selectedDifficulty,
                    )
                    // cuando termine de cargar, navegamos a la pantalla de juego
                    onStartGame()
                },
                enabled = !uiState.isLoading,
            ) {
                Text("Generar puzzle")
            }

            if (uiState.hasSavedGame) {
                OutlinedButton(
                    onClick = {
                        viewModel.loadSavedGame()
                        onStartGame()
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier.padding(top = 8.dp),
                ) {
                    Text("Continuar partida guardada")
                }
            }

            if (uiState.isLoading) {
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator()
            }

            uiState.error?.let { error ->
                Spacer(Modifier.height(16.dp))
                Text("Ocurrió un error: $error")
            }
        }
    }
}
