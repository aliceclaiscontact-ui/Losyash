package com.losyash.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.BasicTextField
import java.util.Locale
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
    onLanguage: (String) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClear: () -> Unit
) {
    var showClearConfirmation by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var openedSection by remember { mutableStateOf<String?>(null) }
    val currencies = listOf("RUB", "USD", "EUR", "KZT", "BYN", "GBP")
    val locale = Locale.forLanguageTag(settings.languageTag)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            if (openedSection == null) {
                PageTitle("Настройки", colors)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.noRippleClickable { openedSection = null }.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        LosyashGlyph("chevron", colors.blue, Modifier.size(22.dp))
                    }
                    Text(openedSection!!, color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (openedSection == null) {
            item {
                SettingsSectionHeader("Основные", colors)
                IosCard(colors, radius = 12.dp) {
                    SettingsAction("Оформление", "sun", colors) { openedSection = "Оформление" }
                    Hairline(colors, Modifier.padding(start = 52.dp))
                    SettingsAction("Валюта", "money", colors) { openedSection = "Валюта" }
                    Hairline(colors, Modifier.padding(start = 52.dp))
                    SettingsAction("Язык", "globe", colors) { openedSection = "Язык" }
                    Hairline(colors, Modifier.padding(start = 52.dp))
                    SettingsAction("Уведомления", "bell", colors) { openedSection = "Уведомления" }
                }
            }
            item {
                SettingsSectionHeader("Данные", colors)
                IosCard(colors, radius = 12.dp) {
                    SettingsAction("Создать резервную копию", "download", colors) { onExport() }
                    Hairline(colors, Modifier.padding(start = 54.dp))
                    SettingsAction("Восстановить из копии", "upload", colors) { onImport() }
                    Hairline(colors, Modifier.padding(start = 54.dp))
                    SettingsAction("Очистить все данные", "trash", colors, tint = colors.red) { showClearConfirmation = true }
                }
            }
        } else when (openedSection) {
            "Оформление" -> item {
                IosCard(colors, radius = 12.dp) {
                    SettingsChoice("Светлая", "sun", settings.theme == THEME_LIGHT, colors) { onTheme(THEME_LIGHT) }
                    Hairline(colors, Modifier.padding(start = 16.dp))
                    SettingsChoice("Тёмная", "moon", settings.theme == THEME_DARK, colors) { onTheme(THEME_DARK) }
                    Hairline(colors, Modifier.padding(start = 16.dp))
                    SettingsChoice("Как в системе", "device", settings.theme == THEME_SYSTEM, colors) { onTheme(THEME_SYSTEM) }
                }
            }
            "Валюта" -> item {
                IosCard(colors, radius = 12.dp) {
                    Column(Modifier.padding(16.dp)) {
                        currencies.chunked(3).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                row.forEach { code -> CurrencyChip(code, settings.currency == code, colors) { onCurrency(code) } }
                            }
                            Spacer(Modifier.height(9.dp))
                        }
                        Caption("Выбор валюты меняет обозначение суммы. Автоматической конвертации курса нет.", colors)
                    }
                }
            }
            "Уведомления" -> item {
                IosCard(colors, radius = 12.dp) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Напоминания о накоплениях", color = colors.text, fontSize = 16.sp)
                            Caption("Ежедневное локальное напоминание в 20:00", colors)
                        }
                        IosSwitch(settings.remindersEnabled, colors, onReminders)
                    }
                    Hairline(colors, Modifier.padding(start = 16.dp))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Достижение цели", color = colors.text, fontSize = 16.sp)
                            Caption("Уведомлять, когда копилка достигает 100%", colors)
                        }
                        IosSwitch(settings.goalNotificationsEnabled, colors, onGoalNotifications)
                    }
                }
            }
            "Язык" -> item {
                IosCard(colors, radius = 12.dp) {
                    SettingsAction(locale.getDisplayName(locale).replaceFirstChar { it.uppercase(locale) }, "globe", colors) { showLanguagePicker = true }
                }
            }
        }
    }

    if (showLanguagePicker) LanguagePickerDialog(settings.languageTag, colors, onDismiss = { showLanguagePicker = false }, onSelect = { onLanguage(it); showLanguagePicker = false })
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
    var expanded by remember(title) { mutableStateOf(title == "Данные") }
    Column {
        Row(Modifier.fillMaxWidth().noRippleClickable { expanded = !expanded }.padding(start = 4.dp, end = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title.uppercase(), color = colors.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            LosyashGlyph(if (expanded) "down" else "chevron", colors.secondaryText, Modifier.size(16.dp))
        }
        AnimatedVisibility(visible = expanded) { IosCard(colors, radius = 12.dp) { content() } }
    }
}

@Composable
fun SettingsChoice(title: String, icon: String, selected: Boolean, colors: LosyashColors, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().noRippleClickable(onClick).padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        LosyashGlyph(icon, colors.secondaryText, Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = colors.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (selected) LosyashGlyph("check", colors.blue, Modifier.size(20.dp))
    }
}

@Composable
fun CurrencyChip(code: String, selected: Boolean, colors: LosyashColors, onClick: () -> Unit) {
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
private fun SettingsAction(title: String, icon: String, colors: LosyashColors, tint: Color = colors.blue, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().noRippleClickable(onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        LosyashGlyph(icon, tint, Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(title, color = if (tint == colors.red) colors.red else colors.text, fontSize = 16.sp, modifier = Modifier.weight(1f))
        LosyashGlyph("chevron", colors.secondaryText, Modifier.size(18.dp))
    }
}

@Composable
private fun IosSwitch(checked: Boolean, colors: LosyashColors, onCheckedChange: (Boolean) -> Unit) {
    val progress by animateFloatAsState(if (checked) 1f else 0f, animationSpec = spring(dampingRatio = 0.825f, stiffness = Spring.StiffnessMediumLow), label = "switch")
    Box(
        Modifier.size(width = 51.dp, height = 31.dp)
            .clip(CircleShape)
            .background(if (checked) colors.green else if (colors.isDark) Color(0x5C787880) else Color(0x29787880))
            .noRippleClickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.offset(x = (progress * 20f).dp)
                .size(27.dp)
                .clip(CircleShape)
                .shadow(1.dp, CircleShape)
                .background(Color.White)
                .border(0.5.dp, Color.Black.copy(alpha = 0.07f), CircleShape)
        )
    }
}

@Composable
fun LanguagePickerDialog(selectedTag: String, colors: LosyashColors, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val locales = remember {
        Locale.getAvailableLocales().filter { it.language.isNotBlank() && it.language != "und" && it.country.isBlank() }
            .distinctBy { it.language }.sortedBy { it.getDisplayName(it) }
    }
    val filtered = locales.filter { it.getDisplayName(it).contains(query, ignoreCase = true) || it.language.contains(query, ignoreCase = true) }
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.card).padding(16.dp)) {
            Text("Язык", color = colors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            BasicTextField(query, { query = it }, Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.secondaryCard).padding(12.dp), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = colors.text, fontSize = 16.sp), decorationBox = { inner -> Box { if (query.isEmpty()) Text("Поиск языка", color = colors.secondaryText); inner() } })
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 480.dp)) {
                items(filtered, key = { it.toLanguageTag() }) { locale ->
                    Row(Modifier.fillMaxWidth().noRippleClickable { onSelect(locale.toLanguageTag()) }.padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(locale.getDisplayName(locale).replaceFirstChar { it.uppercase(locale) }, color = colors.text, modifier = Modifier.weight(1f), fontSize = 16.sp)
                        if (locale.toLanguageTag() == selectedTag) LosyashGlyph("check", colors.blue, Modifier.size(20.dp))
                    }
                    Hairline(colors)
                }
            }
        }
    }
}
