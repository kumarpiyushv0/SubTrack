package com.example.subtrack.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.subtrack.data.backup.BackupSerializer
import com.example.subtrack.data.backup.ImportMode
import com.example.subtrack.data.backup.ParsedBackup
import com.example.subtrack.data.datastore.SettingsRepository
import com.example.subtrack.data.repository.SubscriptionRepository
import com.example.subtrack.domain.billing.BillingCalculator
import com.example.subtrack.domain.billing.CurrencyFormatter
import com.example.subtrack.domain.billing.NextBillingDateCalculator
import com.example.subtrack.domain.billing.SpendTotals
import com.example.subtrack.domain.model.BillingIntervalUnit
import com.example.subtrack.domain.model.BillingPreset
import com.example.subtrack.domain.model.Category
import com.example.subtrack.domain.model.DashboardPeriod
import com.example.subtrack.domain.model.Subscription
import com.example.subtrack.domain.model.SubscriptionStatus
import com.example.subtrack.domain.model.ThemeMode
import com.example.subtrack.domain.model.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class SubscriptionSortOption(val label: String) {
    NEXT_RENEWAL("Next renewal"),
    HIGHEST_AMOUNT("Highest amount"),
    LOWEST_AMOUNT("Lowest amount"),
    ALPHABETICAL("Alphabetical"),
    RECENTLY_ADDED("Recently added"),
}

data class SubscriptionsFilterState(
    val searchQuery: String = "",
    val selectedStatus: SubscriptionStatus? = null,
    val selectedCategoryId: String? = null,
    val sortOption: SubscriptionSortOption = SubscriptionSortOption.NEXT_RENEWAL,
)

data class CategorySpendSummary(
    val category: Category,
    val monthlyMinor: Long,
    val subscriptionCount: Int,
    val shareFraction: Float,
)

data class MainUiState(
    val isLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    val subscriptions: List<Subscription> = emptyList(),
    val categories: List<Category> = emptyList(),
    val totals: SpendTotals = SpendTotals("INR", 0L, 0L, 0, 0, 0, emptyMap()),
    val upcoming7Days: List<Subscription> = emptyList(),
    val upcoming30Days: List<Subscription> = emptyList(),
    val trialsEndingSoon: List<Subscription> = emptyList(),
    val dueForReview: List<Subscription> = emptyList(),
    val categoryBreakdown: List<CategorySpendSummary> = emptyList(),
    val hasSampleData: Boolean = false,
)

class MainViewModel(
    private val repository: SubscriptionRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        repository.observeSubscriptions(),
        repository.observeCategories(),
        settingsRepository.settings,
    ) { subs, cats, settings ->
        val today = LocalDate.now()
        val totals = BillingCalculator.calculateTotals(subs, settings.reportingCurrency)

        val activeOrTrial = subs.filter {
            it.status == SubscriptionStatus.ACTIVE ||
                it.status == SubscriptionStatus.TRIAL ||
                it.status == SubscriptionStatus.NEEDS_REVIEW
        }

        val upcoming7 = activeOrTrial
            .filter {
                val days = NextBillingDateCalculator.daysUntil(it.nextBillingDate, today)
                days in 0..7
            }
            .sortedBy { it.nextBillingDate }

        val upcoming30 = activeOrTrial
            .filter {
                val days = NextBillingDateCalculator.daysUntil(it.nextBillingDate, today)
                days in 0..30
            }
            .sortedBy { it.nextBillingDate }

        val trialsSoon = subs
            .filter { it.status == SubscriptionStatus.TRIAL }
            .sortedBy { it.trialEndDate ?: it.nextBillingDate }

        val dueReview = subs.filter {
            it.status == SubscriptionStatus.NEEDS_REVIEW ||
                ((it.status == SubscriptionStatus.ACTIVE || it.status == SubscriptionStatus.TRIAL) &&
                    it.nextBillingDate.isBefore(today))
        }

        val reportingActive = subs.filter {
            (it.status == SubscriptionStatus.ACTIVE || it.status == SubscriptionStatus.NEEDS_REVIEW) &&
                it.currencyCode.equals(settings.reportingCurrency, ignoreCase = true)
        }
        val totalMonthly = reportingActive.sumOf { BillingCalculator.monthlyEquivalentMinor(it) }
        val catMap = cats.associateBy { it.id }
        val groupedByCat = reportingActive.groupBy { it.categoryId ?: "other" }
        val breakdown = groupedByCat.mapNotNull { (catId, list) ->
            val cat = catMap[catId] ?: cats.firstOrNull { it.id == "other" } ?: return@mapNotNull null
            val sumMonthly = list.sumOf { BillingCalculator.monthlyEquivalentMinor(it) }
            val share = if (totalMonthly > 0L) sumMonthly.toFloat() / totalMonthly.toFloat() else 0f
            CategorySpendSummary(
                category = cat,
                monthlyMinor = sumMonthly,
                subscriptionCount = list.size,
                shareFraction = share,
            )
        }.sortedByDescending { it.monthlyMinor }

        MainUiState(
            isLoading = false,
            settings = settings,
            subscriptions = subs,
            categories = cats,
            totals = totals,
            upcoming7Days = upcoming7,
            upcoming30Days = upcoming30,
            trialsEndingSoon = trialsSoon,
            dueForReview = dueReview,
            categoryBreakdown = breakdown,
            hasSampleData = subs.any { it.isSample },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private val _pendingImport = MutableStateFlow<ParsedBackup?>(null)
    val pendingImport: StateFlow<ParsedBackup?> = _pendingImport.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _subscriptionsFilter = MutableStateFlow(SubscriptionsFilterState())
    val subscriptionsFilter: StateFlow<SubscriptionsFilterState> = _subscriptionsFilter.asStateFlow()

    fun updateSearchQuery(query: String) {
        _subscriptionsFilter.update { it.copy(searchQuery = query) }
    }

    fun setStatusFilter(status: SubscriptionStatus?) {
        _subscriptionsFilter.update { it.copy(selectedStatus = status) }
    }

    fun setCategoryFilter(categoryId: String?) {
        _subscriptionsFilter.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun setSortOption(sortOption: SubscriptionSortOption) {
        _subscriptionsFilter.update { it.copy(sortOption = sortOption) }
    }

    fun clearSubscriptionFilters() {
        _subscriptionsFilter.value = SubscriptionsFilterState()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun completeOnboarding(currencyCode: String, withSampleData: Boolean) {
        viewModelScope.launch {
            settingsRepository.setReportingCurrency(currencyCode)
            if (withSampleData) {
                repository.seedSampleData(currencyCode)
            }
            settingsRepository.setOnboardingCompleted(true)
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            repository.seedSampleData(uiState.value.settings.reportingCurrency)
            _statusMessage.value = "Sample subscriptions added"
        }
    }

    fun clearSampleData() {
        viewModelScope.launch {
            repository.clearSampleData()
            _statusMessage.value = "Sample data removed"
        }
    }

    fun updateStatus(id: String, status: SubscriptionStatus) {
        viewModelScope.launch {
            repository.updateStatus(id, status)
        }
    }

    fun confirmRenewal(id: String) {
        viewModelScope.launch {
            repository.confirmRenewal(id)
            _statusMessage.value = "Renewal confirmed and next date updated"
        }
    }

    fun convertTrialToPaid(id: String) {
        viewModelScope.launch {
            repository.convertTrialToPaid(id)
            _statusMessage.value = "Trial converted to active subscription"
        }
    }

    fun deleteSubscription(id: String) {
        viewModelScope.launch {
            repository.deleteSubscription(id)
            _statusMessage.value = "Subscription deleted"
        }
    }

    fun addCustomCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCustomCategory(name)
            _statusMessage.value = "Category \"$name\" added"
        }
    }

    fun setReportingCurrency(code: String) {
        viewModelScope.launch { settingsRepository.setReportingCurrency(code) }
    }

    fun setDefaultReminderLeadDays(days: Int?) {
        viewModelScope.launch { settingsRepository.setDefaultReminderLeadDays(days) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNotificationsEnabled(enabled) }
    }

    fun setDashboardPeriod(period: DashboardPeriod) {
        viewModelScope.launch { settingsRepository.setDashboardPeriod(period) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    suspend fun buildBackupJson(): String {
        val subs = repository.getAllOnce()
        val cats = repository.getAllCategoriesOnce()
        return BackupSerializer.exportToJson(subs, cats)
    }

    fun prepareImport(rawJson: String) {
        BackupSerializer.parseAndValidate(rawJson)
            .onSuccess { parsed -> _pendingImport.value = parsed }
            .onFailure { err ->
                _statusMessage.value = err.message ?: "Invalid backup file"
            }
    }

    fun cancelImport() {
        _pendingImport.value = null
    }

    fun confirmImport(mode: ImportMode) {
        val parsed = _pendingImport.value ?: return
        _pendingImport.value = null
        viewModelScope.launch {
            when (mode) {
                ImportMode.REPLACE -> repository.replaceAllData(parsed.subscriptions, parsed.categories)
                ImportMode.MERGE -> repository.mergeData(parsed.subscriptions, parsed.categories)
            }
            _statusMessage.value = "Restored ${parsed.subscriptions.size} subscriptions"
        }
    }

    fun deleteAllLocalData() {
        viewModelScope.launch {
            repository.deleteAllData()
            settingsRepository.resetDefaults()
            settingsRepository.setOnboardingCompleted(true)
            _statusMessage.value = "All local data deleted"
        }
    }
}

data class SubscriptionFormState(
    val editingId: String? = null,
    val name: String = "",
    val amountInput: String = "",
    val currencyCode: String = "INR",
    val preset: BillingPreset = BillingPreset.MONTHLY,
    val customIntervalUnit: BillingIntervalUnit = BillingIntervalUnit.MONTH,
    val customIntervalCount: String = "2",
    val nextBillingDate: LocalDate = LocalDate.now().plusMonths(1),
    val categoryId: String = "entertainment",
    val paymentMethodLabel: String = "",
    val isTrial: Boolean = false,
    val trialEndDate: LocalDate = LocalDate.now().plusDays(14),
    val expectedFirstChargeInput: String = "",
    val reminderLeadDays: Int? = 3,
    val notes: String = "",
    val websiteUrl: String = "",
    val nameError: String? = null,
    val amountError: String? = null,
    val customCountError: String? = null,
    val duplicateNameWarning: Boolean = false,
    val isSaving: Boolean = false,
)

class SubscriptionFormViewModel(
    private val repository: SubscriptionRepository,
) : ViewModel() {

    private val _form = MutableStateFlow(SubscriptionFormState())
    val form: StateFlow<SubscriptionFormState> = _form.asStateFlow()

    private var existingCreatedAt: Instant = Instant.now()
    private var existingStatus: SubscriptionStatus = SubscriptionStatus.ACTIVE

    fun loadForCreate(defaultCurrency: String, defaultLeadDays: Int?, preselectedCategoryId: String?) {
        existingCreatedAt = Instant.now()
        existingStatus = SubscriptionStatus.ACTIVE
        _form.value = SubscriptionFormState(
            currencyCode = defaultCurrency,
            reminderLeadDays = defaultLeadDays,
            categoryId = preselectedCategoryId ?: "entertainment",
        )
    }

    fun loadForEdit(subscription: Subscription) {
        existingCreatedAt = subscription.createdAt
        existingStatus = subscription.status
        val preset = BillingPreset.from(subscription.intervalUnit, subscription.intervalCount)
        _form.value = SubscriptionFormState(
            editingId = subscription.id,
            name = subscription.name,
            amountInput = CurrencyFormatter.toMajorInputString(subscription.amountMinor, subscription.currencyCode),
            currencyCode = subscription.currencyCode,
            preset = preset,
            customIntervalUnit = subscription.intervalUnit,
            customIntervalCount = subscription.intervalCount.toString(),
            nextBillingDate = subscription.nextBillingDate,
            categoryId = subscription.categoryId ?: "other",
            paymentMethodLabel = subscription.paymentMethodLabel.orEmpty(),
            isTrial = subscription.status == SubscriptionStatus.TRIAL,
            trialEndDate = subscription.trialEndDate ?: subscription.nextBillingDate,
            expectedFirstChargeInput = subscription.expectedFirstChargeMinor?.let {
                CurrencyFormatter.toMajorInputString(it, subscription.currencyCode)
            }.orEmpty(),
            reminderLeadDays = subscription.reminderLeadDays,
            notes = subscription.notes.orEmpty(),
            websiteUrl = subscription.websiteUrl.orEmpty(),
        )
    }

    fun updateName(value: String, existingSubscriptions: List<Subscription>) {
        val dup = existingSubscriptions.any {
            it.id != _form.value.editingId &&
                it.status != SubscriptionStatus.ARCHIVED &&
                it.status != SubscriptionStatus.CANCELLED &&
                it.name.equals(value.trim(), ignoreCase = true)
        }
        _form.update { it.copy(name = value, nameError = null, duplicateNameWarning = dup) }
    }

    fun updateAmount(value: String) = _form.update { it.copy(amountInput = value, amountError = null) }
    fun updateCurrency(code: String) = _form.update { it.copy(currencyCode = code) }
    fun updatePreset(preset: BillingPreset) = _form.update { it.copy(preset = preset) }
    fun updateCustomUnit(unit: BillingIntervalUnit) = _form.update { it.copy(customIntervalUnit = unit) }
    fun updateCustomCount(value: String) = _form.update { it.copy(customIntervalCount = value, customCountError = null) }
    fun updateNextBillingDate(date: LocalDate) = _form.update { it.copy(nextBillingDate = date) }
    fun updateCategory(categoryId: String) = _form.update { it.copy(categoryId = categoryId) }
    fun updatePaymentLabel(label: String) = _form.update { it.copy(paymentMethodLabel = label) }
    fun updateTrialEnabled(enabled: Boolean) = _form.update {
        it.copy(
            isTrial = enabled,
            amountInput = if (enabled && it.amountInput.isBlank()) "0" else it.amountInput,
            amountError = null,
        )
    }

    fun updateTrialEndDate(date: LocalDate) = _form.update { it.copy(trialEndDate = date, nextBillingDate = date) }
    fun updateExpectedFirstCharge(value: String) = _form.update { it.copy(expectedFirstChargeInput = value) }
    fun updateReminderLeadDays(days: Int?) = _form.update { it.copy(reminderLeadDays = days) }
    fun updateNotes(value: String) = _form.update { it.copy(notes = value) }
    fun updateWebsiteUrl(value: String) = _form.update { it.copy(websiteUrl = value) }

    fun save(onSuccess: () -> Unit) {
        val state = _form.value
        val trimmedName = state.name.trim()
        val parsedAmount = CurrencyFormatter.toMinorUnits(state.amountInput, state.currencyCode)
        val unit = if (state.preset == BillingPreset.CUSTOM) state.customIntervalUnit else state.preset.unit
        val count = if (state.preset == BillingPreset.CUSTOM) {
            state.customIntervalCount.toIntOrNull()
        } else {
            state.preset.count
        }

        var hasError = false
        var nameErr: String? = null
        var amountErr: String? = null
        var countErr: String? = null

        if (trimmedName.isEmpty()) {
            nameErr = "Service name is required"
            hasError = true
        }
        if (parsedAmount == null || (!state.isTrial && parsedAmount <= 0L)) {
            amountErr = if (state.isTrial) "Enter 0 or a valid amount" else "Enter an amount greater than 0"
            hasError = true
        }
        if (count == null || count <= 0) {
            countErr = "Enter a valid positive interval"
            hasError = true
        }

        if (hasError) {
            _form.update {
                it.copy(nameError = nameErr, amountError = amountErr, customCountError = countErr)
            }
            return
        }

        _form.update { it.copy(isSaving = true) }
        val expectedPaidMinor = if (state.isTrial) {
            CurrencyFormatter.toMinorUnits(state.expectedFirstChargeInput, state.currencyCode)
        } else {
            null
        }
        val targetStatus = when {
            state.isTrial -> SubscriptionStatus.TRIAL
            state.editingId != null && existingStatus != SubscriptionStatus.TRIAL -> existingStatus
            else -> SubscriptionStatus.ACTIVE
        }
        val nextDate = if (state.isTrial) state.trialEndDate else state.nextBillingDate
        val subscription = Subscription(
            id = state.editingId ?: UUID.randomUUID().toString(),
            name = trimmedName,
            amountMinor = parsedAmount!!,
            currencyCode = state.currencyCode,
            intervalUnit = unit,
            intervalCount = count!!,
            nextBillingDate = nextDate,
            categoryId = state.categoryId,
            paymentMethodLabel = state.paymentMethodLabel.trim().ifBlank { null },
            status = targetStatus,
            trialEndDate = if (state.isTrial) state.trialEndDate else null,
            expectedFirstChargeMinor = expectedPaidMinor,
            expectedFirstChargeDate = if (state.isTrial && expectedPaidMinor != null) state.trialEndDate else null,
            reminderLeadDays = state.reminderLeadDays,
            notes = state.notes.trim().ifBlank { null },
            websiteUrl = state.websiteUrl.trim().ifBlank { null },
            isSample = false,
            createdAt = existingCreatedAt,
            updatedAt = Instant.now(),
        )

        viewModelScope.launch {
            repository.saveSubscription(subscription)
            _form.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }
}
