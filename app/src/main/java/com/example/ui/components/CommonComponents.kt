package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryBreakdown
import com.example.data.ChartBucket
import com.example.data.FinancialUtils
import com.example.data.RecorderRole
import com.example.data.ShopCategories
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.theme.CapitalAmber
import com.example.ui.theme.CapitalAmberBg
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedBg
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenBg
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SavingsIndigo
import com.example.ui.theme.SavingsIndigoBg

data class TypeVisual(
    val color: Color,
    val bgColor: Color,
    val icon: ImageVector,
)

fun visualForType(type: TransactionType): TypeVisual = when (type) {
    TransactionType.PENDAPATAN -> TypeVisual(IncomeGreen, IncomeGreenBg, Icons.Rounded.ReceiptLong)
    TransactionType.PENGELUARAN -> TypeVisual(ExpenseRed, ExpenseRedBg, Icons.Rounded.ShoppingBag)
    TransactionType.MODAL -> TypeVisual(CapitalAmber, CapitalAmberBg, Icons.Rounded.AccountBalanceWallet)
    TransactionType.TABUNGAN -> TypeVisual(SavingsIndigo, SavingsIndigoBg, Icons.Rounded.Savings)
}

fun iconForCategory(category: String, type: TransactionType): ImageVector = when (category) {
    "Toko Buku" -> Icons.Rounded.MenuBook
    "Fotocopy" -> Icons.Rounded.Print
    "Pengetikan" -> Icons.Rounded.Keyboard
    "Jilid & Laminating" -> Icons.Rounded.Layers
    "Kertas & Tinta" -> Icons.Rounded.Description
    "Stok Buku & ATK" -> Icons.Rounded.ShoppingBag
    "Listrik & WiFi" -> Icons.Rounded.ElectricBolt
    "Perawatan Mesin" -> Icons.Rounded.Build
    "Gaji Karyawan" -> Icons.Rounded.Groups
    "Modal Awal", "Tambah Modal", "Modal Barang & Mesin" -> Icons.Rounded.AccountBalanceWallet
    "Setor Tabungan", "Tarik Tabungan" -> Icons.Rounded.Savings
    else -> visualForType(type).icon
}

@Composable
fun TransactionRowCard(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val type = transaction.transactionType
    val visual = visualForType(type)
    val icon = iconForCategory(transaction.category, type)

    val amountDisplay = when (type) {
        TransactionType.PENDAPATAN -> FinancialUtils.formatRupiah(transaction.amount, showSign = true)
        TransactionType.PENGELUARAN -> FinancialUtils.formatRupiah(-transaction.amount)
        TransactionType.MODAL -> FinancialUtils.formatRupiah(transaction.amount, showSign = true)
        TransactionType.TABUNGAN -> {
            if (transaction.category == ShopCategories.SAVINGS_WITHDRAWAL) {
                FinancialUtils.formatRupiah(-transaction.amount)
            } else {
                FinancialUtils.formatRupiah(transaction.amount)
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("transaction_card_${transaction.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(visual.bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = transaction.category,
                    tint = visual.color,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title.ifBlank { transaction.category },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${transaction.category} • ${FinancialUtils.formatTime(transaction.timestamp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                RecorderBadge(
                    name = transaction.recordedBy,
                    role = transaction.role,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = amountDisplay,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = visual.color,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = visual.bgColor,
                ) {
                    Text(
                        text = type.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = visual.color,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun RecorderBadge(
    name: String,
    role: RecorderRole,
    modifier: Modifier = Modifier,
) {
    val badgeBg = if (role == RecorderRole.PEMILIK) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val badgeFg = if (role == RecorderRole.PEMILIK) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = badgeBg.copy(alpha = 0.7f),
    ) {
        Text(
            text = "Oleh: $name (${role.label})",
            style = MaterialTheme.typography.labelSmall,
            color = badgeFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun PeriodChartCard(
    title: String,
    subtitle: String,
    buckets: List<ChartBucket>,
    modifier: Modifier = Modifier,
) {
    val maxVal = buckets.maxOfOrNull { maxOf(it.income, it.expense) } ?: 0L

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = IncomeGreen, label = "Masuk")
                    LegendDot(color = ExpenseRed, label = "Keluar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (maxVal <= 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Grafik akan tampil otomatis setelah ada catatan pendapatan atau pengeluaran.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            } else {
                Text(
                    text = "Puncak: ${FinancialUtils.formatCompactRupiah(maxVal)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
                Spacer(modifier = Modifier.height(8.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                ) {
                    val chartHeight = size.height
                    val groupCount = buckets.size.coerceAtLeast(1)
                    val groupWidth = size.width / groupCount
                    val barWidth = (groupWidth * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())
                    val gap = (barWidth * 0.28f).coerceAtLeast(2.dp.toPx())
                    val corner = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                    // Subtle horizontal grid lines
                    val gridSteps = 3
                    for (i in 0..gridSteps) {
                        val y = chartHeight * (i.toFloat() / gridSteps.toFloat())
                        drawLine(
                            color = HairlineBorder,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    buckets.forEachIndexed { index, bucket ->
                        val centerX = groupWidth * index + groupWidth / 2f
                        val incomeHeight = (bucket.income.toFloat() / maxVal.toFloat()) * (chartHeight - 4.dp.toPx())
                        val expenseHeight = (bucket.expense.toFloat() / maxVal.toFloat()) * (chartHeight - 4.dp.toPx())

                        if (bucket.income > 0) {
                            val h = incomeHeight.coerceAtLeast(4.dp.toPx())
                            drawRoundRect(
                                color = IncomeGreen,
                                topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - h),
                                size = Size(barWidth, h),
                                cornerRadius = corner,
                            )
                        }
                        if (bucket.expense > 0) {
                            val h = expenseHeight.coerceAtLeast(4.dp.toPx())
                            drawRoundRect(
                                color = ExpenseRed,
                                topLeft = Offset(centerX + gap / 2f, chartHeight - h),
                                size = Size(barWidth, h),
                                cornerRadius = corner,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    buckets.forEach { bucket ->
                        Text(
                            text = bucket.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
        )
    }
}

@Composable
fun CategoryBreakdownCard(
    title: String,
    items: List<CategoryBreakdown>,
    accentColor: Color,
    trackColor: Color,
    emptyMessage: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (items.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items.forEach { item ->
                        val pct = (item.fraction * 100).toInt()
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${item.category} (${item.count}x)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${FinancialUtils.formatRupiah(item.amount)} • $pct%",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = accentColor,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { item.fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accentColor,
                                trackColor = trackColor,
                                strokeCap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier.testTag("empty_state_action_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}
