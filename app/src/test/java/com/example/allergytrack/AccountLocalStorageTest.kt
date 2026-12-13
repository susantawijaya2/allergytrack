package com.example.allergytrack

import android.content.SharedPreferences
import com.example.allergytrack.data.AccountDatabaseNames
import com.example.allergytrack.data.AccountLocalStorage
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AccountLocalStorageTest {
    @Test fun sameAccountGetsTheSameDatabaseAndDifferentAccountsAreIsolated() {
        val alice = AccountDatabaseNames.forUser("alice", null)
        assertEquals(alice, AccountDatabaseNames.forUser("alice", null))
        assertNotEquals(alice, AccountDatabaseNames.forUser("bob", null))
        assertEquals("allergytrack-2bd806c97f0e00af1a1fc3328fa763a9269723c8db8fac4f93af71db186d6e90.db", alice)
    }

    @Test fun onlyTheBoundOwnerCanOpenTheLegacyDatabase() {
        assertEquals("allergytrack.db", AccountDatabaseNames.forUser("alice", "alice"))
        assertNotEquals("allergytrack.db", AccountDatabaseNames.forUser("bob", "alice"))
        assertEquals(AccountDatabaseNames.forUser("bob", null), AccountDatabaseNames.forUser("bob", "alice"))
    }

    @Test fun uidCannotIntroduceDirectoriesOrAppearInTheFilename() {
        val uid = "../private/user\\account:หนึ่ง"
        val name = AccountDatabaseNames.forUser(uid, null)
        assertTrue(name.matches(Regex("allergytrack-[0-9a-f]{64}\\.db")))
        assertFalse(name.contains(uid))
        assertFalse(name.contains('/'))
        assertFalse(name.contains('\\'))
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankUidCannotOpenAnyDatabase() {
        AccountDatabaseNames.forUser("  ", null)
    }

    @Test fun failedLegacyClaimDoesNotBecomeVisibleOnRetry() = runTest {
        val preferences = MemoryFirstPreferences(failedWrites = 2)
        val storage = AccountLocalStorage(preferences) { true }
        assertThrows(IllegalStateException::class.java) { storage.useLegacy("alice") }
        assertNotEquals("allergytrack.db", storage.databaseName("alice"))
        assertTrue(storage.needsLegacyChoice("alice"))
        assertTrue(storage.needsLegacyChoice("bob"))
        storage.useLegacy("alice")
        assertEquals("allergytrack.db", storage.databaseName("alice"))
        assertThrows(IllegalStateException::class.java) { storage.useLegacy("bob") }
        assertNotEquals("allergytrack.db", storage.databaseName("bob"))
    }

    @Test fun failedEmptyChoiceStillRequiresConsentAndKeepsExistingOwner() = runTest {
        val preferences = MemoryFirstPreferences(failedWrites = 2)
        val storage = AccountLocalStorage(preferences) { true }
        assertThrows(IllegalStateException::class.java) { storage.startEmpty("bob") }
        assertTrue(storage.needsLegacyChoice("bob"))
        storage.useLegacy("alice")
        preferences.failedWrites = 2
        assertThrows(IllegalStateException::class.java) { storage.startEmpty("bob") }
        assertEquals("allergytrack.db", storage.databaseName("alice"))
        assertNotEquals("allergytrack.db", storage.databaseName("bob"))
    }

    /** Mirrors Android's memory-before-disk behavior, including a failed rollback write. */
    private class MemoryFirstPreferences(var failedWrites: Int) : SharedPreferences {
        private val values = mutableMapOf<String, Any?>()
        override fun getAll(): MutableMap<String, *> = values.toMutableMap()
        override fun contains(key: String?) = values.containsKey(key)
        override fun getString(key: String?, defValue: String?) = values[key] as? String ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean) = values[key] as? Boolean ?: defValue
        override fun getInt(key: String?, defValue: Int) = error("Unused")
        override fun getLong(key: String?, defValue: Long) = error("Unused")
        override fun getFloat(key: String?, defValue: Float) = error("Unused")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?) = error("Unused")
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit() = object : SharedPreferences.Editor {
            private val changes = mutableMapOf<String, Any?>()
            override fun putString(key: String?, value: String?) = apply { changes[requireNotNull(key)] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { changes[requireNotNull(key)] = value }
            override fun remove(key: String?) = apply { changes[requireNotNull(key)] = null }
            override fun commit(): Boolean {
                changes.forEach { (key, value) -> if (value == null) values.remove(key) else values[key] = value }
                return if (failedWrites > 0) { failedWrites--; false } else true
            }
            override fun apply() { commit() }
            override fun clear() = error("Unused")
            override fun putInt(key: String?, value: Int) = error("Unused")
            override fun putLong(key: String?, value: Long) = error("Unused")
            override fun putFloat(key: String?, value: Float) = error("Unused")
            override fun putStringSet(key: String?, values: MutableSet<String>?) = error("Unused")
        }
    }
}
