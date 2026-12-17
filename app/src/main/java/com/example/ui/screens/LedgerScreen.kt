package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FinancialUtils
import com.example.data.RecorderRole
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.KasTokoUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.InkMuted

@Composable
fun LedgerScreen(
    state: KasTokoUiState,
    onSearchChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onRoleFilterChange: (RecorderRole?) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onAddNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Riwayat Buku Kas",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            OutlinedTextField(
                value = state.ledgerSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari toko buku, fotocopy, pencatat...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Cari",
                    )
                },
                trailingIcon = {
                    if (state.ledgerSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Bersihkan pencarian",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ledger_search_input"),
            )

            // Type filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.ledgerTypeFilter == null,
                    onClick = { onTypeFilterChange(null) },
                    label = { Text("Semua") },
                )
                TransactionType.entries.forEach { type ->
                    FilterChip(
                        selected = state.ledgerTypeFilter == type,
                        onClick = {
                            onTypeFilterChange(if (state.ledgerTypeFilter == type) null else type)
                        },
                        label = { Text(type.label) },
                    )
                }
            }

            // Recorder role filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.ledgerRoleFilter == null,
                    onClick = { onRoleFilterChange(null) },
                    label = { Text("Semua Pencatat") },
                )
                RecorderRole.entries.forEach { role ->
                    FilterChip(
                        selected = state.ledgerRoleFilter == role,
                        onClick = {
                            onRoleFilterChange(if (state.ledgerRoleFilter == role) null else role)
                        },
                        label = { Text("Oleh ${role.label}") },
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.ledgerGroups.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (state.allTransactions.isEmpty()) {
                            "Buku kas masih kosong"
                        } else {
                            "Tidak ada catatan yang cocok"
                        },
                        subtitle = if (state.allTransactions.isEmpty()) {
                            "Semua catatan modal, pendapatan, pengeluaran, dan tabungan akan tampil rapi di sini."
                        } else {
                            "Coba ubah kata kunci pencarian atau pilih filter lainnya."
                        },
                        actionLabel = if (state.allTransactions.isEmpty()) "Catat Sekarang" else null,
                        onAction = if (state.allTransactions.isEmpty()) onAddNew else null,
                    )
                }
            } else {
                state.ledgerGroups.forEach { group ->
                    item(key = "header_${group.dayHeader}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = group.dayHeader,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (group.dayIncome > 0) {
                                    Text(
                                        text = FinancialUtils.formatCompactRupiah(group.dayIncome),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = IncomeGreen,
                                    )
                                }
                                if (group.dayExpense > 0) {
                                    Text(
                                        text = "-${FinancialUtils.formatCompactRupiah(group.dayExpense)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ExpenseRed,
                                    )
                                }
                            }
                        }
                    }

                    items(group.transactions, key = { it.id }) { tx ->
                        TransactionRowCard(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) },
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
