package com.app.examenapp.domain.model

data class Sudoku(
    val size: Int,
    val puzzle: List<List<Int?>>,
    val solution: List<List<Int>>,
)
