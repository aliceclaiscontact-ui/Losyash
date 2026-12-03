package com.losyash.app.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.Toast
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import android.util.Base64
import java.util.Locale
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.content.ContextCompat
import com.losyash.app.data.LocalReminderScheduler
import com.losyash.app.MainViewModel
import com.losyash.app.data.AppSettings
import com.losyash.app.data.BALANCE_DEPOSIT
import com.losyash.app.data.BALANCE_EXPENSE
import com.losyash.app.data.GOAL_DELETED
import com.losyash.app.data.GOAL_DEPOSIT
import com.losyash.app.data.GOAL_TRANSFER
import com.losyash.app.data.GOAL_TRANSFER_IN
import com.losyash.app.data.GOAL_WITHDRAW_RETURN
import com.losyash.app.data.GOAL_WITHDRAW_SPEND
import com.losyash.app.data.GoalEntity
import com.losyash.app.data.MoneyOperationEntity
import com.losyash.app.data.RepositorySnapshot
import com.losyash.app.data.THEME_DARK
import com.losyash.app.data.THEME_LIGHT
import com.losyash.app.data.THEME_SYSTEM
import com.losyash.app.ui.theme.LosyashColors
import com.losyash.app.ui.theme.LosyashTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class MainTab(val label: String) {
    SAVINGS("Копилки"), STATS("Статистика"), HISTORY("История"), SETTINGS("Настройки")
}

sealed interface SheetRoute {
    data object CreateGoal : SheetRoute
    data class EditGoal(val goal: GoalEntity) : SheetRoute
    data class Money(val kind: MoneySheetKind) : SheetRoute
}

sealed interface MoneySheetKind {
    data object BalanceDeposit : MoneySheetKind
    data object BalanceExpense : MoneySheetKind
    data class GoalDeposit(val goalId: Long) : MoneySheetKind
    data class GoalWithdraw(val goalId: Long) : MoneySheetKind
    data class GoalTransfer(val goalId: Long) : MoneySheetKind
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LosyashApp(viewModel: MainViewModel, settings: AppSettings) {
    val context = LocalContext.current
    val view = LocalView.current
    val uiState by viewModel.uiState.collectAsState()
    val message by viewModel.message.collectAsState()
    val dark = when (settings.theme) {
        THEME_DARK -> true
        THEME_LIGHT -> false
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    SideEffect {
        Locale.setDefault(Locale.forLanguageTag(settings.languageTag))
        val activity = view.context.findActivity()
        activity?.window?.let { window ->
            window.statusBarColor = if (dark) android.graphics.Color.BLACK else android.graphics.Color.rgb(242, 242, 247)
            window.navigationBarColor = if (dark) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    var tab by remember { mutableStateOf(MainTab.SAVINGS) }
    var selectedGoalId by remember { mutableStateOf<Long?>(null) }
    var sheetRoute by remember { mutableStateOf<SheetRoute?>(null) }
    var deleteCandidate by remember { mutableStateOf<GoalEntity?>(null) }
    BackHandler(enabled = selectedGoalId != null || tab != MainTab.SAVINGS) {
        if (selectedGoalId != null) selectedGoalId = null else tab = MainTab.SAVINGS
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(viewModel.backupJson()) }
                    ?: error("Не удалось открыть файл для записи")
            }.onSuccess {
                Toast.makeText(context, "Резервная копия сохранена", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, it.message ?: "Ошибка экспорта", Toast.LENGTH_LONG).show()
            }
        }
    }
    val remindersPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.setReminders(true)
            LocalReminderScheduler.schedule(context)
        } else {
            Toast.makeText(context, "Разрешение на уведомления не выдано", Toast.LENGTH_SHORT).show()
        }
    }
    val goalNotificationsPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.setGoalNotifications(true)
        else Toast.makeText(context, "Разрешение на уведомления не выдано", Toast.LENGTH_SHORT).show()
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("Не удалось прочитать файл")
            }.onSuccess(viewModel::completeImport).onFailure {
                Toast.makeText(context, it.message ?: "Ошибка восстановления", Toast.LENGTH_LONG).show()
            }
        }
    }

    var pickedPhotoBase64 by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            val source = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: error("Не удалось открыть изображение")
            val scale = minOf(1f, 1400f / maxOf(source.width, source.height).toFloat())
            val bitmap = if (scale < 1f) BitmapFactory.createScaledBitmap(source, (source.width * scale).toInt(), (source.height * scale).toInt(), true) else source
            ByteArrayOutputStream().use { output -> bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 84, output); Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP) }
        }.onSuccess { pickedPhotoBase64 = it }.onFailure { Toast.makeText(context, it.message ?: "Не удалось загрузить фото", Toast.LENGTH_LONG).show() }
    }

    LosyashTheme(dark = dark) { colors ->
        LaunchedEffect(settings.remindersEnabled) {
            if (settings.remindersEnabled) LocalReminderScheduler.schedule(context)
            else LocalReminderScheduler.cancel(context)
        }
        Box(Modifier.fillMaxSize().background(colors.background)) {
            if (!settings.welcomeCompleted) {
                WelcomeScreen(settings = settings, colors = colors, onLanguage = viewModel::setLanguageTag, onTheme = viewModel::setTheme, onCurrency = viewModel::setCurrency, onStart = viewModel::completeWelcome)
            } else {
                val selectedGoal = uiState.snapshot.goals.firstOrNull { it.id == selectedGoalId }
                Column(Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        AnimatedContent(
                            targetState = selectedGoal to tab,
                            modifier = Modifier.fillMaxSize().clipToBounds().background(colors.background),
                            transitionSpec = {
                                val push = spring<IntOffset>(dampingRatio = 0.825f, stiffness = Spring.StiffnessMediumLow)
                                when {
                                    initialState.first == null && targetState.first != null ->
                                        (slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(340, easing = androidx.compose.animation.core.FastOutSlowInEasing)) + fadeIn(tween(220))) togetherWith
                                            (slideOutHorizontally(targetOffsetX = { -it / 4 }, animationSpec = tween(340, easing = androidx.compose.animation.core.FastOutSlowInEasing)) + fadeOut(tween(200)))
                                    initialState.first != null && targetState.first == null ->
                                        (slideInHorizontally(initialOffsetX = { -it / 4 }, animationSpec = tween(340, easing = androidx.compose.animation.core.FastOutSlowInEasing)) + fadeIn(tween(220))) togetherWith
                                            (slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(340, easing = androidx.compose.animation.core.FastOutSlowInEasing)) + fadeOut(tween(200)))
                                    else -> fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                                }
                            },
                            label = "screen_transition"
                        ) { (goal, visibleTab) ->
                            if (goal != null) {
                                GoalDetailScreen(
                                    goal = goal,
                                    snapshot = uiState.snapshot,
                                    currency = settings.currency,
                                    colors = colors,
                                    onBack = { selectedGoalId = null },
                                    onEdit = { sheetRoute = SheetRoute.EditGoal(goal) },
                                    onDelete = { deleteCandidate = goal },
                                    onDeposit = { sheetRoute = SheetRoute.Money(MoneySheetKind.GoalDeposit(goal.id)) },
                                    onWithdraw = { sheetRoute = SheetRoute.Money(MoneySheetKind.GoalWithdraw(goal.id)) },
                                    onTransfer = { sheetRoute = SheetRoute.Money(MoneySheetKind.GoalTransfer(goal.id)) }
                                )
                            } else {
                                when (visibleTab) {
                                    MainTab.SAVINGS -> SavingsScreen(
                                        snapshot = uiState.snapshot,
                                        currency = settings.currency,
                                        colors = colors,
                                        onCreateGoal = { pickedPhotoBase64 = null; sheetRoute = SheetRoute.CreateGoal },
                                        onOpenGoal = { selectedGoalId = it },
                                        onDepositBalance = { sheetRoute = SheetRoute.Money(MoneySheetKind.BalanceDeposit) },
                                        onSpendBalance = { sheetRoute = SheetRoute.Money(MoneySheetKind.BalanceExpense) }
                                    )
                                    MainTab.STATS -> StatisticsScreen(uiState.snapshot, settings.currency, colors)
                                    MainTab.HISTORY -> HistoryScreen(uiState.snapshot.operations, settings.currency, colors)
                                    MainTab.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        colors = colors,
                                        onTheme = viewModel::setTheme,
                                        onCurrency = viewModel::setCurrency,
                                        onLanguage = viewModel::setLanguageTag,
                                        onReminders = { enabled ->
                                            if (!enabled) {
                                                viewModel.setReminders(false)
                                                LocalReminderScheduler.cancel(context)
                                            } else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                                remindersPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                viewModel.setReminders(true)
                                                LocalReminderScheduler.schedule(context)
                                            }
                                        },
                                        onGoalNotifications = { enabled ->
                                            if (!enabled) viewModel.setGoalNotifications(false)
                                            else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                                goalNotificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else viewModel.setGoalNotifications(true)
                                        },
                                        onExport = { exportLauncher.launch("Losyash-${dateStamp()}.losibkup") },
                                        onImport = { importLauncher.launch(arrayOf("application/octet-stream", "application/json", "text/json", "text/plain", "*/*")) },
                                        onClear = { deleteCandidate = null; sheetRoute = null; viewModel.clearAllData() }
                                    )
                                }
                            }
                        }
                    }
                    if (selectedGoalId == null) {
                        BottomNavigation(tab = tab, onSelect = { tab = it }, colors = colors)
                    }
                }
            }

            if (sheetRoute != null) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { sheetRoute = null },
                    sheetState = sheetState,
                    containerColor = colors.card,
                    contentColor = colors.text,
                    shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                    tonalElevation = 0.dp,
                    dragHandle = {
                        Box(
                            Modifier.padding(top = 10.dp, bottom = 8.dp)
                                .size(width = 36.dp, height = 5.dp)
                                .clip(CircleShape)
                                .background(if (colors.isDark) Color(0xFF636366) else Color(0xFFD1D1D6))
                        )
                    }
                ) {
                    when (val route = sheetRoute) {
                        SheetRoute.CreateGoal -> GoalFormSheet(
                            colors = colors,
                            currency = settings.currency,
                            initialPhotoBase64 = pickedPhotoBase64,
                            onPickPhoto = { photoPicker.launch(arrayOf("image/*")) },
                            onCancel = { sheetRoute = null },
                            onSave = { name, emoji, color, target, photo ->
                                viewModel.createGoal(name, emoji, color, target, photo)
                                pickedPhotoBase64 = null
                                sheetRoute = null
                            }
                        )
                        is SheetRoute.EditGoal -> GoalFormSheet(
                            existing = route.goal,
                            colors = colors,
                            currency = settings.currency,
                            initialPhotoBase64 = pickedPhotoBase64 ?: route.goal.photoBase64,
                            onPickPhoto = { photoPicker.launch(arrayOf("image/*")) },
                            onCancel = { sheetRoute = null },
                            onSave = { name, emoji, color, target, photo ->
                                viewModel.updateGoal(route.goal.id, name, emoji, color, target, photo)
                                pickedPhotoBase64 = null
                                sheetRoute = null
                            }
                        )
                        is SheetRoute.Money -> MoneySheet(
                            kind = route.kind,
                            snapshot = uiState.snapshot,
                            currency = settings.currency,
                            colors = colors,
                            onCancel = { sheetRoute = null },
                            onSubmit = { amount, note, returnToFree, destinationId ->
                                when (val kind = route.kind) {
                                    MoneySheetKind.BalanceDeposit -> viewModel.depositBalance(amount, note)
                                    MoneySheetKind.BalanceExpense -> viewModel.spendBalance(amount, note)
                                    is MoneySheetKind.GoalDeposit -> viewModel.depositGoal(kind.goalId, amount)
                                    is MoneySheetKind.GoalWithdraw -> viewModel.withdrawGoal(kind.goalId, amount, returnToFree)
                                    is MoneySheetKind.GoalTransfer -> destinationId?.let { viewModel.transfer(kind.goalId, it, amount) }
                                }
                                sheetRoute = null
                            }
                        )
                        null -> Unit
                    }
                }
            }

            if (deleteCandidate != null) {
                val goal = deleteCandidate!!
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { deleteCandidate = null },
                    containerColor = colors.card,
                    title = { Text("Удалить копилку?", color = colors.text, fontWeight = FontWeight.SemiBold) },
                    text = { Text("${goal.name}: ${formatMoney(goal.savedKopecks, settings.currency)} будут возвращены в свободные средства. Общий баланс не изменится.", color = colors.secondaryText) },
                    confirmButton = {
                        Text("Удалить", color = colors.red, modifier = Modifier.padding(12.dp).noRippleClickable {
                            viewModel.deleteGoal(goal.id)
                            selectedGoalId = null
                            deleteCandidate = null
                        })
                    },
                    dismissButton = {
                        Text("Отмена", color = colors.blue, modifier = Modifier.padding(12.dp).noRippleClickable { deleteCandidate = null })
                    }
                )
            }

            if (message != null) {
                LaunchedEffect(message) {
                    delay(2600)
                    viewModel.acknowledgeMessage()
                }
                Box(
                    Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (colors.isDark) Color(0xFF303033) else Color(0xFF303036))
                        .padding(horizontal = 16.dp, vertical = 13.dp)
                ) {
                    Text(message.orEmpty(), color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun dateStamp(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

@Composable
fun WelcomeScreen(
    settings: AppSettings,
    colors: LosyashColors,
    onLanguage: (String) -> Unit,
    onTheme: (String) -> Unit,
    onCurrency: (String) -> Unit,
    onStart: () -> Unit
) {
    var step by remember { mutableStateOf(0) }
    var showLanguages by remember { mutableStateOf(false) }
    val language = Locale.forLanguageTag(settings.languageTag)
    val currencies = listOf("RUB", "USD", "EUR", "KZT", "BYN", "GBP")
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (step == 0) {
            LosyashGlyph("globe", colors.blue, Modifier.size(64.dp))
            Spacer(Modifier.height(24.dp))
            Text("Выберите язык", color = colors.text, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            SecondaryButton(language.getDisplayName(language).replaceFirstChar { it.uppercase(language) }, colors, onClick = { showLanguages = true })
            Spacer(Modifier.height(12.dp))
            Text("Все доступные языки · native script", color = colors.secondaryText, fontSize = 13.sp)
        } else if (step == 1) {
            Box(Modifier.size(150.dp).clip(IosSquircle(38.dp)).background(colors.card), contentAlignment = Alignment.Center) {
                LosyashGlyph("target", colors.blue, Modifier.size(88.dp))
            }
            Spacer(Modifier.height(30.dp))
            Text("Добро пожаловать", color = colors.text, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("Твои цели. Твои накопления.", color = colors.text, fontSize = 23.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Начнём с нескольких настроек.", color = colors.secondaryText, fontSize = 16.sp, textAlign = TextAlign.Center)
        } else if (step == 2) {
            Text("Внешний вид", color = colors.text, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(22.dp))
            listOf("Светлая" to THEME_LIGHT, "Тёмная" to THEME_DARK, "Как в системе" to THEME_SYSTEM).forEach { (label, value) ->
                SettingsChoice(label, if (value == THEME_LIGHT) "sun" else if (value == THEME_DARK) "moon" else "device", settings.theme == value, colors) { onTheme(value) }
                Spacer(Modifier.height(7.dp))
            }
        } else {
            Text("Основная валюта", color = colors.text, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(22.dp))
            currencies.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { code -> CurrencyChip(code, settings.currency == code, colors) { onCurrency(code) } }
                }
                Spacer(Modifier.height(9.dp))
            }
            Caption("Курс автоматически не конвертируется.", colors)
        }
        Spacer(Modifier.height(42.dp))
        PrimaryButton(if (step == 3) "Начать" else "Продолжить", colors, onClick = { if (step == 3) onStart() else step++ })
        if (step > 0) {
            Spacer(Modifier.height(14.dp))
            Text("Назад", color = colors.blue, fontSize = 16.sp, modifier = Modifier.noRippleClickable { step-- })
        }
    }
    if (showLanguages) LanguagePickerDialog(settings.languageTag, colors, onDismiss = { showLanguages = false }, onSelect = { onLanguage(it); showLanguages = false })
}

@Composable
fun BottomNavigation(tab: MainTab, onSelect: (MainTab) -> Unit, colors: LosyashColors) {
    Column(Modifier.fillMaxWidth().background(colors.card).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))) {
        Hairline(colors)
        Row(
            Modifier.fillMaxWidth().height(49.dp).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { item ->
                val selected = item == tab
                val tint = if (selected) colors.blue else colors.secondaryText
                Column(
                    Modifier.weight(1f).fillMaxSize().noRippleClickable { onSelect(item) }.padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LosyashGlyph(
                        name = when (item) {
                            MainTab.SAVINGS -> "wallet"
                            MainTab.STATS -> "chart"
                            MainTab.HISTORY -> "history"
                            MainTab.SETTINGS -> "settings"
                        },
                        tint = tint,
                        modifier = Modifier.size(25.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(item.label, color = tint, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}
