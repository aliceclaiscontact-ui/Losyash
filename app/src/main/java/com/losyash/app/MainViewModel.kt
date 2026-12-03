package com.losyash.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.losyash.app.data.AppSettings
import com.losyash.app.data.LocalReminderScheduler
import com.losyash.app.data.BackupCodec
import com.losyash.app.data.RepositorySnapshot
import com.losyash.app.data.THEME_DARK
import com.losyash.app.data.THEME_LIGHT
import com.losyash.app.data.THEME_SYSTEM
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LosyashApplication
    private val repository = app.repository
    private val settingsStore = app.settingsStore

    val uiState: StateFlow<LosyashUiState> = combine(
        repository.snapshot,
        settingsStore.settings
    ) { snapshot, settings -> LosyashUiState(snapshot, settings) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LosyashUiState(RepositorySnapshot(com.losyash.app.data.WalletEntity(), emptyList(), emptyList()), AppSettings())
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { repository.initialize() }
                .onFailure { _message.value = it.message ?: "Не удалось открыть хранилище" }
        }
    }

    fun acknowledgeMessage() { _message.value = null }
    fun completeWelcome() = launchSafe { settingsStore.completeWelcome() }
    fun setTheme(theme: String) = launchSafe { settingsStore.setTheme(theme) }
    fun setCurrency(currency: String) = launchSafe { settingsStore.setCurrency(currency) }
    fun setLanguageTag(tag: String) = launchSafe { settingsStore.setLanguageTag(tag) }
    fun setReminders(enabled: Boolean) = launchSafe { settingsStore.setRemindersEnabled(enabled) }
    fun setGoalNotifications(enabled: Boolean) = launchSafe { settingsStore.setGoalNotificationsEnabled(enabled) }

    fun createGoal(name: String, emoji: String, color: String, target: Long, photoBase64: String? = null) = launchSafe {
        repository.createGoal(name, emoji, color, target, photoBase64)
        _message.value = "Копилка создана"
    }

    fun updateGoal(id: Long, name: String, emoji: String, color: String, target: Long, photoBase64: String? = null) = launchSafe {
        repository.updateGoal(id, name, emoji, color, target, photoBase64)
        _message.value = "Изменения сохранены"
    }

    fun deleteGoal(id: Long) = launchSafe {
        repository.deleteGoal(id)
        _message.value = "Копилка удалена. Остаток возвращён в свободные средства"
    }

    fun depositBalance(amount: Long, note: String) = launchSafe {
        repository.depositToBalance(amount, note)
        _message.value = "Баланс пополнен"
    }

    fun spendBalance(amount: Long, note: String) = launchSafe {
        repository.spendFromFreeBalance(amount, note)
        _message.value = "Расход записан"
    }

    fun depositGoal(id: Long, amount: Long) = launchSafe {
        val oldGoal = uiState.value.snapshot.goals.firstOrNull { it.id == id }
        repository.depositToGoal(id, amount)
        val reachesTarget = oldGoal != null && oldGoal.savedKopecks < oldGoal.targetKopecks &&
            oldGoal.savedKopecks + amount >= oldGoal.targetKopecks
        if (reachesTarget && uiState.value.settings.goalNotificationsEnabled) {
            LocalReminderScheduler.showGoalReached(getApplication(), oldGoal!!.name)
        }
        _message.value = "Копилка пополнена"
    }

    fun withdrawGoal(id: Long, amount: Long, returnToFree: Boolean) = launchSafe {
        repository.withdrawFromGoal(id, amount, returnToFree)
        _message.value = if (returnToFree) "Деньги возвращены в свободные средства" else "Списание записано"
    }

    fun transfer(fromId: Long, toId: Long, amount: Long) = launchSafe {
        repository.transferBetweenGoals(fromId, toId, amount)
        _message.value = "Деньги перемещены"
    }

    fun completeImport(json: String) = launchSafe {
        val data = BackupCodec.decode(json)
        repository.replaceAll(data.wallet, data.goals, data.operations)
        _message.value = "Резервная копия восстановлена"
    }

    fun backupJson(): String = BackupCodec.encode(uiState.value.snapshot)

    fun clearAllData() = launchSafe {
        repository.clearAll()
        LocalReminderScheduler.cancel(getApplication())
        settingsStore.resetAll()
        _message.value = "Данные очищены"
    }

    private fun launchSafe(block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }.onFailure { error ->
                _message.value = error.message?.takeIf { it.isNotBlank() } ?: "Не удалось выполнить операцию"
            }
        }
    }
}

data class LosyashUiState(
    val snapshot: RepositorySnapshot,
    val settings: AppSettings
)
