package com.app.examenapp.domain.usecase

import com.app.examenapp.domain.common.Result
import com.app.examenapp.domain.model.Sudoku
import com.app.examenapp.domain.repository.SudokuRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GenerateSudokuUseCase
    @Inject
    constructor(
        private val repository: SudokuRepository,
    ) {
        operator fun invoke(
            size: Int,
            difficulty: String,
        ): Flow<Result<Sudoku>> =
            flow {
                try {
                    emit(Result.Loading)
                    val puzzle = repository.generateSudoku(size, difficulty)
                    emit(Result.Success(puzzle))
                } catch (e: Exception) {
                    emit(Result.Error(e))
                }
            }
    }
