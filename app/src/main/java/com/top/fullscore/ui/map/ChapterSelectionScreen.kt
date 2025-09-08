// 確保 package name 與您的檔案實際資料夾路徑完全一致
package com.top.fullscore.ui.map

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.top.fullscore.R
import com.top.fullscore.data.ChapterConfig
import com.top.fullscore.data.GameDataService
import kotlin.math.max

// 為確保此檔案自給自足，我們在此處直接定義 data class
data class ChapterConfig(
    val chapter: Int,
    val x: Float, val y: Float, val w: Float, val h: Float
)

// MARK: - 主畫面 Composable
@Composable

fun ChapterSelectionScreen(
    onChapterSelect: (Int) -> Unit,
    modifier: Modifier = Modifier // 👈 新增的參數
) {
    val chapterConfigs = remember { listOf(
        ChapterConfig(1, 552.5f, 459f, 557f, 370f),
        ChapterConfig(2, 457f, 564f, 292f, 272f),
        ChapterConfig(3, 569f, 612f, 208f, 168f),
        ChapterConfig(4, 309f, 808f, 244f, 296f),
        ChapterConfig(5, 495f, 935f, 584f, 676f)
    )}
    val mapImageRes = R.drawable.selecting2 // 包含所有圖案的完整底圖
    val nativeImageWidth = 1024f
    val nativeImageHeight = 1536f
    var layoutSize by remember { mutableStateOf(IntSize.Zero) }

    var mapTapCount by remember { mutableStateOf(0) }
    var showSecretKeyAlert by remember { mutableStateOf(false) }
    var chapter1Bounds by remember { mutableStateOf<Rect?>(null) }
    var showGuide by remember { mutableStateOf(GameDataService.highestUnlockedChapter == 1) }

    fun dismissGuideIfNeeded() {
        if (showGuide) {
            showGuide = false
        }
    }

    Box(
        // ✅ 將接收到的 modifier 應用於最外層的 Box
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { layoutSize = it }
    ) {
        // 第一層：渲染包含所有圖案的完整底圖
        Image(
            painter = painterResource(id = mapImageRes),
            contentDescription = "Map Background with all patterns",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (layoutSize != IntSize.Zero) {
            val density = LocalDensity.current
            val screenWidth = layoutSize.width.toFloat()
            val screenHeight = layoutSize.height.toFloat()
            val widthScale = screenWidth / nativeImageWidth
            val heightScale = screenHeight / nativeImageHeight
            val scale = max(widthScale, heightScale)
            val scaledImageWidth = nativeImageWidth * scale
            val scaledImageHeight = nativeImageHeight * scale
            val offsetX = (screenWidth - scaledImageWidth) / 2f
            val offsetY = (screenHeight - scaledImageHeight) / 2f

            // 第二層：為每個章節渲染「戰爭迷霧」遮罩和點擊區域
            chapterConfigs.forEach { config ->
                val newWidth = config.w * scale
                val newHeight = config.h * scale
                val newCenterX = config.x * scale + offsetX
                val newCenterY = config.y * scale + offsetY
                val newTopLeftX = newCenterX - (newWidth / 2)
                val newTopLeftY = newCenterY - (newHeight / 2)

                ChapterMask(
                    chapterNumber = config.chapter,
                    onChapterSelect = { chapter ->
                        onChapterSelect(chapter)
                        dismissGuideIfNeeded()
                    },
                    modifier = Modifier
                        .offset(
                            x = with(density) { newTopLeftX.toDp() },
                            y = with(density) { newTopLeftY.toDp() }
                        )
                        .size(
                            width = with(density) { newWidth.toDp() },
                            height = with(density) { newHeight.toDp() }
                        )
                        .onGloballyPositioned {
                            if(config.chapter == 1) {
                                chapter1Bounds = it.boundsInParent()
                            }
                        }
                )
            }
        }

        // 第三層：繪製 MAP 標題
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "𝑴 𝑨 𝑷",
                fontSize = 50.sp,
                color = Color.Black,
                modifier = Modifier.clickable {
                    mapTapCount++
                    if (mapTapCount >= 5) {
                        showSecretKeyAlert = true
                        mapTapCount = 0
                    }
                }
            )
        }

        // 第四層：繪製教學引導層
        if (showGuide && chapter1Bounds != null) {
            val density = LocalDensity.current
            val guideX = with(density) { chapter1Bounds!!.center.x.toDp() } + 70.dp
            val guideY = with(density) { chapter1Bounds!!.top.toDp() } + 120.dp

            HandGuideView(
                modifier = Modifier.offset(x = guideX, y = guideY)
            )
        }

        // 第五層：對話框
        if (showSecretKeyAlert) {
            SecretKeyDialog(
                onDismiss = { showSecretKeyAlert = false },
                onConfirm = { input ->
                    when (input) {
                        "cocoyyds" -> GameDataService.unlockAllStages()
                        "coco324" -> GameDataService.resetAllData()
                    }
                    showSecretKeyAlert = false
                }
            )
        }
    }
}


// MARK: - 單一章節 (ChapterMask)
@Composable
fun ChapterMask(
    chapterNumber: Int,
    onChapterSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUnlocked = GameDataService.isChapterUnlocked(chapterNumber)
    val isNew = chapterNumber == GameDataService.highestUnlockedChapter
    var isPulsing by remember { mutableStateOf(false) }

    LaunchedEffect(isNew) { isPulsing = isNew }

    val maskShapeResId = when (chapterNumber) {
        1 -> R.drawable.selecting_1
        2 -> R.drawable.selecting_2
        3 -> R.drawable.selecting_3
        4 -> R.drawable.selecting_4
        5 -> R.drawable.selecting_5
        else -> 0
    }

    if (maskShapeResId == 0) return

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Box(
        modifier = modifier
            .clickable(
                enabled = isUnlocked,
                onClick = { onChapterSelect(chapterNumber) },
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
    ) {
        val overlayColor: Color? = when {
            !isUnlocked -> Color.Black.copy(alpha = 0.6f)
            isNew && isPulsing -> Color.Yellow.copy(alpha = glowAlpha)
            else -> null
        }

        if (overlayColor != null) {
            Image(
                painter = painterResource(id = maskShapeResId),
                contentDescription = "Chapter $chapterNumber Overlay",
                modifier = Modifier.fillMaxSize(),
                colorFilter = ColorFilter.tint(overlayColor, BlendMode.SrcAtop)
            )
        }
    }
}

// MARK: - 教學手指 (HandGuideView)
@Composable
fun HandGuideView(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "hand_anim")
    val offsetX by infiniteTransition.animateValue(
        initialValue = 5.dp, targetValue = (-5).dp,
        typeConverter = Dp.VectorConverter,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "handOffsetX"
    )
    val offsetY by infiniteTransition.animateValue(
        initialValue = 5.dp, targetValue = (-5).dp,
        typeConverter = Dp.VectorConverter,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "handOffsetY"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.hand_pointer),
            contentDescription = "Guide Hand",
            modifier = Modifier.size(50.dp).offset(x = offsetX, y = offsetY)
        )
        Text(
            text = "點擊這裡開始",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Yellow
        )
    }
}

// MARK: - 彩蛋對話框 (SecretKeyDialog)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretKeyDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("芝麻開門！！") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("請輸入凍頂可可...") }
            )
        },
        confirmButton = { Button(onClick = { onConfirm(text) }) { Text("好Q") } },
        dismissButton = { Button(onClick = onDismiss) { Text("取消") } }
    )
}