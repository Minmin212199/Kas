package com.example.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val staffDao: StaffDao,
    private val preferencesRepository: ShopPreferencesRepository,
) {
    val transactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val staffMembers: Flow<List<StaffMemberEntity>> = staffDao.getAllStaff()
    val shopSettings: Flow<ShopSettings> = preferencesRepository.settings

    suspend fun ensureDefaultStaffSeeded() {
        if (staffDao.count() == 0) {
            staffDao.insert(StaffMemberEntity(name = "Pemilik", role = RecorderRole.PEMILIK.name))
            staffDao.insert(StaffMemberEntity(name = "Karyawan", role = RecorderRole.KARYAWAN.name))
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    suspend fun deleteTransaction(id: Long) =
        transactionDao.deleteById(id)

    suspend fun addStaffMember(name: String, role: RecorderRole) {
        val cleanName = name.trim()
        if (cleanName.isNotEmpty()) {
            staffDao.insert(StaffMemberEntity(name = cleanName, role = role.name))
        }
    }

    suspend fun deleteStaffMember(id: Long) =
        staffDao.deleteById(id)

    suspend fun updateShopName(name: String) =
        preferencesRepository.updateShopName(name)

    suspend fun setActiveRecorder(name: String, role: RecorderRole) =
        preferencesRepository.setActiveRecorder(name, role)

    suspend fun updateOwnerPin(pin: String) =
        preferencesRepository.updateOwnerPin(pin)
}
