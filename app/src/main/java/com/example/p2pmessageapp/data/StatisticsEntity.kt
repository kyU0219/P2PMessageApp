package com.example.p2pmessageapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "statistics")
data class StatisticsEntity(
    @PrimaryKey val id: Int = 0,
    val encounter_count: Int = 0
)