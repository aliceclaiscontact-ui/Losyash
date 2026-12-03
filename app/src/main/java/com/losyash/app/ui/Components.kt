package com.losyash.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phosphor.icons.PhIcons
import com.phosphor.icons.regular.*
import com.losyash.app.ui.theme.LosyashColors
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressAlpha by animateFloatAsState(if (pressed) 0.72f else 1f, label = "ios_press")
    graphicsLayer { alpha = pressAlpha }.clickable(
        interactionSource = interaction,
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
        lineHeight = 41.sp,
        letterSpacing = 0.37.sp,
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
        letterSpacing = 0.38.sp,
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
            .height(50.dp)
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
            .clip(IosSquircle(radius))
            .background(colors.card)
    ) { content() }
}

@Composable
fun Hairline(colors: LosyashColors, modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxWidth().height(0.7.dp).background(colors.separator))
}

fun formatMoney(kopecks: Long, currencyCode: String = "RUB"): String {
    val amount = java.math.BigDecimal.valueOf(kopecks, 2)
    if (currencyCode == "RUB") {
        val number = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = if (kopecks % 100L == 0L) 0 else 2
        }.format(amount)
        return "$number РУБ"
    }
    val safeCode = runCatching { Currency.getInstance(currencyCode) }.getOrElse { Currency.getInstance("USD") }
    return NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
        currency = safeCode
        maximumFractionDigits = 2
        minimumFractionDigits = if (kopecks % 100L == 0L) 0 else 2
    }.format(amount)
}

fun formatNumber(value: Long): String = NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)

fun progressOf(saved: Long, target: Long): Float = if (target <= 0L) 0f else (saved.toDouble() / target.toDouble()).toFloat().coerceIn(0f, 1f)

@Composable
fun TinyTag(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.13f))
            .widthIn(max = 168.dp)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}


/** Soft continuous-corner shape inspired by iOS grouped surfaces. */
fun IosSquircle(radius: Dp): Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { radius.toPx() }.coerceAtMost(min(size.width, size.height) / 2f)
        val k = 0.42f
        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(size.width - r, 0f)
            cubicTo(size.width - r * k, 0f, size.width, r * k, size.width, r)
            lineTo(size.width, size.height - r)
            cubicTo(size.width, size.height - r * k, size.width - r * k, size.height, size.width - r, size.height)
            lineTo(r, size.height)
            cubicTo(r * k, size.height, 0f, size.height - r * k, 0f, size.height - r)
            lineTo(0f, r)
            cubicTo(0f, r * k, r * k, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Phosphor Regular icon set used consistently across the app. */
@Composable
fun LosyashGlyph(name: String, tint: Color, modifier: Modifier = Modifier) {
    val vector = when (name) {
        "wallet" -> PhIcons.Regular.Wallet
        "chart" -> PhIcons.Regular.ChartBar
        "history" -> PhIcons.Regular.ClockCounterClockwise
        "settings" -> PhIcons.Regular.Gear
        "check" -> PhIcons.Regular.Check
        "edit" -> PhIcons.Regular.PencilSimple
        "more" -> PhIcons.Regular.DotsThree
        "close" -> PhIcons.Regular.X
        "down" -> PhIcons.Regular.CaretDown
        "up" -> PhIcons.Regular.ArrowUp
        "transfer" -> PhIcons.Regular.ArrowsLeftRight
        "money" -> PhIcons.Regular.CurrencyCircleDollar
        "chevron" -> PhIcons.Regular.CaretRight
        "plus" -> PhIcons.Regular.Plus
        "download" -> PhIcons.Regular.DownloadSimple
        "upload" -> PhIcons.Regular.UploadSimple
        "trash" -> PhIcons.Regular.Trash
        "sun" -> PhIcons.Regular.Sun
        "moon" -> PhIcons.Regular.Moon
        "device" -> PhIcons.Regular.DeviceMobile
        "target" -> PhIcons.Regular.Target
        "phone" -> PhIcons.Regular.DeviceMobile
        "laptop" -> PhIcons.Regular.Laptop
        "headphones" -> PhIcons.Regular.Headphones
        "home" -> PhIcons.Regular.House
        "car" -> PhIcons.Regular.Car
        "shoe" -> PhIcons.Regular.Sneaker
        "gamepad" -> PhIcons.Regular.GameController
        "camera" -> PhIcons.Regular.Camera
        "pig" -> PhIcons.Regular.PiggyBank
        "book" -> PhIcons.Regular.BookOpen
        "bike" -> PhIcons.Regular.Bicycle
        "heart" -> PhIcons.Regular.Heart
        "star" -> PhIcons.Regular.Star
        "watch" -> PhIcons.Regular.Watch
        "briefcase" -> PhIcons.Regular.Briefcase
        "music" -> PhIcons.Regular.MusicNote
        "coffee" -> PhIcons.Regular.Coffee
        "dumbbell" -> PhIcons.Regular.Barbell
        "key" -> PhIcons.Regular.Key
        "monitor" -> PhIcons.Regular.Monitor
        "tablet" -> PhIcons.Regular.DeviceTablet
        "globe" -> PhIcons.Regular.Globe
        "bell" -> PhIcons.Regular.Bell
        "plane" -> PhIcons.Regular.Airplane
        "gift" -> PhIcons.Regular.Gift
        else -> PhIcons.Regular.Target
    }
    Icon(
        imageVector = vector,
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}

@Composable
fun GoalGlyph(legacyKey: String, tint: Color, modifier: Modifier = Modifier) {
    val name = when (legacyKey) {
        "🎯" -> "target"
        "📱" -> "phone"
        "💻" -> "laptop"
        "✈️" -> "plane"
        "👟" -> "shoe"
        "🎧" -> "headphones"
        "🏠" -> "home"
        "🚗" -> "car"
        "🎮" -> "gamepad"
        "🎁" -> "gift"
        "📷" -> "camera"
        "🐷" -> "pig"
        "book", "bike", "heart", "star", "watch", "briefcase", "music", "coffee", "dumbbell", "key", "monitor", "tablet", "wallet", "target", "phone", "laptop", "plane", "shoe", "headphones", "home", "car", "gamepad", "gift", "camera", "pig" -> legacyKey
        else -> "target"
    }
    LosyashGlyph(name, tint, modifier)
}
