package com.example.sportshop.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "invoices",
    indices = [Index("productId"), Index("createdAt")]
)
data class Invoice(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productId: Int,
    val productName: String,
    val customerName: String,
    val quantity: Int,
    val unitPrice: Double,
    val total: Double,
    val createdAt: Long
)