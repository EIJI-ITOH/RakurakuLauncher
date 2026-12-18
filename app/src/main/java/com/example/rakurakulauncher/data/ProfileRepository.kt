package com.example.rakurakulauncher.data

import android.content.Context
import com.example.rakurakulauncher.model.GovSurveyCheckItem
import com.example.rakurakulauncher.model.LaunchType
import com.example.rakurakulauncher.model.OneTouchContact
import com.example.rakurakulauncher.model.ProfileConfig
import com.example.rakurakulauncher.model.TileItem
import com.example.rakurakulauncher.model.TimeLimitConfig
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ProfileRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("rakuraku_launcher_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CURRENT_PROFILE_ID = "current_profile_id"
        private const val KEY_ADMIN_PIN = "admin_pin"
        private const val KEY_PROFILE_OVERRIDE_PREFIX = "profile_override_"
        private const val KEY_USED_SECONDS_PREFIX = "used_seconds_"
        private const val KEY_UNLOCKED_UNTIL = "unlocked_until_ms"
        private const val KEY_GOV_SURVEY_PREFIX = "gov_survey_"

        val PROFILE_IDS = listOf(
            "elderly",
            "company_rentalcar",
            "company_realestate",
            "kids_upper",
            "kids_junior_high",
            "store",
            "school"
        )
    }

    fun getCurrentProfileId(): String {
        return prefs.getString(KEY_CURRENT_PROFILE_ID, "elderly") ?: "elderly"
    }

    fun setCurrentProfileId(profileId: String) {
        prefs.edit().putString(KEY_CURRENT_PROFILE_ID, profileId).apply()
    }

    fun getAdminPin(): String {
        return prefs.getString(KEY_ADMIN_PIN, "0000") ?: "0000"
    }

    fun setAdminPin(newPin: String) {
        prefs.edit().putString(KEY_ADMIN_PIN, newPin).apply()
    }

    fun getAllProfiles(): List<ProfileConfig> {
        return PROFILE_IDS.map { loadProfile(it) }
    }

    fun loadProfile(profileId: String): ProfileConfig {
        val overrideJson = prefs.getString(KEY_PROFILE_OVERRIDE_PREFIX + profileId, null)
        if (!overrideJson.isNullOrBlank()) {
            runCatching { return parseProfileJson(overrideJson) }
        }
        return loadDefaultProfileFromAssets(profileId)
    }

    fun loadDefaultProfileFromAssets(profileId: String): ProfileConfig {
        val jsonText = context.assets.open("profiles/$profileId.json")
            .bufferedReader()
            .use { it.readText() }
        return parseProfileJson(jsonText)
    }

    fun saveProfileOverride(profile: ProfileConfig) {
        val json = serializeProfileToJson(profile)
        prefs.edit().putString(KEY_PROFILE_OVERRIDE_PREFIX + profile.profileId, json).apply()
    }

    fun resetProfileToDefault(profileId: String): ProfileConfig {
        prefs.edit().remove(KEY_PROFILE_OVERRIDE_PREFIX + profileId).apply()
        return loadDefaultProfileFromAssets(profileId)
    }

    /**
     * 許可リストにないタイルはホームに表示せず、起動もしない
     */
    fun getAllowedTiles(profile: ProfileConfig): List<TileItem> {
        return profile.tiles.filter { isTileAllowed(profile, it) }
    }

    fun isTileAllowed(profile: ProfileConfig, tile: TileItem): Boolean {
        val categoryAllowed = profile.allowedCategories.contains(tile.appCategory)
        if (!categoryAllowed) return false
        if (tile.launchType == LaunchType.EXTERNAL_APP && profile.allowedPackages.isNotEmpty()) {
            return profile.allowedPackages.contains(tile.packageName)
        }
        return true
    }

    // --- 利用時間制限関連 ---

    private fun todayKey(profileId: String): String {
        val day = SimpleDateFormat("yyyyMMdd", Locale.JAPAN).format(Date())
        return "${KEY_USED_SECONDS_PREFIX}${profileId}_$day"
    }

    fun getUsedMinutesToday(profileId: String): Int {
        val seconds = prefs.getInt(todayKey(profileId), 0)
        return seconds / 60
    }

    fun addUsageSeconds(profileId: String, deltaSeconds: Int) {
        val key = todayKey(profileId)
        val current = prefs.getInt(key, 0)
        prefs.edit().putInt(key, current + deltaSeconds).apply()
    }

    fun resetTodayUsage(profileId: String) {
        prefs.edit().putInt(todayKey(profileId), 0).apply()
    }

    fun temporarilyUnlock(minutes: Int = 30) {
        val until = System.currentTimeMillis() + minutes * 60_000L
        prefs.edit().putLong(KEY_UNLOCKED_UNTIL, until).apply()
    }

    fun checkTimeLockReason(profile: ProfileConfig): String? {
        val limit = profile.timeLimit
        if (!limit.enabled) return null

        val unlockedUntil = prefs.getLong(KEY_UNLOCKED_UNTIL, 0L)
        if (System.currentTimeMillis() < unlockedUntil) {
            return null
        }

        val effectiveMinutes = if (limit.testPeriodShortened) {
            (limit.dailyLimitMinutes / 2).coerceAtLeast(15)
        } else {
            limit.dailyLimitMinutes
        }

        val usedMinutes = getUsedMinutesToday(profile.profileId)
        if (effectiveMinutes > 0 && usedMinutes >= effectiveMinutes) {
            return "1日の利用制限時間（${effectiveMinutes}分）に達しました。"
        }

        if (limit.bedtimeLockHour in 0..23) {
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            if (currentHour >= limit.bedtimeLockHour || currentHour < 6) {
                return "夜間ロック時間（${limit.bedtimeLockHour}時〜翌朝6時）のためお休み中です。"
            }
        }
        return null
    }

    // --- 不動産：役所調査チェックリスト保存 ---

    fun loadGovSurveyChecklist(): List<GovSurveyCheckItem> {
        val defaultItems = listOf(
            GovSurveyCheckItem("city_plan", "都市計画（市街化区域・調整区域）"),
            GovSurveyCheckItem("zoning", "用途地域"),
            GovSurveyCheckItem("building_ratio", "建ぺい率・容積率"),
            GovSurveyCheckItem("road_type", "道路種別・幅員"),
            GovSurveyCheckItem("road_frontage", "接道状況（2m以上等）"),
            GovSurveyCheckItem("utilities", "上下水道・ガス"),
            GovSurveyCheckItem("hazard", "ハザードマップ（洪水・土砂・津波）"),
            GovSurveyCheckItem("legal_limit", "法令制限（文化財・景観・斜線等）")
        )
        return defaultItems.map { item ->
            val saved = prefs.getString(KEY_GOV_SURVEY_PREFIX + item.id, null)
            if (saved != null) {
                runCatching {
                    val obj = JSONObject(saved)
                    item.copy(
                        checked = obj.optBoolean("checked", false),
                        checkedAt = obj.optString("checkedAt", ""),
                        checkedBy = obj.optString("checkedBy", "")
                    )
                }.getOrDefault(item)
            } else {
                item
            }
        }
    }

    fun saveGovSurveyItem(item: GovSurveyCheckItem) {
        val obj = JSONObject().apply {
            put("checked", item.checked)
            put("checkedAt", item.checkedAt)
            put("checkedBy", item.checkedBy)
        }
        prefs.edit().putString(KEY_GOV_SURVEY_PREFIX + item.id, obj.toString()).apply()
    }

    // --- JSON パース & シリアライズ ---

    private fun parseProfileJson(jsonText: String): ProfileConfig {
        val root = JSONObject(jsonText)
        val timeObj = root.optJSONObject("timeLimit")
        val timeLimit = if (timeObj != null) {
            TimeLimitConfig(
                enabled = timeObj.optBoolean("enabled", false),
                dailyLimitMinutes = timeObj.optInt("dailyLimitMinutes", 90),
                bedtimeLockHour = timeObj.optInt("bedtimeLockHour", -1),
                testPeriodShortened = timeObj.optBoolean("testPeriodShortened", false)
            )
        } else {
            TimeLimitConfig()
        }

        val allowedCategories = jsonArrayToStringList(root.optJSONArray("allowedCategories"))
        val allowedPackages = jsonArrayToStringList(root.optJSONArray("allowedPackages"))
        val featuredTileIds = jsonArrayToStringList(root.optJSONArray("featuredTileIds"))

        val contacts = mutableListOf<OneTouchContact>()
        val contactsArr = root.optJSONArray("oneTouchContacts")
        if (contactsArr != null) {
            for (i in 0 until contactsArr.length()) {
                val c = contactsArr.getJSONObject(i)
                contacts.add(
                    OneTouchContact(
                        id = c.optString("id", "ot_$i"),
                        name = c.optString("name", ""),
                        phoneNumber = c.optString("phoneNumber", ""),
                        relation = c.optString("relation", ""),
                        photoColorHex = c.optString("photoColorHex", "#0D47A1")
                    )
                )
            }
        }

        val tiles = mutableListOf<TileItem>()
        val tilesArr = root.optJSONArray("tiles")
        if (tilesArr != null) {
            for (i in 0 until tilesArr.length()) {
                val t = tilesArr.getJSONObject(i)
                tiles.add(
                    TileItem(
                        id = t.optString("id", "tile_$i"),
                        title = t.optString("title", ""),
                        subtitle = t.optString("subtitle", ""),
                        icon = t.optString("icon", "apps"),
                        launchType = LaunchType.fromString(t.optString("launchType", "INTERNAL_DUMMY")),
                        targetScreen = t.optString("targetScreen", "generic_dummy"),
                        packageName = t.optString("packageName", ""),
                        actionOnMissing = t.optString("actionOnMissing", "PROMPT_INSTALL"),
                        buttonColor = t.optString("buttonColor", "BLUE"),
                        spanFullWidth = t.optBoolean("spanFullWidth", false),
                        requiresParentApproval = t.optBoolean("requiresParentApproval", false),
                        appCategory = t.optString("appCategory", "business")
                    )
                )
            }
        }

        return ProfileConfig(
            profileId = root.getString("profileId"),
            displayName = root.optString("displayName", root.getString("profileId")),
            description = root.optString("description", ""),
            showClockAndWeather = root.optBoolean("showClockAndWeather", false),
            showOneTouchDial = root.optBoolean("showOneTouchDial", false),
            maxOneTouchContacts = root.optInt("maxOneTouchContacts", 9),
            kioskLocked = root.optBoolean("kioskLocked", false),
            locationAlwaysVisible = root.optBoolean("locationAlwaysVisible", false),
            allowedCategories = allowedCategories,
            allowedPackages = allowedPackages,
            timeLimit = timeLimit,
            featuredTileIds = featuredTileIds,
            oneTouchContacts = contacts,
            tiles = tiles
        )
    }

    private fun serializeProfileToJson(profile: ProfileConfig): String {
        val root = JSONObject().apply {
            put("profileId", profile.profileId)
            put("displayName", profile.displayName)
            put("description", profile.description)
            put("showClockAndWeather", profile.showClockAndWeather)
            put("showOneTouchDial", profile.showOneTouchDial)
            put("maxOneTouchContacts", profile.maxOneTouchContacts)
            put("kioskLocked", profile.kioskLocked)
            put("locationAlwaysVisible", profile.locationAlwaysVisible)
            put("allowedCategories", JSONArray(profile.allowedCategories))
            put("allowedPackages", JSONArray(profile.allowedPackages))
            put("featuredTileIds", JSONArray(profile.featuredTileIds))
            put("timeLimit", JSONObject().apply {
                put("enabled", profile.timeLimit.enabled)
                put("dailyLimitMinutes", profile.timeLimit.dailyLimitMinutes)
                put("bedtimeLockHour", profile.timeLimit.bedtimeLockHour)
                put("testPeriodShortened", profile.timeLimit.testPeriodShortened)
            })
            put("oneTouchContacts", JSONArray().apply {
                profile.oneTouchContacts.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("phoneNumber", c.phoneNumber)
                        put("relation", c.relation)
                        put("photoColorHex", c.photoColorHex)
                    })
                }
            })
            put("tiles", JSONArray().apply {
                profile.tiles.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("subtitle", t.subtitle)
                        put("icon", t.icon)
                        put("launchType", t.launchType.name)
                        put("targetScreen", t.targetScreen)
                        put("packageName", t.packageName)
                        put("actionOnMissing", t.actionOnMissing)
                        put("buttonColor", t.buttonColor)
                        put("spanFullWidth", t.spanFullWidth)
                        put("requiresParentApproval", t.requiresParentApproval)
                        put("appCategory", t.appCategory)
                    })
                }
            })
        }
        return root.toString()
    }

    private fun jsonArrayToStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return List(array.length()) { idx -> array.optString(idx) }.filter { it.isNotBlank() }
    }
}
