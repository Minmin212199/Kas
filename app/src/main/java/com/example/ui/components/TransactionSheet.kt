package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.FinancialUtils
import com.example.data.RecorderRole
import com.example.data.ShopCategories
import com.example.data.StaffMemberEntity
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.InkMuted
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    editingTransaction: TransactionEntity?,
    initialType: TransactionType,
    activeRecorderName: String,
    activeRecorderRole: RecorderRole,
    staffMembers: List<StaffMemberEntity>,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember(editingTransaction, initialType) {
        mutableStateOf(editingTransaction?.transactionType ?: initialType)
    }
    var selectedCategory by remember(editingTransaction, selectedType) {
        val defaults = ShopCategories.forType(selectedType)
        val existingCat = editingTransaction?.takeIf { it.transactionType == selectedType }?.category
        mutableStateOf(existingCat ?: defaults.first())
    }
    var amountText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.amount?.toString() ?: "")
    }
    var titleText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.title ?: "")
    }
    var notesText by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.notes ?: "")
    }
    var selectedTimestamp by remember(editingTransaction) {
        mutableLongStateOf(editingTransaction?.timestamp ?: System.currentTimeMillis())
    }
    var selectedRecorderName by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.recordedBy ?: activeRecorderName)
    }
    var selectedRecorderRole by remember(editingTransaction) {
        mutableStateOf(editingTransaction?.role ?: activeRecorderRole)
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
    val typeVisual = visualForType(selectedType)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editingTransaction == null) "Catat Transaksi Baru" else "Ubah Catatan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (editingTransaction != null && onDelete != null) {
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = ExpenseRed),
                        modifier = Modifier.testTag("delete_transaction_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus transaksi",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hapus")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Type selector
            Text(
                text = "Jenis Catatan",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TransactionType.entries.forEach { type ->
                    val isSelected = selectedType == type
                    val tv = visualForType(type)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedType = type
                                selectedCategory = ShopCategories.forType(type).first()
                            }
                            .testTag("type_chip_${type.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) tv.bgColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) tv.color else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            Text(
                                text = when (type) {
                                    TransactionType.PENDAPATAN -> "Masuk"
                                    TransactionType.PENGELUARAN -> "Keluar"
                                    TransactionType.MODAL -> "Modal"
                                    TransactionType.TABUNGAN -> "Tabung"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) tv.color else InkMuted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Amount input + quick preset chips
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(12)
                    amountError = null
                },
                label = { Text("Nominal (Rp)") },
                placeholder = { Text("Contoh: 50000") },
                prefix = { Text("Rp ", fontWeight = FontWeight.Bold) },
                supportingText = {
                    if (amountError != null) {
                        Text(amountError!!, color = ExpenseRed)
                    } else if (parsedAmount > 0) {
                        Text("Terbaca: ${FinancialUtils.formatRupiah(parsedAmount)}")
                    }
                },
                isError = amountError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input"),
            )

            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val presets = listOf(
                    10_000L to "10rb",
                    25_000L to "25rb",
                    50_000L to "50rb",
                    100_000L to "100rb",
                    250_000L to "250rb",
                    500_000L to "500rb",
                )
                presets.forEach { (value, label) ->
                    FilterChip(
                        selected = parsedAmount == value,
                        onClick = {
                            amountText = value.toString()
                            amountError = null
                        },
                        label = { Text(label) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Category chips
            Text(
                text = "Kategori ${selectedType.label}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ShopCategories.forType(selectedType).forEach { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = typeVisual.bgColor,
                            selectedLabelColor = typeVisual.color,
                            selectedLeadingIconColor = typeVisual.color,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Title & Notes
            OutlinedTextField(
                value = titleText,
                onValueChange = { titleText = it },
                label = { Text("Keterangan Singkat (Opsional)") },
                placeholder = { Text("Misal: Fotocopy 150 lbr / Beli HVS A4") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("title_input"),
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text("Catatan Tambahan (Opsional)") },
                placeholder = { Text("Nomor nota, nama pelanggan, dll.") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Date picker row
            Text(
                text = "Tanggal Transaksi",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val now = System.currentTimeMillis()
                FilterChip(
                    selected = isSameCalendarDay(selectedTimestamp, now),
                    onClick = { selectedTimestamp = mergeDateWithCurrentTime(now, selectedTimestamp) },
                    label = { Text("Hari Ini") },
                )
                val yesterday = now - 86_400_000L
                FilterChip(
                    selected = isSameCalendarDay(selectedTimestamp, yesterday),
                    onClick = { selectedTimestamp = mergeDateWithCurrentTime(yesterday, selectedTimestamp) },
                    label = { Text("Kemarin") },
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Pilih tanggal",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(FinancialUtils.formatDateShort(selectedTimestamp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6. Recorder selector
            Text(
                text = "Dicatat Oleh",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val options = staffMembers.ifEmpty {
                    listOf(
                        StaffMemberEntity(id = -1, name = "Pemilik", role = RecorderRole.PEMILIK.name),
                        StaffMemberEntity(id = -2, name = "Karyawan", role = RecorderRole.KARYAWAN.name),
                    )
                }
                options.forEach { member ->
                    val isSelected = selectedRecorderName == member.name &&
                        selectedRecorderRole == member.recorderRole
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedRecorderName = member.name
                            selectedRecorderRole = member.recorderRole
                        },
                        label = { Text("${member.name} (${member.recorderRole.label})") },
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    if (parsedAmount <= 0L) {
                        amountError = "Masukkan nominal lebih dari Rp 0"
                        return@Button
                    }
                    val finalTitle = titleText.trim().ifEmpty { selectedCategory }
                    val tx = TransactionEntity(
                        id = editingTransaction?.id ?: 0L,
                        type = selectedType.name,
                        category = selectedCategory,
                        amount = parsedAmount,
                        title = finalTitle,
                        notes = notesText.trim(),
                        recordedBy = selectedRecorderName,
                        recorderRole = selectedRecorderRole.name,
                        timestamp = selectedTimestamp,
                        createdAt = editingTransaction?.createdAt ?: System.currentTimeMillis(),
                    )
                    onSave(tx)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = typeVisual.color,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button"),
            ) {
                Text(
                    text = if (editingTransaction == null) "Simpan Catatan" else "Simpan Perubahan",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedTimestamp)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = datePickerState.selectedDateMillis
                        if (picked != null) {
                            selectedTimestamp = mergeDateWithCurrentTime(picked, selectedTimestamp)
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && editingTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Catatan Ini?") },
            text = {
                Text(
                    "Catatan \"${editingTransaction.title}\" sebesar ${FinancialUtils.formatRupiah(editingTransaction.amount)} akan dihapus permanen dari laporan offline.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingTransaction.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
fun PinVerificationDialog(
    title: String,
    subtitle: String,
    expectedPin: String,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it.filter { ch -> ch.isDigit() }.take(6)
                        errorMsg = null
                    },
                    label = { Text("PIN Pemilik") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg -> { Text(msg, color = ExpenseRed) } },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput == expectedPin) {
                        onSuccess()
                    } else {
                        errorMsg = "PIN tidak sesuai"
                    }
                },
            ) {
                Text("Lanjutkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

private fun isSameCalendarDay(aMillis: Long, bMillis: Long): Boolean {
    val a = Calendar.getInstance().apply { timeInMillis = aMillis }
    val b = Calendar.getInstance().apply { timeInMillis = bMillis }
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
}

private fun mergeDateWithCurrentTime(dateMillis: Long, timeSourceMillis: Long): Long {
    val target = Calendar.getInstance().apply { timeInMillis = dateMillis }
    val timeSrc = Calendar.getInstance().apply { timeInMillis = timeSourceMillis }
    target.set(Calendar.HOUR_OF_DAY, timeSrc.get(Calendar.HOUR_OF_DAY))
    target.set(Calendar.MINUTE, timeSrc.get(Calendar.MINUTE))
    target.set(Calendar.SECOND, timeSrc.get(Calendar.SECOND))
    return target.timeInMillis
}
