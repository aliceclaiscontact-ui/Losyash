package com.losyash.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.losyash.app.data.GoalEntity
import com.losyash.app.data.RepositorySnapshot
import com.losyash.app.ui.theme.LosyashColors

@Composable
fun GoalFormSheet(
    existing: GoalEntity? = null,
    colors: LosyashColors,
    currency: String,
    onCancel: () -> Unit,
    onSave: (name: String, emoji: String, color: String, targetKopecks: Long, photoBase64: String?) -> Unit,
    initialPhotoBase64: String? = null,
    onPickPhoto: () -> Unit = {}
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var emoji by remember(existing?.id) { mutableStateOf(existing?.emoji?.let { key -> when(key) { "🎯"->"target"; "📱"->"phone"; "💻"->"laptop"; "✈️"->"plane"; "👟"->"shoe"; "🎧"->"headphones"; "🏠"->"home"; "🚗"->"car"; "🎮"->"gamepad"; "🎁"->"gift"; "📷"->"camera"; "🐷"->"pig"; else->key } } ?: "target") }
    var photoBase64 by remember(existing?.id) { mutableStateOf(initialPhotoBase64) }
    LaunchedEffect(initialPhotoBase64) { photoBase64 = initialPhotoBase64 }
    var expandedIcons by remember { mutableStateOf(false) }
    var colorHex by remember(existing?.id) { mutableStateOf(existing?.colorHex ?: "#007AFF") }
    var target by remember(existing?.id) {
        mutableStateOf(existing?.targetKopecks?.let { java.math.BigDecimal.valueOf(it, 2).stripTrailingZeros().toPlainString() }.orEmpty())
    }
    val colorsList = listOf("#007AFF", "#34C759", "#FF9500", "#AF52DE", "#FF2D55", "#30B0C7")
    val emojis = listOf("target", "phone", "plane", "shoe", "laptop", "headphones", "home", "car", "gamepad", "gift", "camera", "pig", "book", "bike", "heart", "star", "watch", "briefcase", "music", "coffee", "dumbbell", "key", "monitor", "tablet")

    Column(
        Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(if (existing == null) "Новая копилка" else "Редактировать копилку", color = colors.text, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Caption("Название", colors)
            IosTextField(name, { name = it }, "Например, новый телефон", colors)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Caption("Иконка", colors)
            emojis.take(if (expandedIcons) emojis.size else 7).chunked(6).forEach { line ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    line.forEach { option -> IconChoice(option, emoji == option, colors) { emoji = option } }
                    if (!expandedIcons && line.lastOrNull() == emojis[6]) {
                        Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(colors.secondaryCard).noRippleClickable { expandedIcons = true }, contentAlignment = Alignment.Center) {
                            LosyashGlyph("plus", colors.blue, Modifier.size(22.dp))
                        }
                    }
                }
            }
            if (expandedIcons) Text("Свернуть", color = colors.blue, fontSize = 14.sp, modifier = Modifier.noRippleClickable { expandedIcons = false })
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Caption("Изображение", colors)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (photoBase64 != null) GoalPhoto(photoBase64!!, Modifier.size(64.dp))
                SecondaryButton(if (photoBase64 == null) "Добавить фото" else "Изменить фото", colors, modifier = Modifier.weight(1f), onClick = onPickPhoto)
                if (photoBase64 != null) Text("Удалить", color = colors.red, modifier = Modifier.noRippleClickable { photoBase64 = null })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Caption("Цвет", colors)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                colorsList.forEach { hex ->
                    val accent = colorFromHex(hex, colors.blue)
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .background(accent)
                            .then(if (colorHex == hex) Modifier.border(3.dp, colors.text.copy(alpha = 0.6f), CircleShape) else Modifier)
                            .noRippleClickable { colorHex = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorHex == hex) LosyashGlyph("check", Color.White, Modifier.size(18.dp))
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Caption("Целевая сумма · $currency", colors)
            IosTextField(target, { target = it.filter { char -> char.isDigit() || char == '.' || char == ',' } }, "Например, 40 000", colors, keyboardType = KeyboardType.Decimal)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton("Отмена", colors, modifier = Modifier.weight(1f), onClick = onCancel)
            PrimaryButton(if (existing == null) "Создать" else "Сохранить", colors, modifier = Modifier.weight(1f), enabled = name.isNotBlank() && (parseRublesToKopecks(target) ?: 0L) > 0L) {
                val amount = parseRublesToKopecks(target) ?: return@PrimaryButton
                onSave(name, emoji, colorHex, amount, photoBase64)
            }
        }
    }
}

@Composable
private fun IconChoice(emoji: String, selected: Boolean, colors: LosyashColors, onClick: () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.blue.copy(alpha = 0.13f) else colors.secondaryCard)
            .then(if (selected) Modifier.border(1.5.dp, colors.blue, RoundedCornerShape(12.dp)) else Modifier)
            .noRippleClickable(onClick),
        contentAlignment = Alignment.Center
    ) { LosyashGlyph(emoji, if (selected) colors.blue else colors.secondaryText, Modifier.size(23.dp)) }
}

@Composable
fun MoneySheet(
    kind: MoneySheetKind,
    snapshot: RepositorySnapshot,
    currency: String,
    colors: LosyashColors,
    onCancel: () -> Unit,
    onSubmit: (amountKopecks: Long, note: String, returnToFree: Boolean, destinationId: Long?) -> Unit
) {
    var digits by remember(kind) { mutableStateOf("") }
    var note by remember(kind) { mutableStateOf("") }
    var returnToFree by remember(kind) { mutableStateOf(true) }
    var destinationId by remember(kind) { mutableStateOf(snapshot.goals.firstOrNull { it.id != (kind as? MoneySheetKind.GoalTransfer)?.goalId }?.id) }
    val amount = parseRublesToKopecks(digits) ?: 0L
    val targetGoal = when (kind) {
        is MoneySheetKind.GoalDeposit -> snapshot.goals.firstOrNull { it.id == kind.goalId }
        is MoneySheetKind.GoalWithdraw -> snapshot.goals.firstOrNull { it.id == kind.goalId }
        is MoneySheetKind.GoalTransfer -> snapshot.goals.firstOrNull { it.id == kind.goalId }
        else -> null
    }
    val title = when (kind) {
        MoneySheetKind.BalanceDeposit -> "Пополнение баланса"
        MoneySheetKind.BalanceExpense -> "Списание с баланса"
        is MoneySheetKind.GoalDeposit -> "Пополнить копилку"
        is MoneySheetKind.GoalWithdraw -> "Списать из копилки"
        is MoneySheetKind.GoalTransfer -> "Переместить деньги"
    }
    val maximum = when (kind) {
        MoneySheetKind.BalanceDeposit -> null
        MoneySheetKind.BalanceExpense, is MoneySheetKind.GoalDeposit -> snapshot.freeKopecks
        is MoneySheetKind.GoalWithdraw -> targetGoal?.savedKopecks ?: 0L
        is MoneySheetKind.GoalTransfer -> targetGoal?.savedKopecks ?: 0L
    }
    val submitEnabled = amount > 0L && when (kind) {
        MoneySheetKind.BalanceDeposit -> true
        else -> amount <= (maximum ?: 0L) && (kind !is MoneySheetKind.GoalTransfer || destinationId != null)
    }

    Column(
        Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            LosyashGlyph("close", colors.secondaryText, Modifier.size(22.dp).noRippleClickable(onCancel))
        }
        targetGoal?.let {
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) { GoalGlyph(it.emoji, colors.secondaryText, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(it.name, color = colors.secondaryText, fontSize = 14.sp) }
        }
        Spacer(Modifier.height(18.dp))
        Text(formatMoney(amount, currency), color = colors.text, fontSize = 38.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        if (maximum != null) {
            Spacer(Modifier.height(5.dp))
            Text("Доступно: ${formatMoney(maximum, currency)}", color = colors.secondaryText, fontSize = 13.sp)
        } else {
            Text("Сумма в рублях", color = colors.secondaryText, fontSize = 13.sp)
        }
        Spacer(Modifier.height(20.dp))

        if (kind is MoneySheetKind.GoalWithdraw) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(colors.secondaryCard).padding(12.dp)) {
                Text("Что сделать с деньгами?", color = colors.secondaryText, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill("Вернуть в свободные", returnToFree, colors, Modifier.weight(1f)) { returnToFree = true }
                    ChoicePill("Вывести из приложения", !returnToFree, colors, Modifier.weight(1f)) { returnToFree = false }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        if (kind is MoneySheetKind.GoalTransfer) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(colors.secondaryCard).padding(12.dp)) {
                Text("Переместить в", color = colors.secondaryText, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                snapshot.goals.filter { it.id != kind.goalId }.forEach { goal ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))
                            .background(if (destinationId == goal.id) colors.card else Color.Transparent)
                            .noRippleClickable { destinationId = goal.id }
                            .padding(9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoalGlyph(goal.emoji, colors.secondaryText, Modifier.size(21.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(goal.name, color = colors.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        if (destinationId == goal.id) LosyashGlyph("check", colors.blue, Modifier.size(18.dp))
                    }
                }
                if (snapshot.goals.size <= 1) Caption("Сначала создай ещё одну копилку", colors, Modifier.padding(top = 5.dp))
            }
            Spacer(Modifier.height(14.dp))
        }

        AmountKeypad(colors = colors, onKey = { key ->
            digits = when (key) {
                "⌫" -> digits.dropLast(1)
                "C" -> ""
                "," -> if (digits.contains(',') || digits.contains('.')) digits else if (digits.isBlank()) "0," else "$digits,"
                else -> {
                    val hasSeparator = digits.contains(',') || digits.contains('.')
                    val decimalDigits = if (hasSeparator) digits.substringAfterLast(',').substringAfterLast('.') else ""
                    if (digits.length < 12 && (!hasSeparator || decimalDigits.length < 2)) digits + key else digits
                }
            }
        })

        if (kind is MoneySheetKind.BalanceDeposit || kind is MoneySheetKind.BalanceExpense) {
            Spacer(Modifier.height(13.dp))
            IosTextField(note, { note = it }, if (kind is MoneySheetKind.BalanceDeposit) "Комментарий (необязательно)" else "На что потрачено?", colors)
        }
        Spacer(Modifier.height(17.dp))
        PrimaryButton(
            when (kind) {
                MoneySheetKind.BalanceDeposit -> "Пополнить баланс"
                MoneySheetKind.BalanceExpense -> "Списать"
                is MoneySheetKind.GoalDeposit -> "Пополнить копилку"
                is MoneySheetKind.GoalWithdraw -> if (returnToFree) "Вернуть в свободные" else "Списать из приложения"
                is MoneySheetKind.GoalTransfer -> "Переместить"
            },
            colors,
            enabled = submitEnabled
        ) {
            onSubmit(amount, note, returnToFree, destinationId)
        }
    }
}

@Composable
private fun ChoicePill(title: String, selected: Boolean, colors: LosyashColors, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(CircleShape)
            .background(if (selected) colors.blue else colors.card)
            .noRippleClickable(onClick)
            .padding(horizontal = 9.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(title, color = if (selected) Color.White else colors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun AmountKeypad(colors: LosyashColors, onKey: (String) -> Unit) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ",", "0", "⌫")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { key ->
                    Box(
                        Modifier.weight(1f).height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.secondaryCard)
                            .noRippleClickable { onKey(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(key, color = colors.text, fontSize = if (key == "⌫") 20.sp else 22.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

private fun parseRublesToKopecks(value: String): Long? = runCatching {
    val normalized = value.trim().replace(" ", "").replace(',', '.')
    if (normalized.isBlank() || normalized == ".") return null
    java.math.BigDecimal(normalized).setScale(2, java.math.RoundingMode.HALF_UP)
        .movePointRight(2).longValueExact()
}.getOrNull()?.takeIf { it >= 0L }
