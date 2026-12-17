package com.example

import com.example.data.FinancialUtils
import com.example.data.RecapPeriod
import com.example.data.RecorderRole
import com.example.data.ShopCategories
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class FinancialUtilsTest {
    private fun tx(
        type: TransactionType,
        category: String,
        amount: Long,
        timestamp: Long = System.currentTimeMillis(),
    ): TransactionEntity = TransactionEntity(
        type = type.name,
        category = category,
        amount = amount,
        title = category,
        recordedBy = "Pemilik",
        recorderRole = RecorderRole.PEMILIK.name,
        timestamp = timestamp,
    )

    @Test
    fun `summarize calculates capital income expense savings and cash balance accurately`() {
        val list = listOf(
            tx(TransactionType.MODAL, "Modal Awal", 500_000L),
            tx(TransactionType.PENDAPATAN, "Toko Buku", 120_000L),
            tx(TransactionType.PENDAPATAN, "Fotocopy", 80_000L),
            tx(TransactionType.PENDAPATAN, "Pengetikan", 50_000L),
            tx(TransactionType.PENGELUARAN, "Kertas & Tinta", 100_000L),
            tx(TransactionType.TABUNGAN, "Setor Tabungan", 75_000L),
            tx(TransactionType.TABUNGAN, ShopCategories.SAVINGS_WITHDRAWAL, 25_000L),
        )

        val summary = FinancialUtils.summarize(list)
        assertEquals(500_000L, summary.totalCapital)
        assertEquals(250_000L, summary.totalIncome)
        assertEquals(100_000L, summary.totalExpense)
        assertEquals(75_000L, summary.savingsDeposited)
        assertEquals(25_000L, summary.savingsWithdrawn)
        assertEquals(50_000L, summary.netSavings)
        assertEquals(150_000L, summary.netProfit)
        // Cash = 500k modal + 250k income - 100k expense - 50k net savings = 600k
        assertEquals(600_000L, summary.cashBalance)
    }

    @Test
    fun `period ranges cover daily weekly monthly and yearly boundaries`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 16, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val anchor = cal.timeInMillis

        val daily = FinancialUtils.getPeriodRange(RecapPeriod.HARIAN, 0, anchor)
        val weekly = FinancialUtils.getPeriodRange(RecapPeriod.MINGGUAN, 0, anchor)
        val monthly = FinancialUtils.getPeriodRange(RecapPeriod.BULANAN, 0, anchor)
        val yearly = FinancialUtils.getPeriodRange(RecapPeriod.TAHUNAN, 0, anchor)

        assertTrue(anchor in daily.startMillis..daily.endMillis)
        assertTrue(anchor in weekly.startMillis..weekly.endMillis)
        assertTrue(anchor in monthly.startMillis..monthly.endMillis)
        assertTrue(anchor in yearly.startMillis..yearly.endMillis)

        assertEquals(4, FinancialUtils.buildChartBuckets(emptyList(), RecapPeriod.HARIAN, daily).size)
        assertEquals(7, FinancialUtils.buildChartBuckets(emptyList(), RecapPeriod.MINGGUAN, weekly).size)
        assertEquals(5, FinancialUtils.buildChartBuckets(emptyList(), RecapPeriod.BULANAN, monthly).size)
        assertEquals(12, FinancialUtils.buildChartBuckets(emptyList(), RecapPeriod.TAHUNAN, yearly).size)
    }

    @Test
    fun `formatRupiah formats Indonesian thousands cleanly`() {
        assertEquals("Rp 150.000", FinancialUtils.formatRupiah(150_000L))
        assertEquals("+Rp 50.000", FinancialUtils.formatRupiah(50_000L, showSign = true))
        assertEquals("-Rp 25.000", FinancialUtils.formatRupiah(-25_000L))
    }
}
