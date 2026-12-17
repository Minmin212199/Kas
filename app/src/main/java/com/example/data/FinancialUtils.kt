package com.example.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class FinancialSummary(
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val totalCapital: Long = 0L,
    val savingsDeposited: Long = 0L,
    val savingsWithdrawn: Long = 0L,
    val transactionCount: Int = 0,
) {
    val netSavings: Long get() = savingsDeposited - savingsWithdrawn
    val netProfit: Long get() = totalIncome - totalExpense
    val cashBalance: Long get() = totalCapital + totalIncome - totalExpense - netSavings
    val totalAssets: Long get() = cashBalance + netSavings
}

data class PeriodRange(
    val startMillis: Long,
    val endMillis: Long,
    val label: String,
    val subtitle: String,
)

data class ChartBucket(
    val label: String,
    val income: Long,
    val expense: Long,
)

data class CategoryBreakdown(
    val category: String,
    val amount: Long,
    val count: Int,
    val fraction: Float,
)

object FinancialUtils {
    private val idLocale: Locale = Locale.forLanguageTag("id-ID")

    private val rupiahFormatter: DecimalFormat by lazy {
        val symbols = DecimalFormatSymbols(idLocale).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        DecimalFormat("#,###", symbols)
    }

    fun formatRupiah(amount: Long, showSign: Boolean = false): String {
        val absValue = kotlin.math.abs(amount)
        val formatted = rupiahFormatter.format(absValue)
        return when {
            amount < 0 -> "-Rp $formatted"
            showSign && amount > 0 -> "+Rp $formatted"
            else -> "Rp $formatted"
        }
    }

    fun formatCompactRupiah(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val prefix = if (amount < 0) "-" else ""
        return when {
            abs >= 1_000_000_000L -> "${prefix}Rp ${String.format(idLocale, "%.1fM", abs / 1_000_000_000.0)}"
            abs >= 1_000_000L -> "${prefix}Rp ${String.format(idLocale, "%.1fjt", abs / 1_000_000.0)}"
            abs >= 1_000L -> "${prefix}Rp ${abs / 1_000L}rb"
            else -> "${prefix}Rp $abs"
        }
    }

    fun formatDateShort(millis: Long): String =
        SimpleDateFormat("d MMM yyyy", idLocale).format(Date(millis))

    fun formatDateFull(millis: Long): String =
        SimpleDateFormat("EEEE, d MMM yyyy", idLocale).format(Date(millis))

    fun formatTime(millis: Long): String =
        SimpleDateFormat("HH:mm", idLocale).format(Date(millis))

    fun formatDateTime(millis: Long): String =
        SimpleDateFormat("d MMM yyyy, HH:mm", idLocale).format(Date(millis))

    fun formatDayHeader(millis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val target = Calendar.getInstance().apply { timeInMillis = millis }
        val today = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val yesterday = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return when {
            isSameDay(target, today) -> "Hari Ini • ${formatDateShort(millis)}"
            isSameDay(target, yesterday) -> "Kemarin • ${formatDateShort(millis)}"
            else -> formatDateFull(millis)
        }
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    fun summarize(transactions: List<TransactionEntity>): FinancialSummary {
        var income = 0L
        var expense = 0L
        var capital = 0L
        var savingsIn = 0L
        var savingsOut = 0L

        for (tx in transactions) {
            when (tx.transactionType) {
                TransactionType.PENDAPATAN -> income += tx.amount
                TransactionType.PENGELUARAN -> expense += tx.amount
                TransactionType.MODAL -> capital += tx.amount
                TransactionType.TABUNGAN -> {
                    if (tx.category == ShopCategories.SAVINGS_WITHDRAWAL) {
                        savingsOut += tx.amount
                    } else {
                        savingsIn += tx.amount
                    }
                }
            }
        }

        return FinancialSummary(
            totalIncome = income,
            totalExpense = expense,
            totalCapital = capital,
            savingsDeposited = savingsIn,
            savingsWithdrawn = savingsOut,
            transactionCount = transactions.size,
        )
    }

    fun getPeriodRange(
        period: RecapPeriod,
        offset: Int,
        anchorMillis: Long = System.currentTimeMillis(),
    ): PeriodRange {
        val start = Calendar.getInstance(idLocale).apply {
            timeInMillis = anchorMillis
            firstDayOfWeek = Calendar.MONDAY
        }
        val end = Calendar.getInstance(idLocale).apply {
            timeInMillis = anchorMillis
            firstDayOfWeek = Calendar.MONDAY
        }

        when (period) {
            RecapPeriod.HARIAN -> {
                start.add(Calendar.DAY_OF_YEAR, offset)
                setStartOfDay(start)
                end.timeInMillis = start.timeInMillis
                setEndOfDay(end)
                val label = when (offset) {
                    0 -> "Hari Ini"
                    -1 -> "Kemarin"
                    else -> SimpleDateFormat("d MMM yyyy", idLocale).format(start.time)
                }
                val subtitle = SimpleDateFormat("EEEE, d MMMM yyyy", idLocale).format(start.time)
                return PeriodRange(start.timeInMillis, end.timeInMillis, label, subtitle)
            }

            RecapPeriod.MINGGUAN -> {
                start.add(Calendar.WEEK_OF_YEAR, offset)
                start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                setStartOfDay(start)
                end.timeInMillis = start.timeInMillis
                end.add(Calendar.DAY_OF_YEAR, 6)
                setEndOfDay(end)
                val startStr = SimpleDateFormat("d MMM", idLocale).format(start.time)
                val endStr = SimpleDateFormat("d MMM yyyy", idLocale).format(end.time)
                val label = when (offset) {
                    0 -> "Minggu Ini"
                    -1 -> "Minggu Lalu"
                    else -> "$startStr – $endStr"
                }
                return PeriodRange(start.timeInMillis, end.timeInMillis, label, "$startStr – $endStr")
            }

            RecapPeriod.BULANAN -> {
                start.set(Calendar.DAY_OF_MONTH, 1)
                start.add(Calendar.MONTH, offset)
                setStartOfDay(start)
                end.timeInMillis = start.timeInMillis
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
                setEndOfDay(end)
                val monthYear = SimpleDateFormat("MMMM yyyy", idLocale).format(start.time)
                val label = if (offset == 0) "Bulan Ini" else monthYear
                return PeriodRange(start.timeInMillis, end.timeInMillis, label, monthYear)
            }

            RecapPeriod.TAHUNAN -> {
                start.set(Calendar.MONTH, Calendar.JANUARY)
                start.set(Calendar.DAY_OF_MONTH, 1)
                start.add(Calendar.YEAR, offset)
                setStartOfDay(start)
                end.timeInMillis = start.timeInMillis
                end.set(Calendar.MONTH, Calendar.DECEMBER)
                end.set(Calendar.DAY_OF_MONTH, 31)
                setEndOfDay(end)
                val yearStr = SimpleDateFormat("yyyy", idLocale).format(start.time)
                val label = if (offset == 0) "Tahun $yearStr" else "Tahun $yearStr"
                return PeriodRange(start.timeInMillis, end.timeInMillis, label, "1 Jan – 31 Des $yearStr")
            }
        }
    }

    fun filterByRange(
        transactions: List<TransactionEntity>,
        range: PeriodRange,
    ): List<TransactionEntity> =
        transactions.filter { it.timestamp in range.startMillis..range.endMillis }

    fun breakdownByCategory(
        transactions: List<TransactionEntity>,
        type: TransactionType,
    ): List<CategoryBreakdown> {
        val filtered = transactions.filter { it.transactionType == type }
        val total = filtered.sumOf { it.amount }.coerceAtLeast(1L)
        return filtered
            .groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                CategoryBreakdown(
                    category = cat,
                    amount = sum,
                    count = list.size,
                    fraction = (sum.toFloat() / total.toFloat()).coerceIn(0f, 1f),
                )
            }
            .sortedByDescending { it.amount }
    }

    fun buildChartBuckets(
        transactions: List<TransactionEntity>,
        period: RecapPeriod,
        range: PeriodRange,
    ): List<ChartBucket> {
        val cal = Calendar.getInstance(idLocale)
        return when (period) {
            RecapPeriod.HARIAN -> {
                val labels = listOf("Pagi", "Siang", "Sore", "Malam")
                val incomes = LongArray(4)
                val expenses = LongArray(4)
                for (tx in transactions) {
                    cal.timeInMillis = tx.timestamp
                    val hour = cal.get(Calendar.HOUR_OF_DAY)
                    val idx = when {
                        hour < 11 -> 0
                        hour < 15 -> 1
                        hour < 19 -> 2
                        else -> 3
                    }
                    when (tx.transactionType) {
                        TransactionType.PENDAPATAN -> incomes[idx] += tx.amount
                        TransactionType.PENGELUARAN -> expenses[idx] += tx.amount
                        else -> Unit
                    }
                }
                labels.indices.map { ChartBucket(labels[it], incomes[it], expenses[it]) }
            }

            RecapPeriod.MINGGUAN -> {
                val labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                val incomes = LongArray(7)
                val expenses = LongArray(7)
                for (tx in transactions) {
                    cal.timeInMillis = tx.timestamp
                    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                    val idx = when (dayOfWeek) {
                        Calendar.MONDAY -> 0
                        Calendar.TUESDAY -> 1
                        Calendar.WEDNESDAY -> 2
                        Calendar.THURSDAY -> 3
                        Calendar.FRIDAY -> 4
                        Calendar.SATURDAY -> 5
                        else -> 6
                    }
                    when (tx.transactionType) {
                        TransactionType.PENDAPATAN -> incomes[idx] += tx.amount
                        TransactionType.PENGELUARAN -> expenses[idx] += tx.amount
                        else -> Unit
                    }
                }
                labels.indices.map { ChartBucket(labels[it], incomes[it], expenses[it]) }
            }

            RecapPeriod.BULANAN -> {
                val labels = listOf("Mg 1", "Mg 2", "Mg 3", "Mg 4", "Mg 5")
                val incomes = LongArray(5)
                val expenses = LongArray(5)
                for (tx in transactions) {
                    cal.timeInMillis = tx.timestamp
                    val dom = cal.get(Calendar.DAY_OF_MONTH)
                    val idx = ((dom - 1) / 7).coerceIn(0, 4)
                    when (tx.transactionType) {
                        TransactionType.PENDAPATAN -> incomes[idx] += tx.amount
                        TransactionType.PENGELUARAN -> expenses[idx] += tx.amount
                        else -> Unit
                    }
                }
                labels.indices.map { ChartBucket(labels[it], incomes[it], expenses[it]) }
            }

            RecapPeriod.TAHUNAN -> {
                val labels = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
                val incomes = LongArray(12)
                val expenses = LongArray(12)
                for (tx in transactions) {
                    cal.timeInMillis = tx.timestamp
                    val idx = cal.get(Calendar.MONTH).coerceIn(0, 11)
                    when (tx.transactionType) {
                        TransactionType.PENDAPATAN -> incomes[idx] += tx.amount
                        TransactionType.PENGELUARAN -> expenses[idx] += tx.amount
                        else -> Unit
                    }
                }
                labels.indices.map { ChartBucket(labels[it], incomes[it], expenses[it]) }
            }
        }
    }

    fun buildShareSummaryText(
        shopName: String,
        period: RecapPeriod,
        range: PeriodRange,
        summary: FinancialSummary,
        incomeBreakdown: List<CategoryBreakdown>,
        expenseBreakdown: List<CategoryBreakdown>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("📊 LAPORAN KEUANGAN ${shopName.uppercase(idLocale)}")
        sb.appendLine("Periode: ${period.label} (${range.subtitle})")
        sb.appendLine("--------------------------------")
        sb.appendLine("• Modal Masuk   : ${formatRupiah(summary.totalCapital)}")
        sb.appendLine("• Pendapatan    : ${formatRupiah(summary.totalIncome)}")
        sb.appendLine("• Pengeluaran   : ${formatRupiah(summary.totalExpense)}")
        sb.appendLine("• Laba Bersih   : ${formatRupiah(summary.netProfit, showSign = true)}")
        sb.appendLine("• Tabungan      : ${formatRupiah(summary.netSavings)}")
        sb.appendLine("  (Setor ${formatRupiah(summary.savingsDeposited)} | Tarik ${formatRupiah(summary.savingsWithdrawn)})")
        sb.appendLine("• Sisa Kas Laci : ${formatRupiah(summary.cashBalance)}")
        if (incomeBreakdown.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Rincian Pendapatan:")
            incomeBreakdown.forEach {
                sb.appendLine("- ${it.category}: ${formatRupiah(it.amount)} (${it.count}x)")
            }
        }
        if (expenseBreakdown.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Rincian Pengeluaran:")
            expenseBreakdown.forEach {
                sb.appendLine("- ${it.category}: ${formatRupiah(it.amount)} (${it.count}x)")
            }
        }
        sb.appendLine()
        sb.appendLine("Total catatan: ${summary.transactionCount} transaksi")
        sb.append("Dicatat offline via Aplikasi Kas Toko")
        return sb.toString()
    }

    fun buildCsvContent(transactions: List<TransactionEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("Tanggal,Jam,Jenis,Kategori,Keterangan,Nominal,Dicatat Oleh,Peran,Catatan")
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", idLocale)
        val timeFmt = SimpleDateFormat("HH:mm", idLocale)
        for (tx in transactions) {
            val d = Date(tx.timestamp)
            val cols = listOf(
                dateFmt.format(d),
                timeFmt.format(d),
                tx.transactionType.label,
                escapeCsv(tx.category),
                escapeCsv(tx.title),
                tx.amount.toString(),
                escapeCsv(tx.recordedBy),
                tx.role.label,
                escapeCsv(tx.notes),
            )
            sb.appendLine(cols.joinToString(","))
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val cleaned = value.replace("\n", " ").replace("\r", " ")
        return if (cleaned.contains(",") || cleaned.contains("\"")) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else {
            cleaned
        }
    }

    private fun setStartOfDay(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private fun setEndOfDay(cal: Calendar) {
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
    }
}
