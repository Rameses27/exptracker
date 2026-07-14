package com.aro.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row in the database = one expense the user logged.
 * Room turns this class into a SQLite table automatically.
 */
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val note: String,
    val dateMillis: Long
)
