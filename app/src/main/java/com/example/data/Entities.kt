package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val category: String,
    val amount: Long,
    val title: String,
    val notes: String = "",
    val recordedBy: String,
    val recorderRole: String,
    val timestamp: Long,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val transactionType: TransactionType
        get() = TransactionType.fromString(type)

    val role: RecorderRole
        get() = RecorderRole.fromString(recorderRole)
}

@Entity(tableName = "staff_members")
data class StaffMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val recorderRole: RecorderRole
        get() = RecorderRole.fromString(role)
}
