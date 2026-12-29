package com.remping.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.remping.app.RemPingApplication
import com.remping.app.data.CompletionHistoryEntity
import com.remping.app.data.CompletionOutcome
import com.remping.app.data.RecurrenceEngine
import com.remping.app.data.RecurrenceType
import com.remping.app.data.ReminderCategory
import com.remping.app.data.ReminderEntity
import com.remping.app.data.ReminderSortOrder
import com.remping.app.data.ThemeMode
import com.remping.app.data.TimelineBucket
import com.remping.app.data.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReminderListFilter(val label: String) {
    ALL("All"),
    BILLS("Bills"),
    PEOPLE("People"),
    TASKS("Tasks"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    OVERDUE("Overdue")
}

data class RemPingUiState(
    val isPreferencesLoaded: Boolean = false,
    val allReminders: List<ReminderEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val dueSoonCount: Int = 0,
    val dueThisWeekCount: Int = 0,
    val dueThisMonthCount: Int = 0,
    val overdueReminders: List<ReminderEntity> = emptyList(),
    val todayReminders: List<ReminderEntity> = emptyList(),
    val importantReminders: List<ReminderEntity> = emptyList(),
    val upcomingReminders: List<ReminderEntity> = emptyList(),
    val timelineGroups: Map<TimelineBucket, List<ReminderEntity>> = emptyMap(),
    val peopleReminders: List<ReminderEntity> = emptyList(),
    val listFilter: ReminderListFilter = ReminderListFilter.ALL,
    val searchQuery: String = "",
    val filteredListReminders: List<ReminderEntity> = emptyList()
)

sealed class RemPingUiEvent {
    data class ShowUndoSnackbar(
        val message: String,
        val previousState: ReminderEntity
    ) : RemPingUiEvent()

    data class ShowMessage(val message: String) : RemPingUiEvent()
}

class RemPingViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RemPingApplication
    private val repository = app.repository
    private val prefsRepo = app.preferencesRepository

    private val listFilter = MutableStateFlow(ReminderListFilter.ALL)
    private val searchQuery = MutableStateFlow("")

    private val _events = MutableSharedFlow<RemPingUiEvent>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<RemPingUiState> = combine(
        repository.observeAll(),
        prefsRepo.preferences,
        listFilter,
        searchQuery
    ) { all, prefs, filter, query ->
        val now = System.currentTimeMillis()
        val active = all.filter { !it.isCompleted }

        val overdue = active.filter { RecurrenceEngine.isOverdue(it, now) }
        val today = active.filter {
            !RecurrenceEngine.isOverdue(it, now) && RecurrenceEngine.daysUntil(it.dueDateMillis, now) == 0L
        }
        val dueSoon = active.count { RecurrenceEngine.daysUntil(it.dueDateMillis, now) <= 2 }
        val dueWeek = active.count { RecurrenceEngine.daysUntil(it.dueDateMillis, now) in 0..7 }
        val dueMonth = active.count { RecurrenceEngine.daysUntil(it.dueDateMillis, now) in 0..30 }

        val important = active.filter { it.isImportant }.sortedBy { it.dueDateMillis }
        val upcoming = active
            .filter { RecurrenceEngine.daysUntil(it.dueDateMillis, now) > 0 }
            .sortedBy { it.dueDateMillis }

        val timelineGrouped = active
            .sortedBy { it.dueDateMillis }
            .groupBy { RecurrenceEngine.timelineBucket(it.dueDateMillis, now) }

        val people = active
            .filter { it.category == ReminderCategory.BIRTHDAY || it.category == ReminderCategory.ANNIVERSARY }
            .sortedBy { it.dueDateMillis }

        val filtered = all
            .filter { item ->
                when (filter) {
                    ReminderListFilter.ALL -> !item.isCompleted
                    ReminderListFilter.BILLS -> !item.isCompleted && item.category == ReminderCategory.BILL
                    ReminderListFilter.PEOPLE -> !item.isCompleted && (
                        item.category == ReminderCategory.BIRTHDAY ||
                            item.category == ReminderCategory.ANNIVERSARY
                        )
                    ReminderListFilter.TASKS -> !item.isCompleted && (
                        item.category == ReminderCategory.TASK ||
                            item.category == ReminderCategory.ONE_TIME ||
                            item.category == ReminderCategory.FUTURE_ACTIVITY
                        )
                    ReminderListFilter.UPCOMING -> !item.isCompleted && RecurrenceEngine.daysUntil(item.dueDateMillis, now) > 0
                    ReminderListFilter.COMPLETED -> item.isCompleted
                    ReminderListFilter.OVERDUE -> RecurrenceEngine.isOverdue(item, now)
                }
            }
            .filter { item ->
                if (query.isBlank()) true
                else item.title.contains(query, ignoreCase = true) ||
                    item.notes.contains(query, ignoreCase = true) ||
                    item.personName.contains(query, ignoreCase = true) ||
                    item.category.displayName.contains(query, ignoreCase = true)
            }
            .let { items ->
                when (prefs.sortOrder) {
                    ReminderSortOrder.DUE_DATE -> items.sortedBy { it.dueDateMillis }
                    ReminderSortOrder.CATEGORY -> items.sortedBy { it.category.ordinal }
                    ReminderSortOrder.TITLE -> items.sortedBy { it.title.lowercase() }
                }
            }

        RemPingUiState(
            isPreferencesLoaded = true,
            allReminders = all,
            preferences = prefs,
            dueSoonCount = dueSoon,
            dueThisWeekCount = dueWeek,
            dueThisMonthCount = dueMonth,
            overdueReminders = overdue,
            todayReminders = today,
            importantReminders = important,
            upcomingReminders = upcoming,
            timelineGroups = timelineGrouped,
            peopleReminders = people,
            listFilter = filter,
            searchQuery = query,
            filteredListReminders = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RemPingUiState()
    )

    fun observeReminder(id: Long): Flow<ReminderEntity?> = repository.observeById(id)

    fun observeHistory(id: Long): Flow<List<CompletionHistoryEntity>> =
        repository.observeHistoryForReminder(id)

    fun setListFilter(filter: ReminderListFilter) {
        listFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setSortOrder(order: ReminderSortOrder) {
        viewModelScope.launch { prefsRepo.setSortOrder(order) }
    }

    fun setTimelineCompactMode(compact: Boolean) {
        viewModelScope.launch { prefsRepo.setTimelineCompactMode(compact) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { prefsRepo.setUserName(name) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDefaultCurrency(currency: String) {
        viewModelScope.launch { prefsRepo.setDefaultCurrency(currency) }
    }

    fun setDefaultReminderTime(hour: Int, minute: Int = 0) {
        viewModelScope.launch { prefsRepo.setDefaultReminderTime(hour, minute) }
    }

    fun completeOfflineOnboarding(name: String) {
        viewModelScope.launch { prefsRepo.completeOfflineOnboarding(name) }
    }

    fun reopenOnboarding() {
        viewModelScope.launch { prefsRepo.reopenOnboarding() }
    }

    fun observeRecentHistory(): Flow<List<CompletionHistoryEntity>> =
        repository.observeRecentHistory()

    fun saveReminder(
        editingId: Long?,
        title: String,
        category: ReminderCategory,
        dueDateMillis: Long,
        recurrence: RecurrenceType,
        customInterval: Int,
        amount: Double?,
        currencySymbol: String,
        isAutoPay: Boolean,
        isImportant: Boolean,
        leadMinutes: Int,
        personName: String,
        relationship: String,
        milestoneYear: Int?,
        notes: String,
        editSingleOccurrenceOnly: Boolean = false,
        originalForOccurrenceEdit: ReminderEntity? = null
    ) {
        viewModelScope.launch {
            val entity = ReminderEntity(
                id = editingId ?: 0L,
                title = title,
                category = category,
                dueDateMillis = dueDateMillis,
                recurrence = recurrence,
                customInterval = customInterval.coerceAtLeast(1),
                amount = amount,
                currencySymbol = currencySymbol,
                isAutoPay = isAutoPay,
                isImportant = isImportant,
                leadMinutes = leadMinutes,
                personName = personName.trim(),
                relationship = relationship.trim(),
                milestoneYear = milestoneYear,
                notes = notes.trim(),
                isCompleted = false
            )
            if (editSingleOccurrenceOnly && originalForOccurrenceEdit != null) {
                repository.editSingleOccurrence(originalForOccurrenceEdit, entity)
                _events.emit(RemPingUiEvent.ShowMessage("Updated this occurrence & preserved series"))
            } else {
                repository.upsert(entity)
                _events.emit(RemPingUiEvent.ShowMessage(if (editingId == null) "Reminder saved" else "Reminder updated"))
            }
        }
    }

    fun completeOrAdvance(reminder: ReminderEntity) {
        viewModelScope.launch {
            when (val outcome = repository.completeOrAdvance(reminder)) {
                is CompletionOutcome.CompletedOneTime -> {
                    _events.emit(
                        RemPingUiEvent.ShowUndoSnackbar(
                            message = "\"${reminder.title}\" completed",
                            previousState = outcome.previous
                        )
                    )
                }
                is CompletionOutcome.AdvancedRecurring -> {
                    val nextText = RecurrenceEngine.formatCountdown(outcome.updated.dueDateMillis)
                    _events.emit(
                        RemPingUiEvent.ShowUndoSnackbar(
                            message = "${reminder.title} → next cycle ($nextText)",
                            previousState = outcome.previous
                        )
                    )
                }
            }
        }
    }

    fun restore(previous: ReminderEntity) {
        viewModelScope.launch { repository.restore(previous) }
    }

    fun snooze(id: Long, minutes: Int = 60) {
        viewModelScope.launch {
            repository.snooze(id, minutes)
            _events.emit(RemPingUiEvent.ShowMessage("Snoozed for ${if (minutes >= 60) "${minutes / 60}h" else "${minutes}m"}"))
        }
    }

    fun delete(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.delete(reminder)
            _events.emit(RemPingUiEvent.ShowMessage("Reminder deleted"))
        }
    }
}
