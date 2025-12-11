package com.example.zd7_v4

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sections")
data class Section(
    @PrimaryKey val id: Int = 0,
    val name: String
)