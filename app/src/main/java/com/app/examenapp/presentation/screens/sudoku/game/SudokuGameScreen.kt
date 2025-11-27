package com.app.examenapp.presentation.screens.sudoku.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.examenapp.presentation.screens.sudoku.SudokuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("ktlint:standard:function-naming")
@Composable
fun SudokuGameScreen(
    viewModel: SudokuViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sudoku = uiState.puzzle
    val board = uiState.currentBoard
    var showNewPuzzleDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Resolver Sudoku") },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                        )
                    }
                },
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
            if (sudoku == null || board == null) {
                Text(
                    text = "No hay puzzle cargado. Regresa a la pantalla anterior y genera uno.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            } else {
                val size = sudoku.size
                val fixedMask =
                    sudoku.puzzle.map { row ->
                        row.map { it != null }
                    }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Tablero ${size}x$size",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    SudokuBoard(
                        board = board,
                        fixed = fixedMask,
                        selectedRow = uiState.selectedRow,
                        selectedCol = uiState.selectedCol,
                        onCellClick = { r, c -> viewModel.onCellSelected(r, c) },
                    )

                    // botón de verificar
                    Button(
                        onClick = { viewModel.verifySolution() },
                        modifier = Modifier.padding(top = 16.dp),
                    ) {
                        Text("Verificar solución")
                    }

                    uiState.checkMessage?.let { msg ->
                        Spacer(modifier = Modifier.height(12.dp))

                        val isCorrect = uiState.isSolutionCorrect == true
                        Surface(
                            color =
                                if (isCorrect) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                } else {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                },
                            shape = MaterialTheme.shapes.medium,
                            tonalElevation = 1.dp,
                        ) {
                            Text(
                                text = msg,
                                modifier = Modifier.padding(12.dp),
                                color =
                                    if (isCorrect) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    },
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showNewPuzzleDialog = true },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text("Nuevo puzzle")
                    }

                    OutlinedButton(
                        onClick = { viewModel.saveCurrentGame() },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text("Guardar partida")
                    }

                    // teclado
                    NumberPad(
                        size = size,
                        onNumberClick = { n -> viewModel.onNumberInput(n) },
                        onClearClick = { viewModel.onNumberInput(null) },
                        onClearAllClick = { viewModel.resetBoard() },
                    )

                    // mensaje de resultado
                    uiState.checkMessage?.let { msg ->
                        val color =
                            if (uiState.isSolutionCorrect == true) {
                                MaterialTheme.colorScheme.primary // éxito
                            } else {
                                MaterialTheme.colorScheme.error // error / incompleto
                            }

                        Text(
                            text = msg,
                            color = color,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                        )
                    }
                }

                if (showNewPuzzleDialog) {
                    AlertDialog(
                        onDismissRequest = { showNewPuzzleDialog = false },
                        title = { Text("Nuevo puzzle") },
                        text = { Text("¿Estás seguro de descartar el Sudoku actual y generar uno nuevo?") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val size = uiState.lastSize
                                    val difficulty = uiState.lastDifficulty
                                    if (size != null && difficulty != null) {
                                        viewModel.generateSudoku(size, difficulty)
                                    }
                                    showNewPuzzleDialog = false
                                },
                            ) {
                                Text("Sí, descartar")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showNewPuzzleDialog = false },
                            ) {
                                Text("Cancelar")
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SudokuBoard(
    board: List<List<Int?>>,
    fixed: List<List<Boolean>>,
    selectedRow: Int?,
    selectedCol: Int?,
    onCellClick: (Int, Int) -> Unit,
) {
    val size = board.size
    val subgridSize = if (size == 4) 2 else 3
    val cellSize: Dp = if (size <= 4) 72.dp else 40.dp

    Column(
        modifier =
            Modifier
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                ).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        board.forEachIndexed { rowIndex, row ->
            Row(
                horizontalArrangement = Arrangement.Center,
            ) {
                row.forEachIndexed { colIndex, value ->
                    val isFixed = fixed[rowIndex][colIndex]
                    val isSelected = selectedRow == rowIndex && selectedCol == colIndex

                    SudokuCell(
                        value = value,
                        size = cellSize,
                        isFixed = isFixed,
                        isSelected = isSelected,
                        addRightSpacing = (colIndex + 1) % subgridSize == 0 && colIndex != size - 1,
                        addBottomSpacing = (rowIndex + 1) % subgridSize == 0 && rowIndex != size - 1,
                        onClick = {
                            if (!isFixed) {
                                onCellClick(rowIndex, colIndex)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SudokuCell(
    value: Int?,
    size: Dp,
    isFixed: Boolean,
    isSelected: Boolean,
    addRightSpacing: Boolean,
    addBottomSpacing: Boolean,
    onClick: () -> Unit,
) {
    var modifier =
        Modifier
            .size(size)
            .padding(
                end = if (addRightSpacing) 4.dp else 1.dp,
                bottom = if (addBottomSpacing) 4.dp else 1.dp,
                start = 1.dp,
                top = 1.dp,
            ).border(
                width = 1.dp,
                color =
                    if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                shape = MaterialTheme.shapes.small,
            ).background(
                color =
                    when {
                        isSelected -> {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        }

                        isFixed -> {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        }

                        else -> {
                            MaterialTheme.colorScheme.background
                        }
                    },
                shape = MaterialTheme.shapes.small,
            )

    if (!isFixed) {
        modifier = modifier.clickable { onClick() }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        if (value != null) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun NumberPad(
    size: Int,
    onNumberClick: (Int) -> Unit,
    onClearClick: () -> Unit,
    onClearAllClick: () -> Unit = {},
) {
    val numbers = (1..size).toList()
    val maxPerRow = if (size <= 6) size else (size + 1) / 2
    val rows = numbers.chunked(maxPerRow)

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEach { rowNumbers ->
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                rowNumbers.forEach { n ->
                    FilledTonalButton(
                        onClick = { onNumberClick(n) },
                        modifier = Modifier.padding(horizontal = 4.dp),
                    ) {
                        Text(n.toString())
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(top = 8.dp),
        ) {
            FilledTonalButton(
                onClick = onClearClick,
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text("Borrar")
            }

            FilledTonalButton(
                onClick = onClearAllClick,
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text("Borrar todo")
            }
        }
    }
}
