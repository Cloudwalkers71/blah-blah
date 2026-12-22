package com.example.ui.screens

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import kotlinx.coroutines.delay

/**
 * Full-screen pure-black splash video player using TextureView + Matrix scaling
 * so the Cloudwalkers intro video renders significantly larger and centered
 * with zero static image overlay.
 */
@Composable
fun SplashVideoScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var exiting by remember { mutableStateOf(false) }
    var finishedSent by remember { mutableStateOf(false) }

    val triggerFinish: () -> Unit = remember {
        {
            if (!exiting) {
                exiting = true
            }
        }
    }

    val fadeAlpha by animateFloatAsState(
        targetValue = if (exiting) 0f else 1f,
        animationSpec = tween(durationMillis = 260),
        finishedListener = {
            if (exiting && !finishedSent) {
                finishedSent = true
                onFinished()
            }
        },
        label = "splashFade"
    )

    // Safety fallback in case decoder stalls on low-end/emulator devices
    LaunchedEffect(Unit) {
        delay(6500L)
        triggerFinish()
    }

    val videoUri = remember(context) {
        Uri.parse("android.resource://${context.packageName}/${R.raw.cloudwalkers_splash}")
    }

    var playerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var surfaceRef by remember { mutableStateOf<Surface?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                playerRef?.stop()
            } catch (_: Exception) {
                // Safe no-op
            }
            try {
                playerRef?.release()
            } catch (_: Exception) {
                // Safe no-op
            }
            playerRef = null
            try {
                surfaceRef?.release()
            } catch (_: Exception) {
                // Safe no-op
            }
            surfaceRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fadeAlpha }
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                triggerFinish()
            }
            .testTag("splash_video_screen"),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    isOpaque = true

                    fun applyLargeCenterTransform(viewW: Int, viewH: Int, videoW: Int, videoH: Int) {
                        if (viewW <= 0 || viewH <= 0 || videoW <= 0 || videoH <= 0) return
                        // Android TextureView maps video stretched to viewW x viewH by default.
                        // Undo stretch, then scale up by width (with gentle 1.04x zoom) so the
                        // animated logo feels bold and fills the viewport without clipping edges.
                        val baseScaleX = viewW.toFloat() / videoW.toFloat()
                        val zoomScale = baseScaleX * 1.04f
                        val scaledW = videoW * zoomScale
                        val scaledH = videoH * zoomScale
                        val matrix = Matrix().apply {
                            setScale(scaledW / viewW.toFloat(), scaledH / viewH.toFloat())
                            postTranslate((viewW - scaledW) * 0.5f, (viewH - scaledH) * 0.5f)
                        }
                        setTransform(matrix)
                    }

                    val textureView = this

                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        private var videoW = 0
                        private var videoH = 0

                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                            val surface = Surface(st)
                            surfaceRef = surface
                            try {
                                val mp = MediaPlayer().apply {
                                    setDataSource(ctx, videoUri)
                                    setSurface(surface)
                                    isLooping = false
                                    setOnVideoSizeChangedListener { _, vw, vh ->
                                        videoW = vw
                                        videoH = vh
                                        applyLargeCenterTransform(textureView.width, textureView.height, vw, vh)
                                    }
                                    setOnPreparedListener { readyMp ->
                                        videoW = readyMp.videoWidth
                                        videoH = readyMp.videoHeight
                                        applyLargeCenterTransform(textureView.width, textureView.height, videoW, videoH)
                                        readyMp.start()
                                    }
                                    setOnCompletionListener { triggerFinish() }
                                    setOnErrorListener { _, _, _ ->
                                        triggerFinish()
                                        true
                                    }
                                    prepareAsync()
                                }
                                playerRef = mp
                            } catch (_: Exception) {
                                triggerFinish()
                            }
                        }

                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                            applyLargeCenterTransform(width, height, videoW, videoH)
                        }

                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                            try {
                                playerRef?.release()
                            } catch (_: Exception) {
                            }
                            playerRef = null
                            try {
                                surfaceRef?.release()
                            } catch (_: Exception) {
                            }
                            surfaceRef = null
                            return true
                        }

                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .safeDrawingPadding()
                .padding(20.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.14f))
                .clickable { triggerFinish() }
                .padding(horizontal = 16.dp, vertical = 9.dp)
                .testTag("splash_skip_button")
        ) {
            Text(
                text = "Skip",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
