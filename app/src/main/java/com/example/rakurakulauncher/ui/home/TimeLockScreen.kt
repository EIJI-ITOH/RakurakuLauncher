package com.example.rakurakulauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rakurakulauncher.ui.theme.RakurakuColors

@Composable
fun TimeLockScreen(
    reason: String,
    onUnlockWithPinClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RakurakuColors.BackgroundWhite)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = RakurakuColors.DeepBlue,
            modifier = Modifier.size(96.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "ただいま利用制限中です",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = RakurakuColors.TextBlack,
            textAlign = TextAlign.Center,
            lineHeight = 42.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = reason,
            fontSize = 24.sp,
            color = RakurakuColors.TextBlack,
            textAlign = TextAlign.Center,
            lineHeight = 34.sp
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(
            onClick = onUnlockWithPinClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 88.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RakurakuColors.DeepBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "保護者・管理者PINで解除",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
