package com.example.rakurakulauncher.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rakurakulauncher.model.AppCategories
import com.example.rakurakulauncher.model.LaunchType
import com.example.rakurakulauncher.model.OneTouchContact
import com.example.rakurakulauncher.model.ProfileConfig
import com.example.rakurakulauncher.model.TileItem
import com.example.rakurakulauncher.ui.components.ReturnHomeHeader
import com.example.rakurakulauncher.ui.theme.RakurakuColors
import java.util.UUID

private enum class AdminTab(val label: String) {
    PROFILE("プロファイル"),
    TILES("タイル編集"),
    WHITELIST("許可リスト"),
    ONETOUCH("ワンタッチ"),
    TIME_AND_PIN("時間・PIN")
}

@Composable
fun AdminScreen(
    currentProfile: ProfileConfig,
    allProfiles: List<ProfileConfig>,
    currentPin: String,
    usedMinutesToday: Int,
    onSwitchProfile: (String) -> Unit,
    onUpdateProfile: (ProfileConfig) -> Unit,
    onResetProfileToDefault: (String) -> Unit,
    onResetTodayUsage: (String) -> Unit,
    onChangePin: (String) -> Unit,
    onReturnHome: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(AdminTab.PROFILE) }
    var statusMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(
            screenTitle = "管理者モード",
            onReturnHome = onReturnHome
        )

        if (statusMessage.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
            ) {
                Text(
                    text = statusMessage,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.DeepGreen,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // タブ切り替えボタン（シングルタップ）
        val tabRows = AdminTab.entries.chunked(2)
        tabRows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Button(
                        onClick = {
                            selectedTab = tab
                            statusMessage = ""
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) RakurakuColors.DeepGreen else RakurakuColors.DeepBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            AdminTab.PROFILE -> {
                ProfileSwitcherSection(
                    currentProfileId = currentProfile.profileId,
                    allProfiles = allProfiles,
                    onSelect = { id ->
                        onSwitchProfile(id)
                        statusMessage = "プロファイルを切り替えました"
                    }
                )
            }
            AdminTab.TILES -> {
                TileEditorSection(
                    profile = currentProfile,
                    onSave = { updated ->
                        onUpdateProfile(updated)
                        statusMessage = "タイルを保存しました"
                    }
                )
            }
            AdminTab.WHITELIST -> {
                WhitelistEditorSection(
                    profile = currentProfile,
                    onSave = { updated ->
                        onUpdateProfile(updated)
                        statusMessage = "許可リストを更新しました"
                    }
                )
            }
            AdminTab.ONETOUCH -> {
                OneTouchEditorSection(
                    profile = currentProfile,
                    onSave = { updated ->
                        onUpdateProfile(updated)
                        statusMessage = "ワンタッチダイヤルを保存しました"
                    }
                )
            }
            AdminTab.TIME_AND_PIN -> {
                TimeAndPinSection(
                    profile = currentProfile,
                    currentPin = currentPin,
                    usedMinutesToday = usedMinutesToday,
                    onSaveProfile = { updated ->
                        onUpdateProfile(updated)
                        statusMessage = "利用時間設定を保存しました"
                    },
                    onResetTodayUsage = {
                        onResetTodayUsage(currentProfile.profileId)
                        statusMessage = "本日の利用時間をリセットしました"
                    },
                    onResetProfile = {
                        onResetProfileToDefault(currentProfile.profileId)
                        statusMessage = "初期設定 (profile.json) に戻しました"
                    },
                    onChangePin = { newPin ->
                        onChangePin(newPin)
                        statusMessage = "管理者PINを変更しました"
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ProfileSwitcherSection(
    currentProfileId: String,
    allProfiles: List<ProfileConfig>,
    onSelect: (String) -> Unit
) {
    Text(
        text = "プロファイル切り替え (7種)",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack
    )
    Spacer(modifier = Modifier.height(12.dp))
    allProfiles.forEach { p ->
        val isCurrent = p.profileId == currentProfileId
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(
                width = if (isCurrent) 3.dp else 1.dp,
                color = if (isCurrent) RakurakuColors.DeepGreen else RakurakuColors.BorderGray
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = p.displayName + if (isCurrent) " 【選択中】" else "",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.TextBlack
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = p.description,
                    fontSize = 24.sp,
                    color = RakurakuColors.SubTextDark,
                    lineHeight = 30.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onSelect(p.profileId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCurrent) RakurakuColors.DeepGreen else RakurakuColors.DeepBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isCurrent) "現在のプロファイルです" else "このプロファイルに切り替える",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TileEditorSection(
    profile: ProfileConfig,
    onSave: (ProfileConfig) -> Unit
) {
    var newTitle by remember { mutableStateOf("") }
    var newPackageName by remember { mutableStateOf("") }
    var isExternal by remember { mutableStateOf(false) }

    Text(
        text = "タイルの追加・並び替え・削除",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack
    )
    Spacer(modifier = Modifier.height(12.dp))

    // 新規タイル追加フォーム
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
        border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "新しいタイルを追加",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = RakurakuColors.TextBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("タイル名 (例: 電卓)", fontSize = 24.sp) },
                textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("外部アプリ枠として追加", fontSize = 24.sp, color = RakurakuColors.TextBlack)
                Switch(checked = isExternal, onCheckedChange = { isExternal = it })
            }
            if (isExternal) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPackageName,
                    onValueChange = { newPackageName = it },
                    label = { Text("パッケージ名 (例: com.example.calc)", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (newTitle.isNotBlank()) {
                        val added = TileItem(
                            id = "custom_" + UUID.randomUUID().toString().take(6),
                            title = newTitle.trim(),
                            subtitle = if (isExternal) "外部アプリ枠" else "追加タイル",
                            icon = if (isExternal) "calculator" else "apps",
                            launchType = if (isExternal) LaunchType.EXTERNAL_APP else LaunchType.INTERNAL_DUMMY,
                            targetScreen = "generic_dummy",
                            packageName = if (isExternal) newPackageName.trim() else "",
                            buttonColor = "BLUE",
                            appCategory = if (isExternal) "external" else (profile.allowedCategories.firstOrNull() ?: "business")
                        )
                        val updatedAllowedPkgs = if (isExternal && newPackageName.isNotBlank()) {
                            (profile.allowedPackages + newPackageName.trim()).distinct()
                        } else {
                            profile.allowedPackages
                        }
                        val updatedAllowedCats = if (isExternal && !profile.allowedCategories.contains("external")) {
                            profile.allowedCategories + "external"
                        } else {
                            profile.allowedCategories
                        }
                        onSave(
                            profile.copy(
                                tiles = profile.tiles + added,
                                allowedPackages = updatedAllowedPkgs,
                                allowedCategories = updatedAllowedCats
                            )
                        )
                        newTitle = ""
                        newPackageName = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
            ) {
                Text("タイルを追加", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    profile.tiles.forEachIndexed { index, tile ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(1.dp, RakurakuColors.BorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "${index + 1}. ${tile.title} [${tile.appCategory}]",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.TextBlack
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (index > 0) {
                                val mutable = profile.tiles.toMutableList()
                                val item = mutable.removeAt(index)
                                mutable.add(index - 1, item)
                                onSave(profile.copy(tiles = mutable))
                            }
                        },
                        enabled = index > 0,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepBlue)
                    ) {
                        Text("↑ 上へ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (index < profile.tiles.size - 1) {
                                val mutable = profile.tiles.toMutableList()
                                val item = mutable.removeAt(index)
                                mutable.add(index + 1, item)
                                onSave(profile.copy(tiles = mutable))
                            }
                        },
                        enabled = index < profile.tiles.size - 1,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepBlue)
                    ) {
                        Text("↓ 下へ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val mutable = profile.tiles.toMutableList()
                            mutable.removeAt(index)
                            onSave(profile.copy(tiles = mutable))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.AlertRed)
                    ) {
                        Text("削除", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WhitelistEditorSection(
    profile: ProfileConfig,
    onSave: (ProfileConfig) -> Unit
) {
    Text(
        text = "許可リスト編集",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "OFFにしたカテゴリのアプリはホームに表示されず、起動もできなくなります。",
        fontSize = 24.sp,
        color = RakurakuColors.SubTextDark,
        lineHeight = 32.sp
    )
    Spacer(modifier = Modifier.height(16.dp))

    AppCategories.allCategories.forEach { (catKey, catLabel) ->
        val isAllowed = profile.allowedCategories.contains(catKey)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, if (isAllowed) RakurakuColors.DeepGreen else RakurakuColors.BorderGray)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = catLabel,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = RakurakuColors.TextBlack
                    )
                    Text(
                        text = if (isAllowed) "許可中" else "禁止（非表示）",
                        fontSize = 24.sp,
                        color = if (isAllowed) RakurakuColors.DeepGreen else RakurakuColors.AlertRed
                    )
                }
                Button(
                    onClick = {
                        val updated = if (isAllowed) {
                            profile.allowedCategories - catKey
                        } else {
                            profile.allowedCategories + catKey
                        }
                        onSave(profile.copy(allowedCategories = updated))
                    },
                    modifier = Modifier.heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAllowed) RakurakuColors.DeepGreen else RakurakuColors.DeepBlue
                    )
                ) {
                    Text(
                        text = if (isAllowed) "ON" else "OFF",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun OneTouchEditorSection(
    profile: ProfileConfig,
    onSave: (ProfileConfig) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }

    Text(
        text = "ワンタッチダイヤル編集",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "最大9件まで登録できます（現在 ${profile.oneTouchContacts.size} 件）。",
        fontSize = 24.sp,
        color = RakurakuColors.SubTextDark
    )
    Spacer(modifier = Modifier.height(12.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
        border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("名前 (例: 次男・健太)", fontSize = 24.sp) },
                textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("電話番号 (例: 090-5555-6666)", fontSize = 24.sp) },
                textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = relation,
                onValueChange = { relation = it },
                label = { Text("続柄 (例: 家族)", fontSize = 24.sp) },
                textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank() && profile.oneTouchContacts.size < 9) {
                        val added = OneTouchContact(
                            id = "ot_" + UUID.randomUUID().toString().take(6),
                            name = name.trim(),
                            phoneNumber = phone.trim(),
                            relation = relation.trim(),
                            photoColorHex = if (profile.oneTouchContacts.size % 2 == 0) "#0D47A1" else "#1B5E20"
                        )
                        onSave(
                            profile.copy(
                                showOneTouchDial = true,
                                oneTouchContacts = profile.oneTouchContacts + added
                            )
                        )
                        name = ""
                        phone = ""
                        relation = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
            ) {
                Text("ワンタッチに追加", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    profile.oneTouchContacts.forEachIndexed { idx, contact ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(1.dp, RakurakuColors.BorderGray)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(contact.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = RakurakuColors.TextBlack)
                    Text(contact.phoneNumber, fontSize = 24.sp, color = RakurakuColors.SubTextDark)
                }
                Button(
                    onClick = {
                        val list = profile.oneTouchContacts.toMutableList()
                        list.removeAt(idx)
                        onSave(profile.copy(oneTouchContacts = list))
                    },
                    modifier = Modifier.heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.AlertRed)
                ) {
                    Text("削除", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TimeAndPinSection(
    profile: ProfileConfig,
    currentPin: String,
    usedMinutesToday: Int,
    onSaveProfile: (ProfileConfig) -> Unit,
    onResetTodayUsage: () -> Unit,
    onResetProfile: () -> Unit,
    onChangePin: (String) -> Unit
) {
    var newPinInput by remember { mutableStateOf("") }
    val limit = profile.timeLimit

    Text(
        text = "利用時間・PIN設定",
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        color = RakurakuColors.TextBlack
    )
    Spacer(modifier = Modifier.height(12.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
        border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("利用時間制限を有効にする", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Switch(
                    checked = limit.enabled,
                    onCheckedChange = { checked ->
                        onSaveProfile(profile.copy(timeLimit = limit.copy(enabled = checked)))
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("本日の利用時間: ${usedMinutesToday}分", fontSize = 24.sp, color = RakurakuColors.TextBlack)
            Spacer(modifier = Modifier.height(8.dp))
            Text("1日の上限: ${limit.dailyLimitMinutes}分", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val next = (limit.dailyLimitMinutes - 15).coerceAtLeast(15)
                        onSaveProfile(profile.copy(timeLimit = limit.copy(dailyLimitMinutes = next)))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepBlue)
                ) {
                    Text("-15分", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        val next = (limit.dailyLimitMinutes + 15).coerceAtMost(600)
                        onSaveProfile(profile.copy(timeLimit = limit.copy(dailyLimitMinutes = next)))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
                ) {
                    Text("+15分", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("テスト期間短縮 (上限を半分)", fontSize = 24.sp, modifier = Modifier.weight(1f))
                Switch(
                    checked = limit.testPeriodShortened,
                    onCheckedChange = { checked ->
                        onSaveProfile(profile.copy(timeLimit = limit.copy(testPeriodShortened = checked)))
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onResetTodayUsage,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepBlue)
            ) {
                Text("本日の利用時間をリセット", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // PIN変更
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
        border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("管理者PIN変更 (現在: $currentPin)", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = newPinInput,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) newPinInput = it },
                label = { Text("新しい4桁PIN", fontSize = 24.sp) },
                textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (newPinInput.length == 4) {
                        onChangePin(newPinInput)
                        newPinInput = ""
                    }
                },
                enabled = newPinInput.length == 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
            ) {
                Text("PINを更新する", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedButton(
        onClick = onResetProfile,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp),
        border = BorderStroke(2.dp, RakurakuColors.AlertRed)
    ) {
        Text(
            text = "このプロファイルを初期設定に戻す",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = RakurakuColors.AlertRed
        )
    }
}
