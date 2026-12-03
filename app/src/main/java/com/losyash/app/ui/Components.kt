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

/** Small original line glyphs; avoids platform emoji and stock Android icon styling. */
@Composable
fun LosyashGlyph(name: String, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = min(size.width, size.height)
        val u = s / 24f
        val stroke = Stroke(width = 1.9f * u)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(tint, Offset(x1*u, y1*u), Offset(x2*u, y2*u), strokeWidth = 1.9f*u, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        fun circle(x: Float, y: Float, r: Float) = drawCircle(tint, r*u, Offset(x*u,y*u), style = stroke)
        fun rect(l: Float,t: Float,r: Float,b: Float,rad: Float=2f) =
            drawRoundRect(tint, Offset(l*u,t*u), Size((r-l)*u,(b-t)*u), androidx.compose.ui.geometry.CornerRadius(rad*u), style=stroke)
        when(name) {
            "wallet" -> { rect(3f,6f,21f,20f,2.5f); line(3f,9f,18f,9f); rect(14f,11f,22f,17f,2f); circle(17f,14f,.45f) }
            "chart" -> { line(3f,21f,21f,21f); rect(4f,12f,8f,20f,1f); rect(10f,7f,14f,20f,1f); rect(16f,3f,20f,20f,1f) }
            "history" -> { circle(12f,12f,9f); line(12f,7f,12f,12f); line(12f,12f,16f,14f); line(3f,5f,3f,10f); line(3f,10f,8f,10f) }
            "settings" -> { circle(12f,12f,8f); circle(12f,12f,2.8f); for (i in 0..7) { val a=i*Math.PI/4; line((12+9*kotlin.math.cos(a)).toFloat(), (12+9*kotlin.math.sin(a)).toFloat(), (12+10.5*kotlin.math.cos(a)).toFloat(), (12+10.5*kotlin.math.sin(a)).toFloat()) } }
            "check" -> { line(4f,12f,9f,17f); line(9f,17f,20f,6f) }
            "edit" -> { line(5f,19f,7f,14f); line(7f,14f,17f,4f); line(17f,4f,20f,7f); line(20f,7f,10f,17f); line(10f,17f,5f,19f) }
            "more" -> { circle(5f,12f,1f); circle(12f,12f,1f); circle(19f,12f,1f) }
            "close" -> { line(5f,5f,19f,19f); line(19f,5f,5f,19f) }
            "down" -> { line(12f,3f,12f,17f); line(6f,11f,12f,17f); line(18f,11f,12f,17f); line(4f,21f,20f,21f) }
            "up" -> { line(12f,21f,12f,7f); line(6f,13f,12f,7f); line(18f,13f,12f,7f); line(4f,3f,20f,3f) }
            "transfer" -> { line(4f,8f,20f,8f); line(16f,4f,20f,8f); line(16f,12f,20f,8f); line(20f,16f,4f,16f); line(8f,12f,4f,16f); line(8f,20f,4f,16f) }
            "money" -> { circle(12f,12f,9f); line(12f,6f,12f,18f); line(15f,8f,10f,8f); line(10f,8f,9f,11f); line(9f,11f,15f,13f); line(15f,13f,14f,16f); line(14f,16f,9f,16f) }
            "chevron" -> { line(9f,5f,16f,12f); line(16f,12f,9f,19f) }
            "plus" -> { line(12f,4f,12f,20f); line(4f,12f,20f,12f) }
            "download" -> { line(12f,3f,12f,15f); line(7f,10f,12f,15f); line(17f,10f,12f,15f); line(4f,17f,4f,21f); line(4f,21f,20f,21f); line(20f,21f,20f,17f) }
            "upload" -> { line(12f,16f,12f,4f); line(7f,9f,12f,4f); line(17f,9f,12f,4f); line(4f,17f,4f,21f); line(4f,21f,20f,21f); line(20f,21f,20f,17f) }
            "trash" -> { rect(6f,7f,18f,21f,1.5f); line(4f,5f,20f,5f); line(9f,5f,10f,3f); line(10f,3f,14f,3f); line(14f,3f,15f,5f); line(10f,10f,10f,18f); line(14f,10f,14f,18f) }
            "sun" -> { circle(12f,12f,4f); for(i in 0..7){val a=i*Math.PI/4;line((12+7*kotlin.math.cos(a)).toFloat(),(12+7*kotlin.math.sin(a)).toFloat(),(12+9*kotlin.math.cos(a)).toFloat(),(12+9*kotlin.math.sin(a)).toFloat())} }
            "moon" -> { drawArc(tint, -55f, 220f, false, Offset(4f*u,3f*u), Size(16f*u,18f*u), style=stroke); line(15f,3f,20f,7f); line(20f,7f,21f,13f) }
            "device" -> { rect(6f,2f,18f,22f,2f); line(10f,18f,14f,18f) }
            "target" -> { circle(12f,12f,9f); circle(12f,12f,5f); circle(12f,12f,1f) }
            "phone" -> { rect(6f,2f,18f,22f,2f); line(10f,18f,14f,18f) }
            "laptop" -> { rect(5f,3f,19f,17f,1.5f); line(2f,21f,22f,21f); line(5f,17f,2f,21f); line(19f,17f,22f,21f) }
            "headphones" -> { drawArc(tint, 180f, 180f, false, Offset(4f*u,2f*u), Size(16f*u,18f*u), style=stroke); rect(3f,12f,7f,19f,1.5f); rect(17f,12f,21f,19f,1.5f) }
            "home" -> { line(3f,11f,12f,3f); line(12f,3f,21f,11f); line(5f,10f,5f,21f); line(19f,10f,19f,21f); line(5f,21f,19f,21f); rect(10f,14f,14f,21f,1f) }
            "car" -> { line(3f,15f,5f,9f); line(5f,9f,18f,9f); line(18f,9f,21f,15f); line(3f,15f,3f,19f); line(3f,19f,21f,19f); line(21f,19f,21f,15f); circle(7f,19f,2f); circle(17f,19f,2f) }
            "shoe" -> { line(3f,15f,8f,15f); line(8f,15f,11f,9f); line(11f,9f,14f,14f); line(14f,14f,21f,16f); line(21f,16f,21f,20f); line(21f,20f,4f,20f); line(4f,20f,3f,15f) }
            "gamepad" -> { rect(3f,7f,21f,18f,5f); line(8f,10f,8f,15f); line(5.5f,12.5f,10.5f,12.5f); circle(16f,11f,1f); circle(18.5f,14f,1f) }
            "camera" -> { rect(3f,7f,21f,20f,2f); line(8f,7f,10f,4f); line(10f,4f,15f,4f); line(15f,4f,17f,7f); circle(12f,13.5f,4f) }
            "pig" -> { circle(12f,13f,8f); circle(8f,6f,2.5f); circle(16f,6f,2.5f); rect(7f,12f,17f,17f,2.5f); circle(10f,14.5f,.5f); circle(14f,14.5f,.5f) }
            "book" -> { rect(3f,4f,21f,20f,2f); line(12f,4f,12f,20f); line(6f,8f,9f,8f); line(15f,8f,18f,8f) }
            "bike" -> { circle(6f,17f,4f); circle(18f,17f,4f); line(6f,17f,10f,9f); line(10f,9f,14f,17f); line(14f,17f,6f,17f); line(10f,9f,16f,9f); line(16f,9f,18f,17f) }
            "heart" -> { line(3f,9f,12f,21f); line(21f,9f,12f,21f); drawArc(tint,180f,180f,false,Offset(3f*u,4f*u),Size(9f*u,9f*u),style=stroke); drawArc(tint,180f,180f,false,Offset(12f*u,4f*u),Size(9f*u,9f*u),style=stroke) }
            "star" -> { val pts=listOf(12f to 2f,14.5f to 9f,22f to 9f,16f to 14f,18f to 22f,12f to 17f,6f to 22f,8f to 14f,2f to 9f,9.5f to 9f,12f to 2f); pts.zipWithNext().forEach{(a,b)->line(a.first,a.second,b.first,b.second)} }
            "watch" -> { rect(7f,7f,17f,17f,3f); line(9f,2f,15f,2f); line(9f,22f,15f,22f); line(12f,9f,12f,12f); line(12f,12f,15f,14f) }
            "briefcase" -> { rect(3f,7f,21f,20f,2f); line(9f,7f,9f,4f); line(9f,4f,15f,4f); line(15f,4f,15f,7f); line(3f,12f,21f,12f) }
            "music" -> { line(14f,4f,14f,17f); line(14f,4f,21f,2f); circle(9f,18f,3f); circle(18f,16f,3f) }
            "coffee" -> { rect(4f,8f,18f,20f,2f); line(18f,10f,21f,10f); line(21f,10f,21f,16f); line(21f,16f,18f,16f); line(7f,4f,7f,6f); line(11f,4f,11f,6f) }
            "dumbbell" -> { line(6f,12f,18f,12f); line(3f,8f,3f,16f); line(6f,7f,6f,17f); line(18f,7f,18f,17f); line(21f,8f,21f,16f) }
            "key" -> { circle(8f,10f,5f); line(13f,10f,22f,10f); line(18f,10f,18f,14f); line(21f,10f,21f,13f) }
            "monitor" -> { rect(3f,3f,21f,17f,2f); line(12f,17f,12f,21f); line(8f,21f,16f,21f) }
            "tablet" -> { rect(4f,2f,20f,22f,2f); circle(12f,19f,.5f) }
            "globe" -> { circle(12f,12f,9f); line(3f,12f,21f,12f); drawArc(tint,0f,180f,false,Offset(7f*u,3f*u),Size(10f*u,18f*u),style=stroke); drawArc(tint,180f,180f,false,Offset(7f*u,3f*u),Size(10f*u,18f*u),style=stroke) }
            "plane" -> { line(3f,13f,21f,5f); line(21f,5f,16f,20f); line(16f,20f,11f,14f); line(11f,14f,3f,13f); line(11f,14f,21f,5f) }
            "gift" -> { rect(4f,10f,20f,21f,1f); rect(3f,7f,21f,11f,1f); line(12f,7f,12f,21f); circle(9f,5f,2.5f); circle(15f,5f,2.5f) }
            else -> { circle(12f,12f,8f); line(8f,12f,16f,12f); line(12f,8f,12f,16f) }
        }
    }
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
