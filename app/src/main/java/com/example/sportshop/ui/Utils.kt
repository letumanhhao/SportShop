package com.example.sportshop.ui

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val CATEGORIES = listOf("Giày", "Áo", "Quần", "Bóng", "Dụng cụ", "Phụ kiện")

private val moneyFormat: NumberFormat =
    NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))

private val dateFormat =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

fun formatMoney(value: Double): String = moneyFormat.format(value) + " ₫"

fun formatDate(millis: Long): String = dateFormat.format(Date(millis))

// 1 -> "HD001", 25 -> "HD025"
fun invoiceCode(id: Int): String = "HD" + id.toString().padStart(3, '0')