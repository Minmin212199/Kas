package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CategoryBreakdown
import com.example.data.ChartBucket
import com.example.data.FinanceRepository
import com.example.data.FinancialSummary
import com.example.data.FinancialUtils
import com.example.data.PeriodRange
import com.example.data.RecapPeriod
import com.example.data.RecorderRole
import com.example.data.ShopPreferencesRepository
import com.example.data.ShopSettings
import com.example.data.StaffMemberEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class AppTab(val route: String) {
    HOME("home"),
    RECAP("recap"),
    LEDGER("ledger"),
    SETTINGS("settings"),
}

data class LedgerDayGroup(
    val dayHeader: String,
    val transactions: List<TransactionEntity>,
    val dayIncome: Long,
    val dayExpense: Long,
)

data class KasTokoUiState(
    val shopSettings: ShopSettings = ShopSettings(),
    val staffMembers: List<StaffMemberEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val overallSummary: FinancialSummary = FinancialSummary(),
    val todaySummary: FinancialSummary = FinancialSummary(),
    val todayIncomeBreakdown: List<CategoryBreakdown> = emptyList(),
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val recapPeriod: RecapPeriod = RecapPeriod.HARIAN,
    val periodOffset: Int = 0,
    val recapRange: PeriodRange = FinancialUtils.getPeriodRange(RecapPeriod.HARIAN, 0),
    val recapTransactions: List<TransactionEntity> = emptyList(),
    val recapSummary: FinancialSummary = FinancialSummary(),
    val recapChartBuckets: List<ChartBucket> = emptyList(),
    val recapIncomeBreakdown: List<CategoryBreakdown> = emptyList(),
    val recapExpenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val ledgerSearchQuery: String = "",
    val ledgerTypeFilter: TransactionType? = null,
    val ledgerRoleFilter: RecorderRole? = null,
    val ledgerGroups: List<LedgerDayGroup> = emptyList(),
)

private data class FilterState(
    val recapPeriod: RecapPeriod = RecapPeriod.HARIAN,
    val periodOffset: Int = 0,
    val searchQuery: String = "",
    val typeFilter: TransactionType? = null,
    val roleFilter: RecorderRole? = null,
)

class KasTokoViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val repository = FinanceRepository(
        transactionDao = database.transactionDao(),
        staffDao = database.staffDao(),
        preferencesRepository = ShopPreferencesRepository(application),
    )

    private val filterState = MutableStateFlow(FilterState())

    init {
        viewModelScope.launch {
            repository.ensureDefaultStaffSeeded()
        }
    }

    val uiState: StateFlow<KasTokoUiState> = combine(
        repository.transactions,
        repository.staffMembers,
        repository.shopSettings,
        filterState,
    ) { transactions, staff, settings, filter ->
        val now = System.currentTimeMillis()
        val overallSummary = FinancialUtils.summarize(transactions)

        val todayRange = FinancialUtils.getPeriodRange(RecapPeriod.HARIAN, 0, now)
        val todayTxs = FinancialUtils.filterByRange(transactions, todayRange)
        val todaySummary = FinancialUtils.summarize(todayTxs)
        val todayIncomeBreakdown = FinancialUtils.breakdownByCategory(todayTxs, TransactionType.PENDAPATAN)

        val recapRange = FinancialUtils.getPeriodRange(filter.recapPeriod, filter.periodOffset, now)
        val recapTxs = FinancialUtils.filterByRange(transactions, recapRange)
        val recapSummary = FinancialUtils.summarize(recapTxs)
        val recapBuckets = FinancialUtils.buildChartBuckets(recapTxs, filter.recapPeriod, recapRange)
        val recapIncome = FinancialUtils.breakdownByCategory(recapTxs, TransactionType.PENDAPATAN)
        val recapExpense = FinancialUtils.breakdownByCategory(recapTxs, TransactionType.PENGELUARAN)

        val query = filter.searchQuery.trim().lowercase()
        val filteredLedger = transactions.filter { tx ->
            val matchesType = filter.typeFilter == null || tx.transactionType == filter.typeFilter
            val matchesRole = filter.roleFilter == null || tx.role == filter.roleFilter
            val matchesQuery = query.isEmpty() ||
                tx.title.lowercase().contains(query) ||
                tx.category.lowercase().contains(query) ||
                tx.notes.lowercase().contains(query) ||
                tx.recordedBy.lowercase().contains(query)
            matchesType && matchesRole && matchesQuery
        }

        val groupedLedger = filteredLedger
            .groupBy { FinancialUtils.formatDayHeader(it.timestamp, now) }
            .map { (header, list) ->
                val dayInc = list.filter { it.transactionType == TransactionType.PENDAPATAN }.sumOf { it.amount }
                val dayExp = list.filter { it.transactionType == TransactionType.PENGELUARAN }.sumOf { it.amount }
                LedgerDayGroup(
                    dayHeader = header,
                    transactions = list,
                    dayIncome = dayInc,
                    dayExpense = dayExp,
                )
            }

        KasTokoUiState(
            shopSettings = settings,
            staffMembers = staff,
            allTransactions = transactions,
            overallSummary = overallSummary,
            todaySummary = todaySummary,
            todayIncomeBreakdown = todayIncomeBreakdown,
            recentTransactions = transactions.take(8),
            recapPeriod = filter.recapPeriod,
            periodOffset = filter.periodOffset,
            recapRange = recapRange,
            recapTransactions = recapTxs,
            recapSummary = recapSummary,
            recapChartBuckets = recapBuckets,
            recapIncomeBreakdown = recapIncome,
            recapExpenseBreakdown = recapExpense,
            ledgerSearchQuery = filter.searchQuery,
            ledgerTypeFilter = filter.typeFilter,
            ledgerRoleFilter = filter.roleFilter,
            ledgerGroups = groupedLedger,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KasTokoUiState(),
    )

    fun selectRecapPeriod(period: RecapPeriod) {
        filterState.value = filterState.value.copy(
            recapPeriod = period,
            periodOffset = 0,
        )
    }

    fun shiftPeriod(delta: Int) {
        filterState.value = filterState.value.copy(
            periodOffset = filterState.value.periodOffset + delta,
        )
    }

    fun resetPeriod() {
        filterState.value = filterState.value.copy(periodOffset = 0)
    }

    fun updateLedgerSearch(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun updateLedgerTypeFilter(type: TransactionType?) {
        filterState.value = filterState.value.copy(typeFilter = type)
    }

    fun updateLedgerRoleFilter(role: RecorderRole?) {
        filterState.value = filterState.value.copy(roleFilter = role)
    }

    fun saveTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            if (tx.id == 0L) {
                repository.addTransaction(tx)
            } else {
                repository.updateTransaction(tx)
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun addStaffMember(name: String, role: RecorderRole) {
        viewModelScope.launch {
            repository.addStaffMember(name, role)
        }
    }

    fun deleteStaffMember(id: Long) {
        viewModelScope.launch {
            repository.deleteStaffMember(id)
        }
    }

    fun setActiveRecorder(name: String, role: RecorderRole) {
        viewModelScope.launch {
            repository.setActiveRecorder(name, role)
        }
    }

    fun updateShopName(name: String) {
        viewModelScope.launch {
            repository.updateShopName(name)
        }
    }

    fun updateOwnerPin(pin: String) {
        viewModelScope.launch {
            repository.updateOwnerPin(pin)
        }
    }

    fun shareRecapText(context: Context) {
        val state = uiState.value
        val text = FinancialUtils.buildShareSummaryText(
            shopName = state.shopSettings.shopName,
            period = state.recapPeriod,
            range = state.recapRange,
            summary = state.recapSummary,
            incomeBreakdown = state.recapIncomeBreakdown,
            expenseBreakdown = state.recapExpenseBreakdown,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Laporan ${state.recapPeriod.label} - ${state.shopSettings.shopName}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Laporan Keuangan"))
    }

    fun shareCsvReport(context: Context, onlyCurrentRecap: Boolean) {
        val state = uiState.value
        val list = if (onlyCurrentRecap) state.recapTransactions else state.allTransactions
        val fileLabel = if (onlyCurrentRecap) {
            "laporan_${state.recapPeriod.label.lowercase()}_${System.currentTimeMillis()}"
        } else {
            "semua_laporan_kas_toko_${System.currentTimeMillis()}"
        }
        viewModelScope.launch {
            val uri = withContext(Dispatchers.IO) {
                val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
                val file = File(reportsDir, "$fileLabel.csv")
                file.writeText(FinancialUtils.buildCsvContent(list))
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Ekspor CSV - ${state.shopSettings.shopName}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Ekspor & Bagikan File CSV"))
        }
    }
}
