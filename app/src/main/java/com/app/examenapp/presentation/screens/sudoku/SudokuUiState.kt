package com.app.examenapp.presentation.screens.sudoku

import com.app.examenapp.domain.model.Sudoku

data class SudokuUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val puzzle: Sudoku? = null,
    val currentBoard: List<List<Int?>>? = null,
    val selectedRow: Int? = null,
    val selectedCol: Int? = null,
    val checkMessage: String? = null,
    val isSolutionCorrect: Boolean? = null,
    val lastSize: Int? = null,
    val lastDifficulty: String? = null,
    val hasSavedGame: Boolean = false,
)
