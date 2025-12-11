package com.example.zd7_v4

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "book_loans")
data class BookLoan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: Int,
    val readerId: Int,
    val issueDate: Long,
    val dueDate: Long,
    var returnDate: Long? = null,
    var isReturned: Boolean = false
)

