package com.example.zd7_v4

import com.example.zd7_v4.BookLoan

data class LoanWithDetails(
    val loan: BookLoan,
    val bookTitle: String,
    val readerName: String,
    val daysOverdue: Long,
    val currentPenalty: Int,
    val isCurrentlyBanned: Boolean
)