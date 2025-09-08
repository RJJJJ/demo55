// In ui/level/components/StageIcon.kt
package com.top.fullscore.ui.level.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.top.fullscore.R
import com.top.fullscore.data.GameDataService

// 這裡我們暫時用一個簡單的 data class 來代表 StageResult
data class StageResult(val evaluation: String)

@Composable
fun StageIcon(
    stageNumber: Int,
    chapterNumber: Int,
    isUnlocked: Boolean,
    isNew: Boolean,
    result: StageResult?,
    onClick: () -> Unit
) {
    val chapterSize = 5 // 假設每章5關
    val relativeStage = stageNumber // 這裡暫時簡化，之後可以引入更複雜的計算

    val isBossStage = relativeStage == chapterSize

    val iconColor = when {
        !isUnlocked -> Color.Gray.copy(alpha = 0.6f)
        isBossStage -> Color.Red
        else -> Color(0xFFF0AD4E) // 黃色
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(enabled = isUnlocked, onClick = onClick)
            .padding(8.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(iconColor)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    if (result != null) {
                        Text(
                            text = result.evaluation,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    } else {
                        // 這裡我們用 Material Icon 替代您的自訂圖案，之後可以換成您自己的圖片
                        Icon(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground), // 暫用圖示
                            contentDescription = "Stage Icon",
                            tint = Color.White,
                            modifier = Modifier.size(35.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.Black.copy(alpha = 0.5f),
                        modifier = Modifier.size(35.dp)
                    )
                }
            }

            if (isNew && isUnlocked) {
                Text(
                    text = "NEW",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-8).dp)
                        .background(Color.Red, CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isBossStage) "最終關" else "第${relativeStage}關",
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}