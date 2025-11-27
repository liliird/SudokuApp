package com.app.examenapp.data.repository

import com.app.examenapp.data.remote.api.SudokuApi
import com.app.examenapp.data.remote.dto.SudokuDto
import com.app.examenapp.domain.model.Sudoku
import com.app.examenapp.domain.repository.SudokuRepository
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class SudokuRepositoryImpl
    @Inject
    constructor(
        private val api: SudokuApi,
    ) : SudokuRepository {
        override suspend fun generateSudoku(
            size: Int,
            difficulty: String,
        ): Sudoku {
            // Tamaño 4/9 al formato de api
            val (width, height) =
                when (size) {
                    4 -> 2 to 2
                    9 -> 3 to 3
                    else -> 3 to 3
                }

            val dto: SudokuDto =
                api.generateSudoku(
                    width = width,
                    height = height,
                    difficulty = difficulty,
                )

            return Sudoku(
                puzzle = dto.puzzle,
                solution = dto.solution,
                size = dto.puzzle.size,
            )
        }
    }
