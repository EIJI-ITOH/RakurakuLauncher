package com.example.rakurakulauncher.ui.dummy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rakurakulauncher.ui.admin.PinDialog
import com.example.rakurakulauncher.ui.components.ReturnHomeHeader
import com.example.rakurakulauncher.ui.theme.RakurakuColors

@Composable
fun GenericDummyScreen(
    title: String,
    description: String = "このアプリは原型のためダミー表示です。\n本番では対応する個別アプリが起動します。",
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(screenTitle = title, onReturnHome = onReturnHome)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
        ) {
            Text(
                text = description,
                fontSize = 24.sp,
                color = RakurakuColors.TextBlack,
                lineHeight = 36.sp,
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}

@Composable
fun PermissionDummyScreen(
    title: String,
    permissionLabel: String,
    isGranted: Boolean,
    onRequestPermission: () -> Unit,
    grantedContentText: String,
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(screenTitle = title, onReturnHome = onReturnHome)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, if (isGranted) RakurakuColors.DeepGreen else RakurakuColors.DeepBlue)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "権限の状態: " + if (isGranted) "許可済み" else "未許可",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isGranted) RakurakuColors.DeepGreen else RakurakuColors.AlertRed
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isGranted) grantedContentText else "${permissionLabel}の権限をリクエストできます。",
                    fontSize = 24.sp,
                    lineHeight = 34.sp
                )
                if (!isGranted) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 88.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
                    ) {
                        Text("${permissionLabel}を許可する", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RestrictedBrowserDummyScreen(
    expectedPin: String,
    onReturnHome: () -> Unit
) {
    var showParentHistory by remember { mutableStateOf(false) }
    var askPin by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(screenTitle = "ブラウザ (制限付き)", onReturnHome = onReturnHome)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, RakurakuColors.DeepBlue)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("フィルタリング: 有効", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = RakurakuColors.DeepGreen)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "学習サイトや安全なページのみ閲覧できます（原型ダミー画面）。",
                    fontSize = 24.sp,
                    lineHeight = 34.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { askPin = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepBlue)
        ) {
            Text("親用: 閲覧履歴を確認する", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        if (showParentHistory) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
                border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("閲覧履歴 (保護者確認用)", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("・15:20 NHK for School (許可)", fontSize = 24.sp)
                    Text("・15:45 中学英単語辞典 (許可)", fontSize = 24.sp)
                    Text("・16:05 有害サイトブロック済", fontSize = 24.sp, color = RakurakuColors.AlertRed)
                }
            }
        }
    }

    if (askPin) {
        PinDialog(
            title = "保護者PIN確認",
            subtitle = "閲覧履歴を見るにはPINを入力してください",
            expectedPin = expectedPin,
            onSuccess = {
                askPin = false
                showParentHistory = true
            },
            onDismiss = { askPin = false }
        )
    }
}

@Composable
fun PlayStoreDummyScreen(
    packageName: String,
    onOpenRealPlayStore: () -> Unit,
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        ReturnHomeHeader(screenTitle = "アプリインストール案内", onReturnHome = onReturnHome)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.SurfaceCard),
            border = BorderStroke(2.dp, RakurakuColors.DeepGreen)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Playストア連携（原型ダミー）", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "対象パッケージ:\n$packageName\n\n下のボタンから実際のPlayストアを開くこともできます。",
                    fontSize = 24.sp,
                    lineHeight = 34.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onOpenRealPlayStore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 88.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RakurakuColors.DeepGreen)
                ) {
                    Text("Playストアを開く", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
