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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FinancialUtils
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.KasTokoUiState
import com.example.ui.components.CategoryBreakdownCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.CapitalAmber
import com.example.ui.theme.CapitalAmberBg
import com.example.ui.theme.CobaltSecondary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SavingsIndigo
import com.example.ui.theme.SavingsIndigoBg
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryDark

@Composable
fun HomeScreen(
    state: KasTokoUiState,
    onQuickAdd: (TransactionType) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onSeeAllLedger: () -> Unit,
    onOpenRecap: () -> Unit,
    onOpenTeamSettings: () -> Unit,
    onShareToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Clean Top Header with Shop Name, Offline Status & Active User Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = "Toko",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = state.shopSettings.shopName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = IncomeGreen,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Mode Offline • Terbuka untuk Tim",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onShareToday,
                    modifier = Modifier.testTag("home_share_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Bagikan laporan hari ini",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active Recorder / Role pill (Pemilik / Karyawan)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenTeamSettings)
                    .testTag("active_recorder_pill"),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Pencatat aktif: ${state.shopSettings.activeRecorderName} (${state.shopSettings.activeRecorderRole.label})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "• Ganti",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // 2. Bright Hero Balance Card
        item {
            HeroCashCard(
                cashBalance = state.overallSummary.cashBalance,
                savingsBalance = state.overallSummary.netSavings,
                capitalTotal = state.overallSummary.totalCapital,
                todayIncome = state.todaySummary.totalIncome,
                todayExpense = state.todaySummary.totalExpense,
                onOpenRecap = onOpenRecap,
            )
        }

        // 3. 4 Quick Actions ("Catat Cepat")
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Catat Cepat",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        label = "Pendapatan",
                        sublabel = "Buku/FC/Ketik",
                        icon = Icons.Rounded.ArrowDownward,
                        accent = IncomeGreen,
                        bg = IncomeGreenBg,
                        onClick = { onQuickAdd(TransactionType.PENDAPATAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_income"),
                    )
                    QuickActionTile(
                        label = "Pengeluaran",
                        sublabel = "Belanja/Biaya",
                        icon = Icons.Rounded.ArrowUpward,
                        accent = ExpenseRed,
                        bg = ExpenseRedBg,
                        onClick = { onQuickAdd(TransactionType.PENGELUARAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_expense"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        label = "Modal",
                        sublabel = "Modal Usaha",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accent = CapitalAmber,
                        bg = CapitalAmberBg,
                        onClick = { onQuickAdd(TransactionType.MODAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_capital"),
                    )
                    QuickActionTile(
                        label = "Tabungan",
                        sublabel = "Setor / Tarik",
                        icon = Icons.Rounded.Savings,
                        accent = SavingsIndigo,
                        bg = SavingsIndigoBg,
                        onClick = { onQuickAdd(TransactionType.TABUNGAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_add_savings"),
                    )
                }
            }
        }

        // 4. Today's Breakdown by Business Unit (Toko Buku, Fotocopy, Pengetikan)
        if (state.todayIncomeBreakdown.isNotEmpty()) {
            item {
                CategoryBreakdownCard(
                    title = "Pendapatan Unit Usaha Hari Ini",
                    items = state.todayIncomeBreakdown,
                    accentColor = IncomeGreen,
                    trackColor = IncomeGreenBg,
                    emptyMessage = "Belum ada pendapatan tercatat hari ini.",
                )
            }
        }

        // 5. Recent Transactions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Catatan Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (state.allTransactions.isNotEmpty()) {
                    TextButton(
                        onClick = onSeeAllLedger,
                        modifier = Modifier.testTag("see_all_ledger_button"),
                    ) {
                        Text("Lihat Semua")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        if (state.recentTransactions.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Belum ada catatan transaksi",
                    subtitle = "Mulai catat modal awal, pendapatan toko buku, fotocopy, pengetikan, pengeluaran, atau tabungan secara offline.",
                    actionLabel = "Catat Transaksi Pertama",
                    onAction = { onQuickAdd(TransactionType.PENDAPATAN) },
                )
            }
        } else {
            items(state.recentTransactions, key = { it.id }) { tx ->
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
private fun HeroCashCard(
    cashBalance: Long,
    savingsBalance: Long,
    capitalTotal: Long,
    todayIncome: Long,
    todayExpense: Long,
    onOpenRecap: () -> Unit,
) {
    val gradient = Brush.linearGradient(
        colors = listOf(TealPrimary, TealPrimaryDark, CobaltSecondary),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .clickable(onClick = onOpenRecap)
            .padding(20.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Saldo Kas Laci Usaha",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.88f),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = "Lihat Rekapan",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = FinancialUtils.formatRupiah(cashBalance),
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Savings & Capital sub-row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeroMiniChip(
                    label = "Tabungan",
                    value = FinancialUtils.formatRupiah(savingsBalance),
                    modifier = Modifier.weight(1f),
                )
                HeroMiniChip(
                    label = "Total Modal",
                    value = FinancialUtils.formatRupiah(capitalTotal),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Today Income vs Expense strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Masuk Hari Ini",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Text(
                            text = FinancialUtils.formatRupiah(todayIncome, showSign = true),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFA7F3D0),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End,
                    ) {
                        Text(
                            text = "Keluar Hari Ini",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Text(
                            text = FinancialUtils.formatRupiah(-todayExpense),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFECACA),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMiniChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.15f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    sublabel: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
