package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean

private val StartupBrandTitleColor = Color(0xFFEAEAEA)
private val StartupBrandSubtitleColor = Color(0xFF888888)
private val StartupDisclaimerShortColor = Color(0xFF999999)
private const val FALLBACK_DISPLAY_DURATION_MS = 1200L
private const val VIDEO_WATCHDOG_TIMEOUT_MS = 6500L

@Composable
fun FoxStartupScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler {
        // 启动动画期间屏蔽误触返回，播放结束后自动进入游戏
    }

    val hasFinished = remember { AtomicBoolean(false) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    val finishOnce = remember {
        {
            if (hasFinished.compareAndSet(false, true)) {
                currentOnFinished()
            }
        }
    }

    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var isPrepared by remember { mutableStateOf(false) }
    var isVideoRendering by remember { mutableStateOf(false) }
    var showFallbackLogo by remember { mutableStateOf(false) }
    var savedPositionMs by remember { mutableIntStateOf(0) }
    var isResumed by remember {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        )
    }

    var brandTextVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        brandTextVisible = true
    }
    val brandTextAlpha by animateFloatAsState(
        targetValue = if (brandTextVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 700, delayMillis = 150),
        label = "brand_text_fade_in"
    )

    // 视频播放失败时展示备用 Fox Logo 后自动进入游戏
    LaunchedEffect(showFallbackLogo) {
        if (showFallbackLogo) {
            delay(FALLBACK_DISPLAY_DURATION_MS)
            finishOnce()
        }
    }

    // 防卡死超时机制：仅统计前台活跃时间，避免黑屏停滞
    LaunchedEffect(isResumed, showFallbackLogo) {
        if (!showFallbackLogo && isResumed && !hasFinished.get()) {
            var elapsedMs = 0L
            val stepMs = 250L
            while (elapsedMs < VIDEO_WATCHDOG_TIMEOUT_MS && !hasFinished.get()) {
                delay(stepMs)
                elapsedMs += stepMs
            }
            if (!hasFinished.get()) {
                finishOnce()
            }
        }
    }

    // 前后台生命周期联动与资源释放
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isResumed = true
                    val vv = videoViewRef
                    if (vv != null && isPrepared && !showFallbackLogo && !hasFinished.get() && !vv.isPlaying) {
                        if (savedPositionMs > 0) {
                            vv.seekTo(savedPositionMs)
                        }
                        vv.start()
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isResumed = false
                    val vv = videoViewRef
                    if (vv != null && vv.isPlaying) {
                        savedPositionMs = vv.currentPosition
                        vv.pause()
                    }
                }
                Lifecycle.Event.ON_DESTROY -> {
                    videoViewRef?.stopPlayback()
                    videoViewRef = null
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            videoViewRef?.stopPlayback()
            videoViewRef = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("fox_startup_screen"),
        contentAlignment = Alignment.Center
    ) {
        if (!showFallbackLogo) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val container = FrameLayout(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }

                    val videoView = VideoView(ctx).apply {
                        setMediaController(null)

                        val videoUri = Uri.parse(
                            "android.resource://${ctx.packageName}/${R.raw.fox_intro}"
                        )
                        setVideoURI(videoUri)

                        setOnInfoListener { _, what, _ ->
                            if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                                isVideoRendering = true
                                true
                            } else {
                                false
                            }
                        }

                        setOnPreparedListener { player ->
                            isPrepared = true
                            player.isLooping = false
                            player.setVideoScalingMode(
                                MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT
                            )
                            if (savedPositionMs > 0) {
                                seekTo(savedPositionMs)
                            }
                            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                                start()
                            }
                            postDelayed({ isVideoRendering = true }, 150L)
                        }

                        setOnCompletionListener {
                            finishOnce()
                        }

                        setOnErrorListener { _, _, _ ->
                            showFallbackLogo = true
                            true
                        }
                    }

                    val videoParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    container.addView(videoView, videoParams)
                    videoViewRef = videoView
                    container
                }
            )

            // 首帧渲染前覆盖纯黑遮罩，避免 Surface 初始化闪烁
            if (!isVideoRendering) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }
        } else {
            Image(
                painter = painterResource(id = R.drawable.fox_logo_white),
                contentDescription = stringResource(id = R.string.startup_logo_content_description),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .sizeIn(maxWidth = 240.dp, maxHeight = 140.dp)
                    .testTag("fox_fallback_logo")
            )
        }

        // 底部中央品牌署名文字
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                .alpha(brandTextAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.startup_brand_title),
                color = StartupBrandTitleColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.5.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.startup_brand_subtitle),
                color = StartupBrandSubtitleColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 1.2.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.startup_disclaimer_short),
                color = StartupDisclaimerShortColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}
