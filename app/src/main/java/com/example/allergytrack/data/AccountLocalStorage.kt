package com.example.allergytrack.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.first
import java.security.MessageDigest

/** Keeps existing local records with one chosen account and isolates every other account. */
class AccountLocalStorage internal constructor(
    private val preferences: SharedPreferences,
    private val hasLegacyRecords: suspend () -> Boolean
) {
    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences("account_local_storage", Context.MODE_PRIVATE),
        legacyReader(context)
    )

    suspend fun needsLegacyChoice(uid: String): Boolean {
        val choiceKey = choiceKey(uid)
        fun isUnclaimed() = synchronized(lock) {
            preferences.getString(LEGACY_OWNER, null) == null && !preferences.getBoolean(choiceKey, false)
        }
        if (!isUnclaimed()) return false
        return hasLegacyRecords() && isUnclaimed()
    }

    fun useLegacy(uid: String) = saveChoice(uid, bindLegacy = true)

    fun startEmpty(uid: String) = saveChoice(uid, bindLegacy = false)

    private fun saveChoice(uid: String, bindLegacy: Boolean) = synchronized(lock) {
        val key = choiceKey(uid)
        val owner = preferences.getString(LEGACY_OWNER, null)
        if (bindLegacy) check(owner == null || owner == uid) { "Catatan lokal telah terhubung ke akun lain." }
        val hadChoice = preferences.contains(key)
        val oldChoice = preferences.getBoolean(key, false)
        val edit = preferences.edit().putBoolean(key, true)
        if (bindLegacy) edit.putString(LEGACY_OWNER, uid)
        if (!edit.commit()) {
            // SharedPreferences changes memory even when its disk write fails.
            val rollback = preferences.edit()
            if (owner == null) rollback.remove(LEGACY_OWNER) else rollback.putString(LEGACY_OWNER, owner)
            if (hadChoice) rollback.putBoolean(key, oldChoice) else rollback.remove(key)
            rollback.commit()
            error("Pilihan penyimpanan belum dapat disimpan. Silakan coba lagi.")
        }
    }

    fun databaseName(uid: String): String = synchronized(lock) {
        AccountDatabaseNames.forUser(uid, preferences.getString(LEGACY_OWNER, null))
    }

    private fun choiceKey(uid: String) = "legacy_choice_${AccountDatabaseNames.forUser(uid, null)}"

    private companion object {
        const val LEGACY_OWNER = "legacy_owner_uid"
        val lock = Any()
        fun legacyReader(context: Context): suspend () -> Boolean {
            val appContext = context.applicationContext
            return {
                appContext.getDatabasePath(AccountDatabaseNames.LEGACY).exists() &&
                    AllergyDatabase.getInstance(appContext).allergyRecordDao().observeAll().first().isNotEmpty()
            }
        }
    }
}

internal object AccountDatabaseNames {
    const val LEGACY = "allergytrack.db"

    fun forUser(uid: String, legacyOwner: String?): String {
        require(uid.isNotBlank()) { "UID akun tidak boleh kosong." }
        if (uid == legacyOwner) return LEGACY
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
        return "allergytrack-$hex.db"
    }
}
