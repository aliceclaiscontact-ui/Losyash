package com.losyash.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.losyash.app.data.*
import com.losyash.app.ui.theme.LosyashColors

@Composable
fun StatisticsScreen(snapshot: RepositorySnapshot, currency: String, colors: LosyashColors) {
    var period by remember { mutableStateOf(StatsPeriod.WEEK) }
    val monthStart = startOfMonthMillis()
    val monthOps = snapshot.operations.filter { it.createdAt >= monthStart }
    val deposits = monthOps.filter { it.kind == GOAL_DEPOSIT }.sumOf { it.amountKopecks }
    val spent = monthOps.filter { it.kind == BALANCE_EXPENSE || it.kind == GOAL_WITHDRAW_SPEND }.sumOf { it.amountKopecks }
    val fastest = snapshot.goals.map { goal ->
        val netGrowth = monthOps.filter { it.goalId == goal.id }.sumOf { operation ->
            when (operation.kind) {
                GOAL_DEPOSIT, GOAL_TRANSFER_IN -> operation.amountKopecks
                GOAL_WITHDRAW_RETURN, GOAL_WITHDRAW_SPEND, GOAL_TRANSFER -> -operation.amountKopecks
                else -> 0L
            }
        }
        goal to netGrowth
    }.filter { it.second > 0L }.maxByOrNull { it.second }?.first

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { PageTitle("Статистика", colors) }
        item {
            IosCard(colors) {
                Column(Modifier.padding(20.dp)) {
                    Caption("Всего в копилках", colors)
                    Text(formatMoney(snapshot.allocatedKopecks, currency), color = colors.text, fontSize = 31.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(17.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        DetailMetric("Пополнено за месяц", deposits, currency, colors.green, colors, Modifier.weight(1f))
                        DetailMetric("Потрачено за месяц", spent, currency, colors.red, colors, Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            IosCard(colors) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle("Динамика накоплений", colors, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(11.dp))
                    Row(Modifier.clip(CircleShape).background(colors.secondaryCard).padding(3.dp)) {
                        StatsPeriod.entries.forEach { item ->
                            val selected = item == period
                            Box(
                                Modifier.weight(1f).clip(CircleShape)
                                    .background(if (selected) colors.card else Color.Transparent)
                                    .noRippleClickable { period = item }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.label, color = if (selected) colors.text else colors.secondaryText, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    SavingsChart(snapshot.operations, period, colors)
                }
            }
        }
        item {
            IosCard(colors) {
                Column(Modifier.padding(18.dp)) {
                    SectionTitle("История общего баланса", colors)
                    Spacer(Modifier.height(6.dp))
                    Caption("Пополнения и реальные расходы · без внутренних переводов", colors)
                    Spacer(Modifier.height(14.dp))
                    BalanceHistoryChart(snapshot.operations, snapshot.wallet.balanceKopecks, period, currency, colors)
                }
            }
        }
        item {
            IosCard(colors, radius = 17.dp) {
                Column(Modifier.padding(18.dp)) {
                    SectionTitle("Распределение", colors)
                    Spacer(Modifier.height(14.dp))
                    if (snapshot.goals.isEmpty()) {
                        Caption("Создай копилку, чтобы увидеть распределение средств", colors)
                    } else {
                        snapshot.goals.forEachIndexed { index, goal ->
                            val share = if (snapshot.allocatedKopecks == 0L) 0f else goal.savedKopecks.toFloat() / snapshot.allocatedKopecks
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(colorFromHex(goal.colorHex, colors.blue)))
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(goal.name, color = colors.text, fontSize = 15.sp)
                                    Spacer(Modifier.height(5.dp))
                                    Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(colors.secondaryCard)) {
                                        Box(Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).height(5.dp).clip(CircleShape).background(colorFromHex(goal.colorHex, colors.blue)))
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text("${(share * 100).toInt()}%", color = colors.secondaryText, fontSize = 13.sp)
                            }
                            if (index != snapshot.goals.lastIndex) Spacer(Modifier.height(14.dp))
                        }
                    }
                }
            }
        }
        item {
            IosCard(colors, radius = 17.dp) {
                Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Caption("Самая быстрорастущая копилка · этот месяц", colors)
                        Spacer(Modifier.height(6.dp))
                        Text(fastest?.name ?: "Пока нет данных", color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (fastest != null) GoalGlyph(fastest.emoji, colorFromHex(fastest.colorHex, colors.blue), Modifier.size(34.dp)) else LosyashGlyph("chart", colors.secondaryText, Modifier.size(30.dp))
                }
            }
        }
    }
}

private enum class StatsPeriod(val label: String, val days: Int) {
    WEEK("Неделя", 7), MONTH("Месяц", 30), YEAR("Год", 365)
}

@Composable
private fun SavingsChart(operations: List<MoneyOperationEntity>, period: StatsPeriod, colors: LosyashColors) {
    val now = System.currentTimeMillis()
    val start = now - period.days * 24L * 60L * 60L * 1000L
    val buckets = when (period) {
        StatsPeriod.WEEK -> 7
        StatsPeriod.MONTH -> 6
        StatsPeriod.YEAR -> 12
    }
    val deltas = List(buckets) { index ->
        val from = start + ((now - start) * index / buckets)
        val until = start + ((now - start) * (index + 1) / buckets)
        operations.asSequence().filter { it.createdAt in from until until }.sumOf { op ->
            when (op.kind) {
                GOAL_DEPOSIT, GOAL_TRANSFER_IN -> op.amountKopecks
                GOAL_WITHDRAW_RETURN, GOAL_WITHDRAW_SPEND, GOAL_TRANSFER, GOAL_DELETED -> -op.amountKopecks
                else -> 0L
            }
        }
    }
    var running = 0L
    val values = deltas.map { delta -> running = (running + delta).coerceAtLeast(0L); running }
    val maxValue = (values.maxOrNull() ?: 0L).coerceAtLeast(1L).toFloat()
    Canvas(Modifier.fillMaxWidth().height(132.dp)) {
        repeat(3) { line ->
            val y = size.height * (line + 1) / 4f
            drawLine(
                color = colors.separator.copy(alpha = 0.7f),
                start = androidx.compose.ui.geometry.Offset(0f, y),
                end = androidx.compose.ui.geometry.Offset(size.width, y),
                strokeWidth = 0.7.dp.toPx()
            )
        }
        val gap = 7.dp.toPx()
        val barWidth = ((size.width - gap * (buckets - 1)) / buckets).coerceAtLeast(2.dp.toPx())
        values.forEachIndexed { index, value ->
            val barHeight = (value / maxValue) * (size.height * 0.86f)
            val x = index * (barWidth + gap)
            drawRoundRect(
                color = colors.blue.copy(alpha = if (index == values.lastIndex) 1f else 0.58f),
                topLeft = androidx.compose.ui.geometry.Offset(x, size.height - barHeight.coerceAtLeast(2.dp.toPx())),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight.coerceAtLeast(2.dp.toPx())),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5.dp.toPx())
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Caption(when (period) {
            StatsPeriod.WEEK -> "7 дней назад"
            StatsPeriod.MONTH -> "Начало периода"
            StatsPeriod.YEAR -> "12 месяцев назад"
        }, colors)
        Caption("Сейчас", colors)
    }
}

@Composable
private fun BalanceHistoryChart(
    operations: List<MoneyOperationEntity>,
    currentBalance: Long,
    period: StatsPeriod,
    currency: String,
    colors: LosyashColors
) {
    val now = System.currentTimeMillis()
    val start = now - period.days * 24L * 60L * 60L * 1000L
    val buckets = when (period) {
        StatsPeriod.WEEK -> 7
        StatsPeriod.MONTH -> 6
        StatsPeriod.YEAR -> 12
    }
    fun balanceDelta(operation: MoneyOperationEntity): Long = when (operation.kind) {
        BALANCE_DEPOSIT -> operation.amountKopecks
        BALANCE_EXPENSE, GOAL_WITHDRAW_SPEND -> -operation.amountKopecks
        else -> 0L
    }

    val beforeStart = operations.asSequence()
        .filter { it.createdAt < start }
        .sumOf(::balanceDelta)
    var runningBalance = beforeStart
    val values = buildList {
        add(runningBalance.coerceAtLeast(0L))
        repeat(buckets) { index ->
            val from = start + ((now - start) * index / buckets)
            val until = start + ((now - start) * (index + 1) / buckets)
            runningBalance += operations.asSequence()
                .filter { it.createdAt in from until until }
                .sumOf(::balanceDelta)
            add(runningBalance.coerceAtLeast(0L))
        }
    }.toMutableList().also { it[it.lastIndex] = currentBalance }

    val minValue = values.minOrNull() ?: 0L
    val maxValue = values.maxOrNull() ?: 0L
    val range = (maxValue - minValue).coerceAtLeast(1L).toFloat()
    Canvas(Modifier.fillMaxWidth().height(132.dp)) {
        repeat(3) { line ->
            val y = size.height * (line + 1) / 4f
            drawLine(colors.separator, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        val points = values.mapIndexed { index, value ->
            val x = size.width * index / (values.lastIndex.coerceAtLeast(1))
            val normalized = (value - minValue).toFloat() / range
            androidx.compose.ui.geometry.Offset(x, size.height - normalized * (size.height * 0.82f) - size.height * 0.08f)
        }
        for (index in 0 until points.lastIndex) {
            drawLine(
                color = colors.blue.copy(alpha = if (index == points.lastIndex - 1) 1f else 0.62f),
                start = points[index],
                end = points[index + 1],
                strokeWidth = 3.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
        points.lastOrNull()?.let { point ->
            drawCircle(colors.blue, radius = 4.dp.toPx(), center = point)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Caption("${formatMoney(values.first(), currency)} · начало", colors)
        Text(formatMoney(currentBalance, currency), color = colors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun HistoryScreen(operations: List<MoneyOperationEntity>, currency: String, colors: LosyashColors) {
    var selectedOperation by remember { mutableStateOf<MoneyOperationEntity?>(null) }
    val groups = operations.groupBy { dayKey(it.createdAt) }.toList().sortedByDescending { it.first }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item { PageTitle("История", colors) }
        if (operations.isEmpty()) {
            item {
                IosCard(colors) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        LosyashGlyph("history", colors.secondaryText, Modifier.size(56.dp))
                        Spacer(Modifier.height(9.dp))
                        Text("Операций пока нет", color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Пополнения и списания будут отображаться здесь", color = colors.secondaryText, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            groups.forEach { (key, dayOperations) ->
                item(key = "date_$key") {
                    Text(
                        text = dayLabel(dayOperations.first().createdAt),
                        color = colors.secondaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp, bottom = 1.dp)
                    )
                }
                item(key = "group_$key") {
                    IosCard(colors, radius = 15.dp) {
                        dayOperations.forEachIndexed { index, operation ->
                            OperationRow(operation, currency, colors, onClick = { selectedOperation = operation })
                            if (index != dayOperations.lastIndex) Hairline(colors, Modifier.padding(start = 58.dp))
                        }
                    }
                }
            }
        }
    }

    if (selectedOperation != null) {
        val operation = selectedOperation!!
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedOperation = null },
            containerColor = colors.card,
            title = { Text(operationTitle(operation), color = colors.text, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text(formatOperationAmount(operation, currency), color = operationTint(operation, colors), fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(operation.details.ifBlank { operation.goalName.orEmpty() }, color = colors.secondaryText, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(formatDateTime(operation.createdAt), color = colors.secondaryText, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Text("Готово", color = colors.blue, modifier = Modifier.padding(12.dp).noRippleClickable { selectedOperation = null })
            }
        )
    }
}

@Composable
fun OperationRow(
    operation: MoneyOperationEntity,
    currency: String,
    colors: LosyashColors,
    onClick: () -> Unit = {}
) {
    val (icon, tint) = when (operation.kind) {
        BALANCE_DEPOSIT -> "down" to colors.green
        GOAL_DEPOSIT -> "down" to colors.green
        GOAL_WITHDRAW_RETURN, GOAL_WITHDRAW_SPEND, BALANCE_EXPENSE -> "up" to colors.red
        GOAL_TRANSFER, GOAL_TRANSFER_IN -> "transfer" to colors.blue
        GOAL_DELETED -> "trash" to colors.orange
        else -> "money" to colors.secondaryText
    }
    Row(
        Modifier.fillMaxWidth().noRippleClickable(onClick).padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(tint.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
            LosyashGlyph(icon, tint, Modifier.size(19.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(operationTitle(operation), color = colors.text, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (operation.details.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(operation.details, color = colors.secondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(formatOperationAmount(operation, currency), color = operationTint(operation, colors), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun operationTitle(operation: MoneyOperationEntity): String = when (operation.kind) {
    BALANCE_DEPOSIT -> "Пополнение баланса"
    GOAL_DEPOSIT -> "Копилка «${operation.goalName ?: "Цель"}»"
    GOAL_WITHDRAW_RETURN -> "Возврат из «${operation.goalName ?: "копилки"}»"
    GOAL_WITHDRAW_SPEND -> "Списание из «${operation.goalName ?: "копилки"}»"
    GOAL_TRANSFER -> "Перемещение из «${operation.goalName ?: "копилки"}»"
    GOAL_TRANSFER_IN -> "Перемещение в «${operation.goalName ?: "копилки"}»"
    BALANCE_EXPENSE -> "Покупка"
    GOAL_DELETED -> "Удаление «${operation.goalName ?: "копилки"}»"
    else -> "Операция"
}

private fun formatOperationAmount(operation: MoneyOperationEntity, currency: String): String {
    val sign = when (operation.kind) {
        BALANCE_DEPOSIT -> "+"
        GOAL_DEPOSIT -> "+"
        GOAL_WITHDRAW_RETURN, GOAL_WITHDRAW_SPEND, BALANCE_EXPENSE -> "−"
        GOAL_DELETED -> "↩ "
        GOAL_TRANSFER, GOAL_TRANSFER_IN -> "↔ "
        else -> ""
    }
    return sign + formatMoney(operation.amountKopecks, currency)
}

private fun operationTint(operation: MoneyOperationEntity, colors: LosyashColors): Color = when (operation.kind) {
    BALANCE_DEPOSIT, GOAL_DEPOSIT -> colors.green
    GOAL_TRANSFER, GOAL_TRANSFER_IN -> colors.blue
    GOAL_DELETED -> colors.orange
    else -> colors.red
}
