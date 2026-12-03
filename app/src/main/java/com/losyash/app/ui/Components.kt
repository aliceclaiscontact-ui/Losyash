package com.losyash.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.losyash.app.ui.theme.LosyashColors
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.max

fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick
    )
}

@Composable
fun PageTitle(title: String, colors: LosyashColors, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier,
        color = colors.text,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.SansSerif
    )
}

@Composable
fun SectionTitle(title: String, colors: LosyashColors, modifier: Modifier = Modifier) {
    Text(
        title,
        modifier = modifier,
        color = colors.text,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun Caption(text: String, colors: LosyashColors, modifier: Modifier = Modifier, color: Color = colors.secondaryText) {
    Text(text, modifier = modifier, color = color, fontSize = 13.sp, lineHeight = 17.sp)
}

@Composable
fun PrimaryButton(
    text: String,
    colors: LosyashColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (enabled) colors.blue else colors.blue.copy(alpha = 0.35f))
            .noRippleClickable { if (enabled) onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    colors: LosyashColors,
    modifier: Modifier = Modifier,
    tint: Color = colors.blue,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondaryCard)
            .noRippleClickable(onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = tint, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun IosTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    colors: LosyashColors,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.secondaryCard)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = TextStyle(color = colors.text, fontSize = 17.sp, fontFamily = FontFamily.SansSerif),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) Text(placeholder, color = colors.secondaryText, fontSize = 17.sp)
                inner()
            }
        }
    )
}

@Composable
fun ProgressRing(
    progress: Float,
    colors: LosyashColors,
    modifier: Modifier = Modifier,
    color: Color = colors.blue,
    stroke: Dp = 8.dp
) {
    val animated by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), label = "progress")
    Canvas(modifier = modifier) {
        val widthPx = stroke.toPx()
        drawArc(
            color = if (colors.isDark) Color(0xFF3A3A3C) else Color(0xFFE5E5EA),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = widthPx, cap = StrokeCap.Round)
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * animated,
            useCenter = false,
            style = Stroke(width = widthPx, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ProgressRingWithText(
    saved: Long,
    target: Long,
    colors: LosyashColors,
    currency: String,
    size: Dp = 62.dp,
    stroke: Dp = 6.dp,
    accent: Color = colors.blue
) {
    val progress = if (target > 0) saved.toFloat() / target.toFloat() else 0f
    Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
        ProgressRing(progress, colors, Modifier.size(size), accent, stroke)
        Text(
            "${(progress * 100).toInt().coerceAtMost(999)}%",
            color = colors.text,
            fontSize = if (size >= 100.dp) 19.sp else 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun IosCard(
    colors: LosyashColors,
    modifier: Modifier = Modifier,
    radius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius))
            .background(colors.card)
    ) { content() }
}

@Composable
fun Hairline(colors: LosyashColors, modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().height(0.7.dp).background(colors.separator))
}

fun formatMoney(kopecks: Long, currencyCode: String = "RUB"): String {
    val safeCode = runCatching { Currency.getInstance(currencyCode) }.getOrElse { Currency.getInstance("RUB") }
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("ru-RU"))
    format.currency = safeCode
    format.maximumFractionDigits = 2
    format.minimumFractionDigits = if (kopecks % 100L == 0L) 0 else 2
    return format.format(java.math.BigDecimal.valueOf(kopecks, 2))
}

fun formatNumber(value: Long): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(value)

fun progressOf(saved: Long, target: Long): Float = if (target <= 0L) 0f else (saved.toDouble() / target.toDouble()).toFloat().coerceIn(0f, 1f)

@Composable
fun TinyTag(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.13f))
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
