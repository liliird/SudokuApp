package com.app.examenapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SudokuSolveDto(
    @SerializedName("status") val status: String,
    @SerializedName("solution") val solution: List<List<Int>>,
)
