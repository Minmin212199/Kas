package com.example.data

enum class TransactionType(
    val label: String,
    val shortLabel: String,
) {
    PENDAPATAN("Pendapatan", "Masuk"),
    PENGELUARAN("Pengeluaran", "Keluar"),
    MODAL("Modal Usaha", "Modal"),
    TABUNGAN("Tabungan", "Tabungan");

    companion object {
        fun fromString(value: String): TransactionType =
            entries.firstOrNull { it.name == value } ?: PENDAPATAN
    }
}

enum class RecorderRole(val label: String) {
    PEMILIK("Pemilik"),
    KARYAWAN("Karyawan");

    companion object {
        fun fromString(value: String): RecorderRole =
            entries.firstOrNull { it.name == value } ?: KARYAWAN
    }
}

enum class RecapPeriod(val label: String) {
    HARIAN("Harian"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan"),
    TAHUNAN("Tahunan"),
}

object ShopCategories {
    val incomeCategories = listOf(
        "Toko Buku",
        "Fotocopy",
        "Pengetikan",
        "Jilid & Laminating",
        "Pendapatan Lain",
    )

    val expenseCategories = listOf(
        "Kertas & Tinta",
        "Stok Buku & ATK",
        "Listrik & WiFi",
        "Perawatan Mesin",
        "Gaji Karyawan",
        "Operasional Lain",
    )

    val capitalCategories = listOf(
        "Modal Awal",
        "Tambah Modal",
        "Modal Barang & Mesin",
    )

    val savingsCategories = listOf(
        "Setor Tabungan",
        "Tarik Tabungan",
    )

    const val SAVINGS_WITHDRAWAL = "Tarik Tabungan"

    fun forType(type: TransactionType): List<String> = when (type) {
        TransactionType.PENDAPATAN -> incomeCategories
        TransactionType.PENGELUARAN -> expenseCategories
        TransactionType.MODAL -> capitalCategories
        TransactionType.TABUNGAN -> savingsCategories
    }
}
