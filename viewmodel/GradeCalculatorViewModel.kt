package com.example.studentgrade8909157.viewmodel


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel


data class GradeResult(
    val name: String,
    val average: Double,
    val grade: String,
)


class GradeCalculatorViewModel : ViewModel() {
    var name by mutableStateOf("")
        private set
    var mark1 by mutableStateOf("")
        private set
    var mark2 by mutableStateOf("")
        private set
    var mark3 by mutableStateOf("")
        private set


    var result by mutableStateOf<GradeResult?>(null)
        private set


    fun onNameChange(value: String) { name = value }
    fun onMark1Change(value: String) { mark1 = value }
    fun onMark2Change(value: String) { mark2 = value }
    fun onMark3Change(value: String) { mark3 = value }


    fun calculateGrade(): Boolean {
        if (name.isBlank() || mark1.isBlank() || mark2.isBlank() || mark3.isBlank()) return false
        val m1 = mark1.toDoubleOrNull()
        val m2 = mark2.toDoubleOrNull()
        val m3 = mark3.toDoubleOrNull()
        if (m1 == null || m2 == null || m3 == null) return false
        if (m1 !in 0.0..100.0 || m2 !in 0.0..100.0 || m3 !in 0.0..100.0) return false


        val avg = (m1 + m2 + m3) / 3.0
        val grade = when {
            avg >= 90 -> "A"
            avg >= 80 -> "B"
            avg >= 70 -> "C"
            else -> "D"
        }
        result = GradeResult(name.trim(), avg, grade)
        return true
    }


    fun reset() {
        name = ""
        mark1 = ""
        mark2 = ""
        mark3 = ""
        result = null
    }
}