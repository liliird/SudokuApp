package com.app.examenapp.presentation.screens.sudoku

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.examenapp.domain.common.Result
import com.app.examenapp.domain.model.Sudoku
import com.app.examenapp.domain.usecase.GenerateSudokuUseCase
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
        @ApplicationContext private val context: Context,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SudokuUiState())
        val uiState: StateFlow<SudokuUiState> = _uiState.asStateFlow()

        private val prefs = context.getSharedPreferences("sudoku_prefs", Context.MODE_PRIVATE)
        private val gson = Gson()
        private val SAVED_GAME_KEY = "saved_game"

        init {
            checkForSavedGame()
        }

        private fun checkForSavedGame() {
            val exists = prefs.contains(SAVED_GAME_KEY)
            _uiState.update { it.copy(hasSavedGame = exists) }
        }

        fun generateSudoku(
            size: Int,
            difficulty: String,
        ) {
            // Marcar cargando antes de llamar al use case
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    lastSize = size,
                    lastDifficulty = difficulty,
                    checkMessage = null,
                    isSolutionCorrect = null,
                )
            }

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
                                    error =
                                        result.exception.message
                                            ?: "Ocurrió un error al generar el puzzle.",
                                    isLoading = false,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reintentar en home
        fun retryLastGeneration() {
            val size = _uiState.value.lastSize
            val difficulty = _uiState.value.lastDifficulty
            if (size != null && difficulty != null) {
                generateSudoku(size, difficulty)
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
                    // opcional: si cambias de celda, limpiamos mensajes de verificación
                    // para que el usuario sienta que "sigue jugando"
                    checkMessage = null,
                    isSolutionCorrect = null,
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
                    message =
                        "Hay uno o más números incorrectos. Revisa tu solución e intenta de nuevo."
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

        fun saveCurrentGame() {
            val state = _uiState.value
            val sudoku = state.puzzle ?: return
            val board = state.currentBoard ?: return

            val size = state.lastSize ?: sudoku.size
            val difficulty = state.lastDifficulty ?: "easy"

            val gameState =
                SudokuGameState(
                    puzzle = sudoku.puzzle,
                    solution = sudoku.solution,
                    currentBoard = board,
                    size = size,
                    difficulty = difficulty,
                )

            val json = gson.toJson(gameState)
            prefs.edit().putString(SAVED_GAME_KEY, json).apply()

            _uiState.update { it.copy(hasSavedGame = true) }
        }

        fun loadSavedGame() {
            val json = prefs.getString(SAVED_GAME_KEY, null) ?: return

            try {
                val saved = gson.fromJson(json, SudokuGameState::class.java)

                val sudoku =
                    Sudoku(
                        size = saved.size,
                        puzzle = saved.puzzle,
                        solution = saved.solution,
                    )

                _uiState.update {
                    it.copy(
                        puzzle = sudoku,
                        currentBoard = saved.currentBoard,
                        isLoading = false,
                        error = null,
                        selectedRow = null,
                        selectedCol = null,
                        checkMessage = null,
                        isSolutionCorrect = null,
                        lastSize = saved.size,
                        lastDifficulty = saved.difficulty,
                        hasSavedGame = true,
                    )
                }
            } catch (e: Exception) {
                // si algo sale mal, limpiamos el guardado corrupto
                prefs.edit().remove(SAVED_GAME_KEY).apply()
                _uiState.update { it.copy(hasSavedGame = false) }
            }
        }
    }
