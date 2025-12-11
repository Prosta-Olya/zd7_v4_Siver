package com.example.zd7_v4

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "readers")
data class Reader(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val email: String
)