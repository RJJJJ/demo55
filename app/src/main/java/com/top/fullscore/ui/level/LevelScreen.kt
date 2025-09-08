package com.top.fullscore.ui.level

import android.app.Application
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.top.fullscore.R
import com.top.fullscore.data.Question
import kotlinx.coroutines.delay
import kotlin.math.sin

// MARK: - 主舞台 Composable (最終精裝修版)
@Composable
fun LevelScreen(
    stageId: Int,
    onNavigateBack: () -> Unit
) {
    val viewModel: LevelViewModel = viewModel(
        factory = LevelViewModelFactory(
            application = LocalContext.current.applicationContext as Application,
            stageId = stageId
        )
    )

    val currentQuestion = viewModel.currentQuestion
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var feedbackColor by remember { mutableStateOf<Color?>(null) }
    var wrongAttempts by remember { mutableIntStateOf(0) }

    // 每當題目刷新時，重置本題的狀態
    LaunchedEffect(viewModel.questionRefreshId) {
        selectedOption = null
        feedbackColor = null
        wrongAttempts = 0
    }

    // 主 ZStack
    Box(modifier = Modifier.fillMaxSize()) {
        // --- 主要遊戲畫面 (天空 & 地面) ---
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(0.4f).fillMaxWidth().background(Color(0xFF5FBFEB))) // 天空背景色
            Image(
                painter = painterResource(id = R.drawable.ground),
                contentDescription = "Ground",
                modifier = Modifier.weight(0.6f).fillMaxWidth(),
                contentScale = ContentScale.FillBounds
            )
        }

        // --- 遊戲 UI 元素 ---
        if (currentQuestion != null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 上半部分 UI (題目、進度條、按鈕等)
                Box(modifier = Modifier.weight(0.4f).fillMaxWidth()) {
                    // TODO: 在這裡加入滾動背景

                    ProgressBar(
                        progress = if (viewModel.totalQuestions > 0) viewModel.correctlyAnsweredCount.toFloat() / viewModel.totalQuestions.toFloat() else 0f,
                        characterImageName = "character${currentQuestion.chapter}"
                    )
                    QuestionBar(
                        text = currentQuestion.text,
                        imageName = currentQuestion.imageName,
                        onImageTap = { /* TODO: 顯示放大圖片 */ }
                    )
                    TopGameBar(
                        lives = viewModel.lives,
                        progressText = "${viewModel.currentQuestionIndex + 1}/${viewModel.totalQuestions}",
                        onBack = onNavigateBack,
                        onHint = { /* TODO: 處理提示邏輯 */ }
                    )
                }

                // 下半部分 UI (選項按鈕)
                Column(
                    modifier = Modifier.weight(0.6f).fillMaxWidth().padding(horizontal = 38.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    currentQuestion.options.forEach { option ->
                        val isCorrect = option == currentQuestion.correctAnswer

                        OptionButton(
                            optionText = option,
                            isSelected = selectedOption == option,
                            isSubmitted = selectedOption != null,
                            isCorrect = isCorrect,
                            modifier = if (selectedOption == option && !isCorrect) Modifier.shake(wrongAttempts.toFloat()) else Modifier,
                            onClick = {
                                if (selectedOption == null) {
                                    selectedOption = option
                                    viewModel.submitAnswer(option)
                                    if (!isCorrect) {
                                        wrongAttempts++
                                    }
                                    feedbackColor = if(isCorrect) Color.Green else Color.Red
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }
            }
        } else {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator()
            }
        }

        // --- 答對/答錯的全螢幕顏色回饋 ---
        val feedbackAlpha by animateFloatAsState(
            targetValue = if (feedbackColor != null) 0.35f else 0f,
            animationSpec = tween(durationMillis = 200),
            label = "feedbackAlpha"
        )
        // 使用 LaunchedEffect 來處理動畫結束後的回調
        LaunchedEffect(feedbackColor) {
            if (feedbackColor != null) {
                delay(400) // 等待動畫和使用者觀看
                viewModel.moveToNextState()
                // feedbackColor = null // 狀態轉移會觸發 LaunchedEffect 重置，所以這裡不用手動設為 null
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(feedbackColor?.copy(alpha = feedbackAlpha) ?: Color.Transparent)
        )

        // TODO: 遊戲結束或完成的彈窗
    }
}

// MARK: - UI 元件

@Composable
fun TopGameBar(lives: Int, progressText: String, onBack: () -> Unit, onHint: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(50.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            // TODO: HintView
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HeartView(lives = lives)
            Text(
                text = progressText,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun HeartView(lives: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (1..3).forEach { index ->
            // 這裡暫時使用愛心圖示，您可以換成您自己的圖片資源
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground), // 暫用圖示
                contentDescription = "Life",
                tint = if (index <= lives) Color.Red else Color.Black.copy(alpha = 0.3f),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun QuestionBar(text: String, imageName: String?, onImageTap: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 80.dp, bottom = 40.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, modifier = Modifier.weight(1f), color = Color.White, fontSize = 20.sp, lineHeight = 28.sp)
            if (imageName != null) {
                Spacer(modifier = Modifier.width(12.dp))
                val imageResId = LocalContext.current.resources.getIdentifier(
                    imageName.replace(".png", ""), "drawable", LocalContext.current.packageName
                )
                if (imageResId != 0) {
                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = "Question Image",
                        modifier = Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onImageTap() }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressBar(progress: Float, characterImageName: String) {
    val characterResId = LocalContext.current.resources.getIdentifier(
        characterImageName.replace(".png", ""), "drawable", LocalContext.current.packageName
    )
    if (characterResId != 0) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(bottom = 40.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val barWidth = this.maxWidth * 0.8f

            // 進度條軌道
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                // 進度條本身
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(Color.Yellow)
                )
            }
            // 角色圖示
            Image(
                painter = painterResource(id = characterResId),
                contentDescription = "Character",
                modifier = Modifier
                    .size(70.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (barWidth * progress) - 35.dp, y = 15.dp)
            )
        }
    }
}

@Composable
fun OptionButton(
    optionText: String,
    onClick: () -> Unit,
    isSelected: Boolean,
    isSubmitted: Boolean,
    isCorrect: Boolean,
    modifier: Modifier = Modifier
) {
    val buttonColor = if (isSubmitted && isSelected) {
        if (isCorrect) Color(0xFF28A745) else Color(0xFFDC3545)
    } else {
        Color.Transparent
    }

    val textColor = if (isSubmitted && isSelected) Color.White else Color(0xFF3C2A2A)

    val buttonAlpha = if (isSubmitted && !isSelected) 0.5f else 1.0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .alpha(buttonAlpha)
            .clickable(enabled = !isSubmitted, onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = R.drawable.option),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(15.dp))
                .background(buttonColor)
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = optionText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}


// ✅ 來自您 ShakeEffect.swift 的翻譯
fun Modifier.shake(attempts: Float) = this.graphicsLayer {
    // 我們使用 sin 函數來產生左右擺動的效果
    translationX = sin(attempts * 2 * Math.PI.toFloat()) * 20f
}