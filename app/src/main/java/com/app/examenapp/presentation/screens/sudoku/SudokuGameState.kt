package com.app.examenapp.presentation.screens.sudoku

import kotlinx.serialization.Serializable

@Serializable
data class SudokuGameState(
    val puzzle: List<List<Int?>>,
    val solution: List<List<Int>>,
    val currentBoard: List<List<Int?>>,
    val size: Int,
    val difficulty: String,
)
