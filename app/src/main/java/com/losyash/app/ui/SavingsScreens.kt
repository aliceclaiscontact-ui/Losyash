package com.losyash.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.losyash.app.data.*
import com.losyash.app.ui.theme.LosyashColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavingsScreen(
    snapshot: RepositorySnapshot,
    currency: String,
    colors: LosyashColors,
    onCreateGoal: () -> Unit,
    onOpenGoal: (Long) -> Unit,
    onDepositBalance: () -> Unit,
    onSpendBalance: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(colors.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PageTitle("Копилки", colors, Modifier.weight(1f))
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(colors.card).noRippleClickable(onCreateGoal),
                    contentAlignment = Alignment.Center
                ) { LosyashGlyph("plus", colors.blue, Modifier.size(22.dp)) }
            }
        }
        item { BalanceOverview(snapshot, currency, colors, onDepositBalance, onSpendBalance) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Мои цели", colors, Modifier.weight(1f))
                Text("${snapshot.goals.size}", color = colors.secondaryText, fontSize = 14.sp)
            }
        }
        if (snapshot.goals.isEmpty()) {
            item {
                IosCard(colors, radius = 20.dp) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        LosyashGlyph("target", colors.secondaryText, Modifier.size(64.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Пока здесь пусто", color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text("Создай первую копилку и начни откладывать на то, что важно", color = colors.secondaryText, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
                        Spacer(Modifier.height(18.dp))
                        PrimaryButton("Создать копилку", colors, onClick = onCreateGoal)
                    }
                }
            }
        } else {
            items(snapshot.goals, key = { it.id }) { goal ->
                GoalCard(goal, currency, colors, onClick = { onOpenGoal(goal.id) })
            }
            item {
                SecondaryButton("＋  Новая копилка", colors, modifier = Modifier.fillMaxWidth(), onClick = onCreateGoal)
            }
        }
    }
}

@Composable
fun BalanceOverview(
    snapshot: RepositorySnapshot,
    currency: String,
    colors: LosyashColors,
    onDeposit: () -> Unit,
    onSpend: () -> Unit
) {
    val totalSaved = snapshot.allocatedKopecks
    val monthlyChange = snapshot.operations
        .filter { isCurrentMonth(it.createdAt) }
        .sumOf { operation ->
            when (operation.kind) {
                GOAL_DEPOSIT -> operation.amountKopecks
                GOAL_WITHDRAW_RETURN, GOAL_WITHDRAW_SPEND, GOAL_DELETED -> -operation.amountKopecks
                else -> 0L
            }
        }
    val changeTint = when {
        monthlyChange > 0L -> colors.green
        monthlyChange < 0L -> colors.red
        else -> colors.secondaryText
    }
    val changeLabel = when {
        monthlyChange > 0L -> "+ ${formatMoney(monthlyChange, currency)} за месяц"
        else -> "${formatMoney(monthlyChange, currency)} за месяц"
    }
    IosCard(colors) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Caption("Всего накоплено", colors)
                Spacer(Modifier.weight(1f))
                TinyTag(changeLabel, changeTint)
            }
            Spacer(Modifier.height(7.dp))
            Text(formatMoney(totalSaved, currency), color = colors.text, fontSize = 31.sp, fontWeight = FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Caption("Общий баланс", colors)
                Spacer(Modifier.weight(1f))
                Text(formatMoney(snapshot.wallet.balanceKopecks, currency), color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(15.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OverviewMetric("Свободно", snapshot.freeKopecks, currency, colors.blue, colors, Modifier.weight(1f))
                OverviewMetric("В копилках", snapshot.allocatedKopecks, currency, colors.green, colors, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton("＋ Пополнить", colors, modifier = Modifier.weight(1f), onClick = onDeposit)
                SecondaryButton("− Списание", colors, modifier = Modifier.weight(1f), tint = colors.red, onClick = onSpend)
            }
        }
    }
}

@Composable
fun OverviewMetric(label: String, amount: Long, currency: String, tint: Color, colors: LosyashColors, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(13.dp)).background(colors.secondaryCard).padding(12.dp)) {
        Text(label, color = colors.secondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        Text(formatMoney(amount, currency), color = tint, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GoalCard(goal: GoalEntity, currency: String, colors: LosyashColors, onClick: () -> Unit) {
    val accent = colorFromHex(goal.colorHex, colors.blue)
    IosCard(colors, radius = 17.dp, modifier = Modifier.noRippleClickable(onClick)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                if (goal.photoBase64.isNullOrBlank()) GoalGlyph(goal.emoji, Color.White, Modifier.size(25.dp)) else GoalPhoto(goal.photoBase64!!, Modifier.fillMaxSize().clip(RoundedCornerShape(13.dp)))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(goal.name, color = colors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("${formatMoney(goal.savedKopecks, currency)} из ${formatMoney(goal.targetKopecks, currency)}", color = colors.secondaryText, fontSize = 13.sp)
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(colors.secondaryCard)) {
                    val progress by animateFloatAsState(progressOf(goal.savedKopecks, goal.targetKopecks), label = "goal_progress")
                    Box(Modifier.fillMaxWidth(progress).height(5.dp).clip(CircleShape).background(accent))
                }
            }
            Spacer(Modifier.width(12.dp))
            ProgressRingWithText(goal.savedKopecks, goal.targetKopecks, colors, currency, size = 48.dp, stroke = 5.dp, accent = accent)
        }
        Hairline(colors, Modifier.padding(start = 16.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Caption("Осталось ${formatMoney((goal.targetKopecks - goal.savedKopecks).coerceAtLeast(0L), currency)}", colors)
            Spacer(Modifier.weight(1f))
            LosyashGlyph("chevron", colors.secondaryText, Modifier.size(18.dp))
        }
    }
}

@Composable
fun GoalPhoto(encoded: String, modifier: Modifier = Modifier) {
    val bytes = remember(encoded) { runCatching { android.util.Base64.decode(encoded, android.util.Base64.DEFAULT) }.getOrNull() }
    val bitmap = remember(bytes) { bytes?.let { runCatching { android.graphics.BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() } }
    if (bitmap != null) Image(bitmap = bitmap, contentDescription = "Изображение копилки", modifier = modifier, contentScale = ContentScale.Crop)
}

@Composable
fun GoalDetailScreen(
    goal: GoalEntity,
    snapshot: RepositorySnapshot,
    currency: String,
    colors: LosyashColors,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onTransfer: () -> Unit
) {
    val accent = colorFromHex(goal.colorHex, colors.blue)
    val related = snapshot.operations.filter { it.goalId == goal.id || it.goalName == goal.name }.take(12)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 7.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.noRippleClickable(onBack), verticalAlignment = Alignment.CenterVertically) { LosyashGlyph("chevron", colors.blue, Modifier.size(18.dp)); Text("Назад", color = colors.blue, fontSize = 17.sp) }
                    Spacer(Modifier.width(10.dp))
                    Text("Копилка", color = colors.secondaryText, fontSize = 16.sp)
                }
                LosyashGlyph("edit", colors.blue, Modifier.size(22.dp).noRippleClickable(onEdit))
                Spacer(Modifier.width(18.dp))
                LosyashGlyph("more", colors.secondaryText, Modifier.size(22.dp).noRippleClickable(onDelete))
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (goal.photoBase64.isNullOrBlank()) {
                    Box(Modifier.size(68.dp).clip(IosSquircle(20.dp)).background(accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) { GoalGlyph(goal.emoji, Color.White, Modifier.size(42.dp)) }
                } else GoalPhoto(goal.photoBase64!!, Modifier.fillMaxWidth().height(190.dp).clip(IosSquircle(20.dp)))
                Spacer(Modifier.height(13.dp))
                Text(goal.name, color = colors.text, fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))
                if (goal.photoBase64.isNullOrBlank()) {
                    Box(Modifier.size(206.dp), contentAlignment = Alignment.Center) {
                        ProgressRing(progressOf(goal.savedKopecks, goal.targetKopecks), colors, Modifier.size(206.dp), accent, 15.dp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("${(progressOf(goal.savedKopecks, goal.targetKopecks) * 100).toInt()}%", color = colors.text, fontSize = 36.sp, fontWeight = FontWeight.Bold); Caption("выполнено", colors) }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(formatMoney(goal.savedKopecks, currency), color = colors.text, fontSize = 31.sp, fontWeight = FontWeight.Bold)
                    Text("из ${formatMoney(goal.targetKopecks, currency)}", color = colors.secondaryText, fontSize = 16.sp)
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Column(horizontalAlignment = Alignment.End) { Text("${formatMoney(goal.savedKopecks, currency)} из ${formatMoney(goal.targetKopecks, currency)}", color = colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold); Caption("Накоплено", colors) }
                        Spacer(Modifier.width(18.dp))
                        Box(Modifier.size(94.dp), contentAlignment = Alignment.Center) {
                            ProgressRing(progressOf(goal.savedKopecks, goal.targetKopecks), colors, Modifier.fillMaxSize(), accent, 8.dp)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("${(progressOf(goal.savedKopecks, goal.targetKopecks) * 100).toInt()}%", color = colors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold); Caption("выполнено", colors) }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailMetric("Накоплено", goal.savedKopecks, currency, colors.green, colors, Modifier.weight(1f))
                DetailMetric("Осталось", (goal.targetKopecks - goal.savedKopecks).coerceAtLeast(0L), currency, colors.orange, colors, Modifier.weight(1f))
                DetailMetric("Цель", goal.targetKopecks, currency, colors.blue, colors, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                PrimaryButton("Пополнить", colors, modifier = Modifier.weight(1f), onClick = onDeposit)
                SecondaryButton("Списать", colors, modifier = Modifier.weight(1f), tint = colors.red, onClick = onWithdraw)
            }
            Spacer(Modifier.height(9.dp))
            SecondaryButton("Переместить в другую копилку", colors, modifier = Modifier.fillMaxWidth(), onClick = onTransfer)
        }
        item {
            IosCard(colors, radius = 17.dp) {
                Column(Modifier.padding(16.dp)) {
                    SectionTitle("Динамика накоплений", colors)
                    Spacer(Modifier.height(12.dp))
                    GoalMiniChart(related, currency, colors, accent)
                }
            }
        }
        item { SectionTitle("История копилки", colors) }
        if (related.isEmpty()) {
            item {
                IosCard(colors, radius = 14.dp) {
                    Text("Операции появятся здесь после первого пополнения", color = colors.secondaryText, fontSize = 14.sp, modifier = Modifier.padding(18.dp))
                }
            }
        } else {
            item {
                IosCard(colors, radius = 14.dp) {
                    related.forEachIndexed { index, operation ->
                        OperationRow(operation, currency, colors)
                        if (index != related.lastIndex) Hairline(colors, Modifier.padding(start = 54.dp))
                    }
                }
            }
        }
        item {
            Text("Создана ${formatDate(goal.createdAt)}", color = colors.secondaryText, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DetailMetric(label: String, amount: Long, currency: String, tint: Color, colors: LosyashColors, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(13.dp)).background(colors.card).padding(11.dp)) {
        Text(label, color = colors.secondaryText, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        Text(formatMoney(amount, currency), color = tint, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GoalMiniChart(operations: List<MoneyOperationEntity>, currency: String, colors: LosyashColors, accent: Color) {
    val relevant = operations.sortedBy { it.createdAt }.takeLast(7)
    if (relevant.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Caption("Пока недостаточно данных", colors)
        }
        return
    }
    val values = relevant.map { operation ->
        when (operation.kind) {
            GOAL_DEPOSIT -> operation.amountKopecks
            GOAL_WITHDRAW_RETURN, GOAL_WITHDRAW_SPEND -> -operation.amountKopecks
            GOAL_TRANSFER_IN -> operation.amountKopecks
            GOAL_TRANSFER -> -operation.amountKopecks
            else -> 0L
        }
    }
    val maxAbs = (values.maxOfOrNull { kotlin.math.abs(it) } ?: 1L).coerceAtLeast(1L).toFloat()
    Canvas(Modifier.fillMaxWidth().height(108.dp)) {
        val step = size.width / (values.size * 2f + 1f)
        values.forEachIndexed { index, value ->
            val height = (kotlin.math.abs(value).toFloat() / maxAbs) * (size.height * 0.72f)
            val x = step + index * step * 2f
            drawRoundRect(
                color = if (value >= 0L) accent else colors.red.copy(alpha = 0.7f),
                topLeft = androidx.compose.ui.geometry.Offset(x, size.height - height),
                size = androidx.compose.ui.geometry.Size(step, height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(step / 2f)
            )
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Caption("Ранние операции", colors)
        Caption("Последние", colors)
    }
}
