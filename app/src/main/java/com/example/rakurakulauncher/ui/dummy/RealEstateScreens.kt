package com.example.rakurakulauncher.ui.dummy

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.example.rakurakulauncher.data.ProfileRepository
import com.example.rakurakulauncher.model.PrivateSurveyRecord
import com.example.rakurakulauncher.ui.components.RakurakuConfirmDialog
import com.example.rakurakulauncher.ui.components.ReturnHomeHeader
import com.example.rakurakulauncher.ui.theme.RakurakuColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class DummyBank(
    val name: String,
    val rateNote: String,
    val tags: List<String>
)

@Composable
fun LoanMatchingDummyScreen(onReturnHome: () -> Unit) {
    var desiredAmount by remember { mutableStateOf("3500万円") }
    var propertyType by remember { mutableStateOf("中古マンション") }
    var incomeType by remember { mutableStateOf("自営業・個人事業主") }
    var selectedFilterTag by remember { mutableStateOf("すべて") }
    var savedNote by remember { mutableStateOf("") }
    var pendingSaveBank by remember { mutableStateOf<DummyBank?>(null) }

    val filterTags = listOf("すべて", "柔軟な審査", "自営業に強い", "築古物件に強い", "スピード重視")
    val banks = remember {
        listOf(
            DummyBank("〇〇地域銀行", "金利目安 0.85%〜", listOf("柔軟な審査", "自営業に強い")),
            DummyBank("△△信用金庫", "金利目安 1.10%〜", listOf("柔軟な審査", "築古物件に強い")),
            DummyBank("□□ネット銀行", "金利目安 0.45%〜", listOf("スピード重視")),
            DummyBank("◇◇モーゲージ", "金利目安 1.45%〜", listOf("自営業に強い", "築古物件に強い", "スピード重視"))
        )
    }

    val filteredBanks = if (selectedFilterTag == "すべて") {
        banks
    } else {
        banks.filter { it.tags.contains(selectedFilterTag) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(
            screenTitle = "住宅ローン (マッチング)",
            onReturnHome = onReturnHome
        )

        Text(
            text = "※原型ダミー画面（本番では別開発のマッチングアプリを起動）",
            fontSize = 24.sp,
            color = RakurakuColors.SubTextDark
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 1. お客様候補の条件入力
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("1. お客様候補の条件入力", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = desiredAmount,
                    onValueChange = { desiredAmount = it },
                    label = { Text("希望額", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = propertyType,
                    onValueChange = { propertyType = it },
                    label = { Text("物件種別", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = incomeType,
                    onValueChange = { incomeType = it },
                    label = { Text("収入形態", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. 特徴タグで絞り込み
        Text("2. 金融機関の特徴タグで絞り込み", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        filterTags.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { tag ->
                    val active = selectedFilterTag == tag
                    Button(
                        onClick = { selectedFilterTag = tag },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) RakurakuColors.DeepGreen else RakurakuColors.DeepBlue
                        )
                    ) {
                        Text(tag, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (savedNote.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
            ) {
                Text(
                    text = savedNote,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.DeepGreen,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. マッチング金融機関リスト
        Text("3. 候補金融機関 (${filteredBanks.size}件)", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        filteredBanks.forEach { bank ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(bank.name, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(bank.rateNote, fontSize = 24.sp, color = RakurakuColors.SubTextDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "特徴: " + bank.tags.joinToString(" / "),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = RakurakuColors.DeepBlue
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { pendingSaveBank = bank },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
                    ) {
                        Text("詳細確認・相談履歴を保存", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    pendingSaveBank?.let { bank ->
        RakurakuConfirmDialog(
            title = "相談履歴の保存",
            message = "${bank.name} への相談履歴（希望額: $desiredAmount）を保存しますか？",
            onConfirm = {
                savedNote = "相談履歴を保存しました: ${bank.name} ($desiredAmount / $propertyType)"
                pendingSaveBank = null
            },
            onDismiss = { pendingSaveBank = null }
        )
    }
}

@Composable
fun PropertySurveyPrivateScreen(onReturnHome: () -> Unit) {
    var propertyName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var surveyType by remember { mutableStateOf("登記簿・公図・権利関係") }

    val records = remember {
        mutableStateListOf(
            PrivateSurveyRecord("1", "サンハイツ蕨 302", "埼玉県蕨市中央1-1-1", "建物管理状況調査", "2026/12/14", "回答待ち"),
            PrivateSurveyRecord("2", "川口戸建A号棟", "埼玉県川口市本町2-5", "地盤・境界調査", "2026/12/10", "完了")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(
            screenTitle = "物件調査 (民間)",
            onReturnHome = onReturnHome
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("民間調査の依頼登録", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = propertyName,
                    onValueChange = { propertyName = it },
                    label = { Text("物件名", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("住所", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = surveyType,
                    onValueChange = { surveyType = it },
                    label = { Text("調査種別", fontSize = 24.sp) },
                    textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (propertyName.isNotBlank() && address.isNotBlank()) {
                            val today = SimpleDateFormat("yyyy/MM/dd", Locale.JAPAN).format(Date())
                            records.add(
                                0,
                                PrivateSurveyRecord(
                                    id = System.currentTimeMillis().toString(),
                                    propertyName = propertyName.trim(),
                                    address = address.trim(),
                                    surveyType = surveyType.trim(),
                                    requestDate = today,
                                    status = "依頼中"
                                )
                            )
                            propertyName = ""
                            address = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
                ) {
                    Text("調査依頼を登録する", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("調査依頼・確認済みリスト", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        records.forEach { rec ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(rec.propertyName, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text("住所: ${rec.address}", fontSize = 24.sp)
                    Text("種別: ${rec.surveyType}", fontSize = 24.sp)
                    Text("依頼日: ${rec.requestDate}", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ステータス: ${rec.status}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (rec.status == "完了") RakurakuColors.DeepGreen else RakurakuColors.DeepBlue
                    )
                }
            }
        }
    }
}

@Composable
fun PropertySurveyGovScreen(
    repository: ProfileRepository,
    onReturnHome: () -> Unit
) {
    var staffName by remember { mutableStateOf("営業担当A") }
    var items by remember { mutableStateOf(repository.loadGovSurveyChecklist()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(
            screenTitle = "物件調査 (役所)",
            onReturnHome = onReturnHome
        )

        OutlinedTextField(
            value = staffName,
            onValueChange = { staffName = it },
            label = { Text("担当者名", fontSize = 24.sp) },
            textStyle = TextStyle(fontSize = 24.sp, color = RakurakuColors.TextBlack),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "チェックすると日時と担当者を自動記録します。",
            fontSize = 24.sp,
            color = RakurakuColors.SubTextDark
        )
        Spacer(modifier = Modifier.height(12.dp))

        items.forEachIndexed { index, item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                border = BorderStroke(
                    width = 2.dp,
                    color = if (item.checked) RakurakuColors.DeepGreen else RakurakuColors.DeepBlue
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.checked,
                        onCheckedChange = { checked ->
                            val now = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.JAPAN).format(Date())
                            val updatedItem = if (checked) {
                                item.copy(checked = true, checkedAt = now, checkedBy = staffName.ifBlank { "担当者" })
                            } else {
                                item.copy(checked = false, checkedAt = "", checkedBy = "")
                            }
                            repository.saveGovSurveyItem(updatedItem)
                            items = items.toMutableList().also { it[index] = updatedItem }
                        }
                    )
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(
                            text = item.label,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = RakurakuColors.TextBlack
                        )
                        if (item.checked) {
                            Text(
                                text = "確認済: ${item.checkedAt} (${item.checkedBy})",
                                fontSize = 24.sp,
                                color = RakurakuColors.DeepGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
