package com.example.rakurakulauncher.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rakurakulauncher.model.OneTouchContact
import com.example.rakurakulauncher.model.ProfileConfig
import com.example.rakurakulauncher.model.TileItem
import com.example.rakurakulauncher.ui.components.RakurakuTileButton
import com.example.rakurakulauncher.ui.components.TileIconMapper
import com.example.rakurakulauncher.ui.theme.RakurakuColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * すべてのプロファイル共通のホーム画面
 * - 縦スクロール1画面のみ（横スワイプ・ページ切り替えなし）
 * - 右上の小さな歯車ボタンからのみ管理者モードへ
 */
@Composable
fun HomeScreen(
    profile: ProfileConfig,
    allowedTiles: List<TileItem>,
    usedMinutesToday: Int,
    onTileClick: (TileItem) -> Unit,
    onOneTouchClick: (OneTouchContact) -> Unit,
    onAdminGearClick: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 最上段：プロファイル名（控えめ）＋ 右上の小さな歯車ボタン
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = profile.displayName,
                // 長いプロファイル名が歯車ボタンに重ならないよう、残り幅の中で折り返す
                modifier = Modifier.weight(1f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = RakurakuColors.SubTextDark,
                lineHeight = 30.sp,
                style = TextStyle(lineBreak = LineBreak.Heading)
            )
            // 管理者モードの入り口は右上の小さな歯車からのみ。目立たせない
            IconButton(
                onClick = onAdminGearClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "管理者設定",
                    tint = RakurakuColors.SubtleGearGray,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // 高齢者モード：日付・曜日・時刻の特大表示＋天気1行
        if (profile.showClockAndWeather) {
            Spacer(modifier = Modifier.height(8.dp))
            ClockAndWeatherHeader()
        }

        // 利用時間制限や常時位置確認の案内（小学生・中学生）
        if (profile.timeLimit.enabled || profile.locationAlwaysVisible) {
            Spacer(modifier = Modifier.height(12.dp))
            StatusInfoBanner(profile = profile, usedMinutesToday = usedMinutesToday)
        }

        // 高齢者モード：ワンタッチダイヤル（3列×3行、最大9件）
        if (profile.showOneTouchDial && profile.oneTouchContacts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "ワンタッチダイヤル",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = RakurakuColors.TextBlack
            )
            Spacer(modifier = Modifier.height(12.dp))
            OneTouchDialGrid(
                contacts = profile.oneTouchContacts.take(profile.maxOneTouchContacts),
                onContactClick = onOneTouchClick
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 優先タイル（大きく上部に配置）と通常タイル（2列グリッド）
        val featuredSet = profile.featuredTileIds.toSet()
        val featuredTiles = allowedTiles.filter { featuredSet.contains(it.id) || it.spanFullWidth }
        val normalTiles = allowedTiles.filterNot { featuredSet.contains(it.id) || it.spanFullWidth }

        featuredTiles.forEach { tile ->
            RakurakuTileButton(
                title = tile.title,
                subtitle = tile.subtitle,
                icon = TileIconMapper.resolveIcon(tile.icon),
                backgroundColor = TileIconMapper.resolveColor(tile.buttonColor),
                isFeatured = true,
                onClick = { onTileClick(tile) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        val rows = normalTiles.chunked(2)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                pair.forEach { tile ->
                    RakurakuTileButton(
                        title = tile.title,
                        subtitle = tile.subtitle,
                        icon = TileIconMapper.resolveIcon(tile.icon),
                        backgroundColor = TileIconMapper.resolveColor(tile.buttonColor),
                        isFeatured = false,
                        onClick = { onTileClick(tile) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ClockAndWeatherHeader() {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val dateFormat = remember { SimpleDateFormat("yyyy年M月d日 (E)", Locale.JAPAN) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.JAPAN) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
        border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dateFormat.format(now),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = RakurakuColors.TextBlack
            )
            Text(
                text = timeFormat.format(now),
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold,
                color = RakurakuColors.DeepBlue
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WbSunny,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    // 1行に詰めると「10%」だけ次行に落ちるため、意味の切れ目で2行にする
                    text = "天気: 晴れ  18℃\n降水確率 10%",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.TextBlack,
                    lineHeight = 32.sp
                )
            }
        }
    }
}

@Composable
private fun StatusInfoBanner(profile: ProfileConfig, usedMinutesToday: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = RakurakuColors.SurfaceCard,
        border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (profile.timeLimit.enabled) {
                val limit = if (profile.timeLimit.testPeriodShortened) {
                    (profile.timeLimit.dailyLimitMinutes / 2).coerceAtLeast(15)
                } else {
                    profile.timeLimit.dailyLimitMinutes
                }
                val remaining = (limit - usedMinutesToday).coerceAtLeast(0)
                val bedtimeText = if (profile.timeLimit.bedtimeLockHour in 0..23) {
                    " / ${profile.timeLimit.bedtimeLockHour}時ロック"
                } else {
                    ""
                }
                Text(
                    text = "のこり時間: ${remaining}分",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.TextBlack,
                    lineHeight = 32.sp
                )
                Text(
                    text = "(上限 ${limit}分$bedtimeText)",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.TextBlack,
                    lineHeight = 32.sp
                )
            }
            if (profile.locationAlwaysVisible) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = RakurakuColors.DeepGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "保護者への位置情報共有:\n常時ON",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = RakurakuColors.DeepGreen,
                        lineHeight = 32.sp
                    )
                }
            }
        }
    }
}

/**
 * ワンタッチダイヤル 3列×3行グリッド（最大9件）
 */
@Composable
private fun OneTouchDialGrid(
    contacts: List<OneTouchContact>,
    onContactClick: (OneTouchContact) -> Unit
) {
    val rows = contacts.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { rowContacts ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowContacts.forEach { contact ->
                    val bgColor = runCatching {
                        Color(android.graphics.Color.parseColor(contact.photoColorHex))
                    }.getOrDefault(RakurakuColors.DeepBlue)

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 124.dp)
                            .clickable { onContactClick(contact) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                        border = BorderStroke(2.dp, bgColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = contact.name,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = RakurakuColors.TextBlack,
                                textAlign = TextAlign.Center,
                                lineHeight = 28.sp,
                                // 「太郎 (息 / 子)」のような折れ方を避ける
                                style = TextStyle(lineBreak = LineBreak.Heading)
                            )
                        }
                    }
                }
                repeat(3 - rowContacts.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
