package com.example.rakurakulauncher.model

enum class LaunchType {
    INTERNAL_DUMMY,
    EXTERNAL_APP,
    PHONE_DIAL,
    EMERGENCY_SOS;

    companion object {
        fun fromString(value: String): LaunchType {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
                ?: INTERNAL_DUMMY
        }
    }
}

data class TileItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val icon: String = "apps",
    val launchType: LaunchType = LaunchType.INTERNAL_DUMMY,
    val targetScreen: String = "generic_dummy",
    val packageName: String = "",
    val actionOnMissing: String = "PROMPT_INSTALL",
    val buttonColor: String = "BLUE",
    val spanFullWidth: Boolean = false,
    val requiresParentApproval: Boolean = false,
    val appCategory: String = "business"
)

data class OneTouchContact(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val relation: String = "",
    val photoColorHex: String = "#0D47A1"
)

data class TimeLimitConfig(
    val enabled: Boolean = false,
    val dailyLimitMinutes: Int = 90,
    val bedtimeLockHour: Int = -1,
    val testPeriodShortened: Boolean = false
)

data class ProfileConfig(
    val profileId: String,
    val displayName: String,
    val description: String,
    val showClockAndWeather: Boolean = false,
    val showOneTouchDial: Boolean = false,
    val maxOneTouchContacts: Int = 9,
    val kioskLocked: Boolean = false,
    val locationAlwaysVisible: Boolean = false,
    val allowedCategories: List<String> = emptyList(),
    val allowedPackages: List<String> = emptyList(),
    val timeLimit: TimeLimitConfig = TimeLimitConfig(),
    val featuredTileIds: List<String> = emptyList(),
    val oneTouchContacts: List<OneTouchContact> = emptyList(),
    val tiles: List<TileItem> = emptyList()
)

data class GovSurveyCheckItem(
    val id: String,
    val label: String,
    val checked: Boolean = false,
    val checkedAt: String = "",
    val checkedBy: String = ""
)

data class PrivateSurveyRecord(
    val id: String,
    val propertyName: String,
    val address: String,
    val surveyType: String,
    val requestDate: String,
    val status: String // 依頼中 / 回答待ち / 完了
)

object AppCategories {
    val allCategories = listOf(
        "phone" to "電話・通話",
        "camera" to "カメラ",
        "photo" to "写真",
        "line" to "LINE・連絡",
        "map" to "地図",
        "study" to "学習・授業",
        "business" to "業務アプリ",
        "location" to "位置確認",
        "sos" to "緊急・SOS",
        "store_menu" to "店頭案内・注文",
        "external" to "外部アプリ枠",
        "browser" to "ブラウザ",
        "sns" to "SNS",
        "game" to "ゲーム",
        "settings" to "端末設定・ストア"
    )
}
