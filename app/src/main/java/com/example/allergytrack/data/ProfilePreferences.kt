package com.example.allergytrack.data

import android.content.Context
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

data class FoodTemplate(val name: String, val ingredients: String)

/** Device-local UI preferences, scoped to the signed-in Firebase UID. */
class ProfilePreferences(context: Context, uid: String) {
    private val accountKey = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
        .joinToString("") { "%02x".format(it) }
    private val preferences = context.applicationContext.getSharedPreferences(
        "profile_$accountKey", Context.MODE_PRIVATE
    )

    val isSetupComplete: Boolean get() = preferences.getBoolean("setup_complete", false)
    val nickname: String get() = preferences.getString("nickname", "") ?: ""
    val watchedFoods: Set<String> get() = preferences.getStringSet("watched_foods", emptySet())?.toSet() ?: emptySet()

    fun save(nickname: String, watchedFoods: Set<String>) {
        preferences.edit()
            .putString("nickname", nickname.trim())
            .putStringSet("watched_foods", watchedFoods.toSet())
            .putBoolean("setup_complete", true)
            .apply()
    }

    fun saveWatchedFoods(watchedFoods: Set<String>) {
        preferences.edit().putStringSet("watched_foods", watchedFoods.toSet()).apply()
    }

    fun readTemplates(): List<FoodTemplate> = try {
        val array = JSONArray(preferences.getString("templates", "[]"))
        (0 until array.length()).mapNotNull { index ->
            val item = array.optJSONObject(index) ?: return@mapNotNull null
            val name = item.optString("name").trim()
            if (name.isEmpty()) null else FoodTemplate(name, item.optString("ingredients"))
        }
    } catch (_: Exception) { emptyList() }

    fun saveTemplate(template: FoodTemplate) {
        val updated = readTemplates().filterNot { it.name.equals(template.name, ignoreCase = true) } + template
        val array = JSONArray()
        updated.forEach { array.put(JSONObject().put("name", it.name).put("ingredients", it.ingredients)) }
        preferences.edit().putString("templates", array.toString()).apply()
    }
}
