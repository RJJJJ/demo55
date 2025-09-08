// 確保 package name 與您的檔案實際資料夾路徑完全一致
package com.top.fullscore.ui.level

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.top.fullscore.R
import com.top.fullscore.ui.level.components.StageIcon // 確保 StageIcon 的 import 路徑正確
import com.top.fullscore.ui.level.components.StageResult // 確保 StageResult 的 import 路徑正確

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectionScreen(
    chapterId: Int,
    onNavigateBack: () -> Unit,
    onLevelSelect: (Int) -> Unit,
    modifier: Modifier = Modifier // 👈 新增的參數
) {
    // 步驟 1：根據傳入的 chapterId 動態選擇背景圖片
    val backgroundResId = when (chapterId) {
        1 -> R.drawable.stage_background1
        2 -> R.drawable.stage_background2
        3 -> R.drawable.stage_background3
        4 -> R.drawable.stage_background4
        5 -> R.drawable.stage_background5
        6 -> R.drawable.stage_background6
        else -> R.drawable.stage_background1 // 提供一個預設的 fallback
    }

    // 步驟 2：使用 Box 作為根佈局，以實現圖層疊加
    Box(
        // ✅ 將接收到的 modifier 應用於最外層的 Box
        modifier = modifier.fillMaxSize()
    ) {
        // 第一層：永遠在最底層的、保持長寬比填滿螢幕的背景圖
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = "Screen Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop // Crop 會保持長寬比，填滿螢幕並裁切多餘部分
        )

        // 第二層：懸浮在背景之上的 Scaffold 結構，負責提供頂部欄和佈局 padding
        Scaffold(
            // ✅ 讓 Scaffold 本身完全透明，以便透出背景圖
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("第 $chapterId 章", fontWeight = FontWeight.Bold, color = Color.Black) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                // 底部導航列由 MainActivity 的主框架提供，此處留空
            }
        ) { innerPadding ->
            // 關卡列表現在位於 Scaffold 的內容區，並會正確地避開頂部欄
            val stages = (1..5).toList() // 暫時用一個固定的列表 (1到5) 來展示
            LazyRow(
                modifier = Modifier
                    .fillMaxSize() // LazyRow 填滿整個可用空間
                    .padding(innerPadding), // 使用 Scaffold 提供的 padding 來避免被 TopAppBar 遮擋
                verticalAlignment = Alignment.CenterVertically, // 讓整行列表垂直置中
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(stages) { stageNumber ->
                    LevelIcon(
                        levelNumber = stageNumber,
                        // 這裡的 onClick 之後會觸發導航到真正的遊戲問答畫面
                        onClick = { onLevelSelect(stageNumber) }
                    )
                }
            }
        }
    }
}

// 用於顯示單個圓形關卡圖示的 Composable
@Composable
fun LevelIcon(levelNumber: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                // ✅ 精修後的尺寸，更接近您的 iOS 設計
                .size(80.dp)
                .clip(CircleShape)
                .background(Color(0xFFF0AD4E)), // S 圓圈的黃色背景
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "S",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "第 $levelNumber 關",
            fontSize = 16.sp,
            color = Color.Black.copy(alpha = 0.8f),
            fontWeight = FontWeight.SemiBold
        )
    }
}