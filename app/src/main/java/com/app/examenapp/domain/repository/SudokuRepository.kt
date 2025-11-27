package com.app.examenapp.domain.repository

import com.app.examenapp.domain.model.Sudoku

interface SudokuRepository {
    suspend fun generateSudoku(
        size: Int,
        difficulty: String,
    ): Sudoku
}
