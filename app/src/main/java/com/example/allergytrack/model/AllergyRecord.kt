package com.example.allergytrack.model

data class AllergyRecord(
    val id: Long = System.currentTimeMillis(),
    val tanggalPaparan: String,
    val jamMakan: String,
    val namaMakanan: String,
    val kategoriKeluhan: String,
    val jamKeluhan: String,
    val tindakan: String = "",
    val catatanTambahan: String = "",
    val mutationId: String? = null
)

fun AllergyRecord.toFormState(): AllergyFormState {
    val category = kategoriKeluhan.trim()
    val isOtherWithDetail = category.startsWith("${AllergyCategories.LAINNYA} (") && category.endsWith(")")
    val standard = category in AllergyCategories.list
    return AllergyFormState(
        tanggalPaparan = tanggalPaparan,
        jamMakan = jamMakan,
        namaMakanan = namaMakanan,
        kategoriKeluhan = when {
            isOtherWithDetail -> AllergyCategories.LAINNYA
            standard -> category
            else -> AllergyCategories.LAINNYA
        },
        keluhanLainnya = when {
            isOtherWithDetail -> category.removePrefix("${AllergyCategories.LAINNYA} (").removeSuffix(")")
            standard -> ""
            else -> category
        },
        jamKeluhan = jamKeluhan,
        tindakan = tindakan,
        catatanTambahan = catatanTambahan
    )
}

object AllergyCategories {
    const val KULIT = "Kulit"
    const val PENCERNAAN = "Pencernaan"
    const val PERNAPASAN = "Pernapasan"
    const val LAINNYA = "Lainnya"

    val list = listOf(KULIT, PENCERNAAN, PERNAPASAN, LAINNYA)
}
