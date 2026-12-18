package com.example.rakurakulauncher.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.rakurakulauncher.ui.theme.RakurakuColors

/**
 * 管理者 / 保護者 PIN入力ダイアログ（大きなテンキー）
 */
@Composable
fun PinDialog(
    title: String = "管理者PIN入力",
    subtitle: String = "4桁のPINを入力してください (初期値: 0000)",
    expectedPin: String,
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = RakurakuColors.BackgroundWhite),
            border = BorderStroke(3.dp, RakurakuColors.DeepBlue)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.TextBlack,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    fontSize = 24.sp,
                    color = RakurakuColors.SubTextDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // PIN表示枠
                Text(
                    text = "●".repeat(input.length) + "○".repeat((4 - input.length).coerceAtLeast(0)),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = RakurakuColors.DeepBlue,
                    letterSpacing = 8.sp
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = RakurakuColors.AlertRed,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val keypadRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "OK")
                )
                keypadRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            val btnColor = when (key) {
                                "OK" -> RakurakuColors.DeepGreen
                                "C" -> RakurakuColors.AlertRed
                                else -> RakurakuColors.DeepBlue
                            }
                            Button(
                                onClick = {
                                    errorMessage = ""
                                    when (key) {
                                        "C" -> input = ""
                                        "OK" -> {
                                            if (input == expectedPin) {
                                                onSuccess()
                                            } else {
                                                errorMessage = "PINが違います"
                                                input = ""
                                            }
                                        }
                                        else -> {
                                            if (input.length < 4) {
                                                input += key
                                                if (input.length == 4 && input == expectedPin) {
                                                    onSuccess()
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 88.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = btnColor,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = key,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 88.dp),
                    border = BorderStroke(2.dp, RakurakuColors.DeepBlue),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "キャンセル",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = RakurakuColors.DeepBlue
                    )
                }
            }
        }
    }
}
