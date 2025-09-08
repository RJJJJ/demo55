// ✅ 修正了 package name，與您的資料夾結構完全匹配
package com.top.fullscore.ui.splash

import android.content.Context
import androidx.annotation.OptIn
// ✅ 補全了所有動畫相關的 import
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.edit
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.top.fullscore.R
import com.top.fullscore.data.GameDataService

@OptIn(UnstableApi::class)
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val context = LocalContext.current

    var videoDidFinish by remember { mutableStateOf(false) }
    var showTermsOfService by remember { mutableStateOf(false) }

    val sharedPrefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    var userAcceptedTerms by remember { mutableStateOf(sharedPrefs.getBoolean("userAcceptedTerms", false)) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val videoUri = "android.resource://${context.packageName}/${R.raw.loading_animation}"
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = true
        }
    }

    LaunchedEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    videoDidFinish = true
                }
            }
        }
        exoPlayer.addListener(listener)
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (videoDidFinish) {
            MainContentView(
                onTap = {
                    if (userAcceptedTerms) {
                        onFinished()
                    } else {
                        showTermsOfService = true
                    }
                }
            )

            if (showTermsOfService) {
                TermsOfServiceView(
                    onAccept = {
                        sharedPrefs.edit { putBoolean("userAcceptedTerms", true) }
                        userAcceptedTerms = true
                        showTermsOfService = false
                    }
                )
            }
        } else {
            AndroidView(
                factory = {
                    PlayerView(it).apply {
                        player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MainContentView(onTap: () -> Unit) {
    val isPhone = LocalConfiguration.current.screenWidthDp.dp < 600.dp
    val backgroundImageRes = if (isPhone) R.drawable.loading_picture_iphone else R.drawable.loading_picture

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onTap
            )
    ) {
        Image(
            painter = painterResource(id = backgroundImageRes),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isPhone) 200.dp else 300.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = "點擊任意位置繼續",
                fontSize = if (isPhone) 22.sp else 34.sp,
                color = Color.White,
                modifier = Modifier.alpha(alpha)
            )
        }
    }
}

@Composable
private fun TermsOfServiceView(onAccept: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("使用條款", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        // 請將您的使用條款全文貼到這裡
                        text = "版權與所有權\n" +
                                "本應用程式內包含的所有內容（包括但不限於文字、圖片、圖表和設計），除非另有說明，均屬於其原版權所有者的財產，並且受版權法及國際條約的保護。用戶不得對這些內容進行任何形式的商業利用、再發佈或複製，除非獲得明確的書面授權。\n" +
                                "\n" +
                                "內容來源與使用\n" +
                                "本應用程式部分內容來源於澳門特別行政區交通事務局的《駕駛理論測驗》公開資料（www.dsat.gov.mo）。\n" +
                                "\n" +
                                "用戶責任\n" +
                                "使用本應用程式即表示您同意遵守所有的使用條款，並保證您不會使用本應用程式的內容進行任何形式的非法或不當行為。您同意不會對應用程式內容進行任何修改、再分發或商業化行為，除非您已經獲得適當的授權。\n" +
                                "\n" +
                                "免責聲明\n" +
                                "本應用程式的所有內容，均以「現狀」提供。開發者不保證內容的準確性、完整性或可靠性，並對因使用本應用程式內容而產生的任何損害或損失不承擔任何責任。對於外部網站或服務的連結，本應用程式不負任何責任。\n" +
                                "\n" +
                                "變更與更新\n" +
                                "我們保留隨時修改或更新本使用條款的權利。當條款有所更動時，會在應用程式內及相關頁面發佈通知並標明更新日期。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                    Text("我已閱讀並同意")
                }
            }
        }
    }
}