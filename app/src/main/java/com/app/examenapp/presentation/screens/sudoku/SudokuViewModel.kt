package com.app.examenapp.presentation.screens.sudoku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.examenapp.domain.common.Result
import com.app.examenapp.domain.usecase.GenerateSudokuUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SudokuViewModel
    @Inject
    constructor(
        private val generateSudokuUseCase: GenerateSudokuUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SudokuUiState())
        val uiState: StateFlow<SudokuUiState> = _uiState.asStateFlow()

        fun generateSudoku(
            size: Int,
            difficulty: String,
        ) {
            viewModelScope.launch {
                generateSudokuUseCase(size, difficulty).collect { result ->
                    _uiState.update { state ->
                        when (result) {
                            is Result.Loading -> {
                                state.copy(
                                    isLoading = true,
                                    error = null,
                                )
                            }

                            is Result.Success -> {
                                val sudoku = result.data
                                state.copy(
                                    puzzle = sudoku,
                                    currentBoard = sudoku.puzzle,
                                    isLoading = false,
                                    error = null,
                                    selectedRow = null,
                                    selectedCol = null,
                                    checkMessage = null,
                                    isSolutionCorrect = null,
                                    lastSize = size,
                                    lastDifficulty = difficulty,
                                )
                            }

                            is Result.Error -> {
                                state.copy(
                                    error = result.exception.message,
                                    isLoading = false,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Seleccionar celda
        fun onCellSelected(
            row: Int,
            col: Int,
        ) {
            _uiState.update { state ->
                state.copy(
                    selectedRow = row,
                    selectedCol = col,
                )
            }
        }

        // Escribir y borrar numero
        fun onNumberInput(number: Int?) {
            val current = _uiState.value
            val sudoku = current.puzzle ?: return
            val row = current.selectedRow ?: return
            val col = current.selectedCol ?: return

            // si es una pista de inicio, no se puede editar
            if (sudoku.puzzle[row][col] != null) return

            val currentBoard = current.currentBoard ?: sudoku.puzzle

            val newBoard =
                currentBoard.mapIndexed { r, rowList ->
                    rowList.mapIndexed { c, value ->
                        if (r == row && c == col) number else value
                    }
                }

            _uiState.update { state ->
                state.copy(
                    currentBoard = newBoard,
                    checkMessage = null,
                    isSolutionCorrect = null,
                )
            }
        }

        fun verifySolution() {
            val state = _uiState.value
            val sudoku = state.puzzle ?: return
            val board = state.currentBoard ?: return

            // Si hay celdas vacías
            val hasEmpty = board.any { row -> row.any { it == null } }

            val message: String
            val isCorrect: Boolean

            if (hasEmpty) {
                message = "Aún hay celdas vacías. Completa el tablero antes de verificar."
                isCorrect = false
            } else {
                // Comparar solución con api
                val matches =
                    board.indices.all { r ->
                        board[r].indices.all { c ->
                            board[r][c] == sudoku.solution[r][c]
                        }
                    }

                if (matches) {
                    message = "¡Felicidades! La solución es correcta!"
                    isCorrect = true
                } else {
                    message = "Hay uno o más números incorrectos. Revisa tu solución e intenta de nuevo."
                    isCorrect = false
                }
            }

            _uiState.update {
                it.copy(
                    checkMessage = message,
                    isSolutionCorrect = isCorrect,
                )
            }
        }

        fun resetBoard() {
            val sudoku = _uiState.value.puzzle ?: return

            _uiState.update { state ->
                state.copy(
                    currentBoard = sudoku.puzzle,
                    selectedRow = null,
                    selectedCol = null,
                    checkMessage = null,
                    isSolutionCorrect = null,
                )
            }
        }
    }
