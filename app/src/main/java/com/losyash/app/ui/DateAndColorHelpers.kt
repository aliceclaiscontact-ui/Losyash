package com.losyash.app.ui

import androidx.compose.ui.graphics.Color
import com.losyash.app.data.MoneyOperationEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDate(createdAt: Long): String = SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date(createdAt))

fun formatDateTime(createdAt: Long): String = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("ru")).format(Date(createdAt))

fun isCurrentMonth(createdAt: Long): Boolean {
    val now = Calendar.getInstance()
    val date = Calendar.getInstance().apply { timeInMillis = createdAt }
    return now.get(Calendar.YEAR) == date.get(Calendar.YEAR) && now.get(Calendar.MONTH) == date.get(Calendar.MONTH)
}

fun startOfMonthMillis(): Long = Calendar.getInstance().apply {
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun dayKey(createdAt: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(createdAt))

fun dayLabel(createdAt: Long): String {
    val date = Calendar.getInstance().apply { timeInMillis = createdAt }
    val today = Calendar.getInstance()
    if (date.get(Calendar.YEAR) == today.get(Calendar.YEAR) && date.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)) return "Сегодня"
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (date.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) && date.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR)) return "Вчера"
    return SimpleDateFormat("d MMMM", Locale("ru")).format(Date(createdAt))
}

fun colorFromHex(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrElse { fallback }
