package com.example.zd7_v4

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val authorId: Int,
    val sectionId: Int,
    val isElectronic: Boolean = false,
    val coverUrl: String? = null
)