package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FinancialUtils
import com.example.data.RecapPeriod
import com.example.data.TransactionEntity
import com.example.ui.KasTokoUiState
import com.example.ui.components.CategoryBreakdownCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PeriodChartCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.CapitalAmber
import com.example.ui.theme.CapitalAmberBg
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SavingsIndigo
import com.example.ui.theme.SavingsIndigoBg

@Composable
fun RecapScreen(
    state: KasTokoUiState,
    onSelectPeriod: (RecapPeriod) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onResetPeriod: () -> Unit,
    onShareText: () -> Unit,
    onShareCsv: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.recapSummary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Rekapan Keuangan",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Laporan per hari, minggu, bulan & tahun",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                IconButton(
                    onClick = onShareText,
                    modifier = Modifier.testTag("recap_share_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Bagikan rekapan",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // 1. 4-Period Segmented Selector
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    RecapPeriod.entries.forEach { period ->
                        val selected = state.recapPeriod == period
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectPeriod(period) }
                                .testTag("period_tab_${period.name}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = period.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else InkMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Date Navigator
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { onShiftPeriod(-1) },
                        modifier = Modifier.testTag("period_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Periode sebelumnya",
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onResetPeriod)
                            .padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = state.recapRange.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = state.recapRange.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                        )
                    }

                    IconButton(
                        onClick = { onShiftPeriod(1) },
                        modifier = Modifier.testTag("period_next_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Periode berikutnya",
                        )
                    }
                }
            }
        }

        // 3. Laba / Selisih Bersih Banner
        item {
            val isProfit = summary.netProfit >= 0L
            val accent = if (isProfit) IncomeGreen else ExpenseRed
            val tint = if (isProfit) IncomeGreenBg else ExpenseRedBg

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tint,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = accent,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Laba Bersih (${state.recapPeriod.label})",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                        Text(
                            text = FinancialUtils.formatRupiah(summary.netProfit, showSign = true),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                        Text(
                            text = "Pendapatan dikurangi pengeluaran • ${summary.transactionCount} catatan",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }
            }
        }

        // 4. 2x2 Summary Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SummaryMetricCard(
                        title = "Pendapatan",
                        amount = FinancialUtils.formatRupiah(summary.totalIncome),
                        detail = "${state.recapIncomeBreakdown.sumOf { it.count }} transaksi",
                        icon = Icons.Rounded.ArrowDownward,
                        accent = IncomeGreen,
                        bg = IncomeGreenBg,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricCard(
                        title = "Pengeluaran",
                        amount = FinancialUtils.formatRupiah(summary.totalExpense),
                        detail = "${state.recapExpenseBreakdown.sumOf { it.count }} transaksi",
                        icon = Icons.Rounded.ArrowUpward,
                        accent = ExpenseRed,
                        bg = ExpenseRedBg,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SummaryMetricCard(
                        title = "Modal Masuk",
                        amount = FinancialUtils.formatRupiah(summary.totalCapital),
                        detail = "Modal usaha",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accent = CapitalAmber,
                        bg = CapitalAmberBg,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricCard(
                        title = "Uang Tabungan",
                        amount = FinancialUtils.formatRupiah(summary.netSavings),
                        detail = "Setor ${FinancialUtils.formatCompactRupiah(summary.savingsDeposited)}",
                        icon = Icons.Rounded.Savings,
                        accent = SavingsIndigo,
                        bg = SavingsIndigoBg,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 5. Chart
        item {
            PeriodChartCard(
                title = "Grafik Arus Kas (${state.recapPeriod.label})",
                subtitle = state.recapRange.subtitle,
                buckets = state.recapChartBuckets,
            )
        }

        // 6. Breakdown by Unit Usaha & Expenses
        item {
            CategoryBreakdownCard(
                title = "Rincian Pendapatan (Unit Usaha)",
                items = state.recapIncomeBreakdown,
                accentColor = IncomeGreen,
                trackColor = IncomeGreenBg,
                emptyMessage = "Belum ada pendapatan di periode ${state.recapRange.label}.",
            )
        }

        item {
            CategoryBreakdownCard(
                title = "Rincian Pengeluaran",
                items = state.recapExpenseBreakdown,
                accentColor = ExpenseRed,
                trackColor = ExpenseRedBg,
                emptyMessage = "Belum ada pengeluaran di periode ${state.recapRange.label}.",
            )
        }

        // 7. Share & Export Offline Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bagikan ke Pemilik & Karyawan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kirim ringkasan teks atau file CSV periode ini tanpa perlu koneksi server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onShareText,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_summary_text_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ringkasan")
                        }
                        OutlinedButton(
                            onClick = onShareCsv,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_period_csv_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor CSV")
                        }
                    }
                }
            }
        }

        // 8. Transactions in Period
        item {
            Text(
                text = "Daftar Catatan Periode Ini (${state.recapTransactions.size})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        if (state.recapTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Belum ada transaksi di periode ini",
                    subtitle = "Pilih periode lain atau catat transaksi baru menggunakan tombol Catat.",
                )
            }
        } else {
            items(state.recapTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    transaction = tx,
                    onClick = { onTransactionClick(tx) },
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun SummaryMetricCard(
    title: String,
    amount: String,
    detail: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(bg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
