package com.losyash.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.losyash.app.data.*
import com.losyash.app.ui.theme.LosyashColors

@Composable
fun SettingsScreen(
    settings: AppSettings,
    colors: LosyashColors,
    onTheme: (String) -> Unit,
    onCurrency: (String) -> Unit,
    onReminders: (Boolean) -> Unit,
    onGoalNotifications: (Boolean) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClear: () -> Unit
) {
    var showClearConfirmation by remember { mutableStateOf(false) }
    val currencies = listOf("RUB", "USD", "EUR", "KZT", "BYN", "GBP")
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PageTitle("Настройки", colors) }
        item {
            SettingsGroup("Оформление", colors) {
                SettingsChoice("Светлая", "☀️", settings.theme == THEME_LIGHT, colors) { onTheme(THEME_LIGHT) }
                Hairline(colors, Modifier.padding(start = 16.dp))
                SettingsChoice("Тёмная", "🌙", settings.theme == THEME_DARK, colors) { onTheme(THEME_DARK) }
                Hairline(colors, Modifier.padding(start = 16.dp))
                SettingsChoice("Как в системе", "📱", settings.theme == THEME_SYSTEM, colors) { onTheme(THEME_SYSTEM) }
            }
        }
        item {
            Column {
                SettingsSectionHeader("Региональные настройки", colors)
                IosCard(colors, radius = 15.dp) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Валюта", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            currencies.chunked(3).first().forEach { code -> CurrencyChip(code, settings.currency == code, colors) { onCurrency(code) } }
                        }
                        Spacer(Modifier.height(7.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            currencies.drop(3).forEach { code -> CurrencyChip(code, settings.currency == code, colors) { onCurrency(code) } }
                        }
                        Spacer(Modifier.height(10.dp))
                        Caption("Выбор валюты меняет обозначение суммы. Автоматической конвертации курса нет.", colors)
                    }
                }
            }
        }
        item {
            SettingsGroup("Уведомления", colors) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Напоминания о накоплениях", color = colors.text, fontSize = 16.sp)
                        Caption("Ежедневное локальное напоминание в 20:00", colors)
                    }
                    IosSwitch(checked = settings.remindersEnabled, colors = colors, onCheckedChange = onReminders)
                }
                Hairline(colors, Modifier.padding(start = 16.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Достижение цели", color = colors.text, fontSize = 16.sp)
                        Caption("Уведомлять, когда копилка достигает 100%", colors)
                    }
                    IosSwitch(checked = settings.goalNotificationsEnabled, colors = colors, onCheckedChange = onGoalNotifications)
                }
            }
        }
        item {
            SettingsGroup("Данные", colors) {
                SettingsAction("Создать резервную копию", Icons.Outlined.FileDownload, colors) { onExport() }
                Hairline(colors, Modifier.padding(start = 54.dp))
                SettingsAction("Восстановить из копии", Icons.Outlined.FileUpload, colors) { onImport() }
                Hairline(colors, Modifier.padding(start = 54.dp))
                SettingsAction("Очистить все данные", Icons.Outlined.DeleteOutline, colors, tint = colors.red) { showClearConfirmation = true }
            }
        }
        item {
            SettingsGroup("О приложении", colors) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(colors.blue.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                        Text("🐷", fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Losyash", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Caption("Локальный менеджер накоплений", colors)
                    }
                    Text("1.0", color = colors.secondaryText, fontSize = 14.sp)
                }
            }
            Text("Все финансовые данные хранятся только на этом устройстве.", color = colors.secondaryText, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp))
        }
    }

    if (showClearConfirmation) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            containerColor = colors.card,
            title = { Text("Очистить все данные?", color = colors.text, fontWeight = FontWeight.SemiBold) },
            text = { Text("Будут удалены баланс, копилки и история операций. Это действие нельзя отменить. Перед очисткой рекомендуется создать резервную копию.", color = colors.secondaryText) },
            confirmButton = {
                Text("Очистить", color = colors.red, modifier = Modifier.padding(12.dp).noRippleClickable {
                    showClearConfirmation = false
                    onClear()
                })
            },
            dismissButton = {
                Text("Отмена", color = colors.blue, modifier = Modifier.padding(12.dp).noRippleClickable { showClearConfirmation = false })
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String, colors: LosyashColors) {
    Text(title, color = colors.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
}

@Composable
private fun SettingsGroup(title: String, colors: LosyashColors, content: @Composable () -> Unit) {
    Column {
        SettingsSectionHeader(title, colors)
        IosCard(colors, radius = 15.dp) { content() }
    }
}

@Composable
private fun SettingsChoice(title: String, emoji: String, selected: Boolean, colors: LosyashColors, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().noRippleClickable(onClick).padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 20.sp)
        Spacer(Modifier.width(12.dp))
        Text(title, color = colors.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Outlined.Check, contentDescription = "Выбрано", tint = colors.blue, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CurrencyChip(code: String, selected: Boolean, colors: LosyashColors, onClick: () -> Unit) {
    Box(
        Modifier.clip(CircleShape)
            .background(if (selected) colors.blue else colors.secondaryCard)
            .noRippleClickable(onClick)
            .padding(horizontal = 15.dp, vertical = 9.dp)
    ) {
        Text(code, color = if (selected) Color.White else colors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingsAction(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, colors: LosyashColors, tint: Color = colors.blue, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().noRippleClickable(onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(title, color = if (tint == colors.red) colors.red else colors.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun IosSwitch(checked: Boolean, colors: LosyashColors, onCheckedChange: (Boolean) -> Unit) {
    val progress by animateFloatAsState(if (checked) 1f else 0f, label = "switch")
    Box(
        Modifier.size(width = 51.dp, height = 31.dp)
            .clip(CircleShape)
            .background(if (checked) colors.green else if (colors.isDark) Color(0xFF39393D) else Color(0xFFE5E5EA))
            .noRippleClickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.size(27.dp)
                .offsetCompat(x = (progress * 20f).dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(0.5.dp, Color.Black.copy(alpha = 0.07f), CircleShape)
        )
    }
}

private fun Modifier.offsetCompat(x: androidx.compose.ui.unit.Dp): Modifier = this.then(Modifier.padding(start = x))
