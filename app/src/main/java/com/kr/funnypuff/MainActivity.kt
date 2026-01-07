package com.kr.funnypuff

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kr.funnypuff.ui.theme.FunnyPuffTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FunnyPuffTheme {
                FartApp()
            }
        }
    }
}

//1은 적당하게 짧, 2는 김 ,3도김, 4 짧,5 적당
@Composable
fun FartApp() {
    val context = LocalContext.current
    val shortPlayers = remember {
        listOf(
            R.raw.sound1,
            R.raw.sound4,
            R.raw.sound5
        ).mapNotNull { MediaPlayer.create(context, it) }
    }
    val longPlayers = remember {
        listOf(
            R.raw.sound2,
            R.raw.sound3,
            R.raw.sound6
        ).mapNotNull { MediaPlayer.create(context, it) }
    }
    val longLoop = remember(longPlayers) { LoopingSoundPlayer(longPlayers) }

    DisposableEffect(Unit) {
        onDispose {
            shortPlayers.forEach { it.release() }
            longLoop.release()
        }
    }

    FartScreen(
        onShortFart = { playRandom(shortPlayers) },
        onLongFartStart = { longLoop.start() },
        onLongFartEnd = { longLoop.stop() }
    )
}

private fun playRandom(players: List<MediaPlayer>) {
    if (players.isEmpty()) {
        return
    }
    val player = players.random()
    if (player.isPlaying) {
        player.seekTo(0)
    }
    player.start()
}

private class LoopingSoundPlayer(private val players: List<MediaPlayer>) {
    private var active = false
    private var current: MediaPlayer? = null
    private var order: List<MediaPlayer> = emptyList()
    private var orderIndex = 0

    fun start() {
        if (active || players.isEmpty()) {
            return
        }
        active = true
        resetOrder()
        playNext()
    }

    fun stop() {
        active = false
        current?.setOnCompletionListener(null)
        players.forEach { player ->
            if (player.isPlaying) {
                player.pause()
                player.seekTo(0)
            }
        }
        current = null
    }

    fun release() {
        stop()
        players.forEach { it.release() }
    }

    private fun playNext() {
        if (!active || players.isEmpty()) {
            return
        }
        val next = nextInOrder()
        current = next
        next.seekTo(0)
        next.setOnCompletionListener {
            if (active) {
                playNext()
            }
        }
        next.start()
    }

    private fun resetOrder() {
        order = players.shuffled()
        orderIndex = 0
    }

    private fun nextInOrder(): MediaPlayer {
        if (order.isEmpty() || orderIndex >= order.size) {
            resetOrder()
        }
        val next = order[orderIndex]
        orderIndex += 1
        return next
    }
}

@Composable
fun FartScreen(
    onShortFart: () -> Unit,
    onLongFartStart: () -> Unit,
    onLongFartEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFF4D8),
            Color(0xFFFFC777),
            Color(0xFF7BD4CF)
        )
    )
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(background)
            .padding(24.dp)
    ) {
        PlayfulBubbles(modifier = Modifier.fillMaxSize())
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(700)) +
                slideInVertically(
                    animationSpec = tween(700),
                    initialOffsetY = { it / 6 }
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.title_funny_puff),
                    fontSize = 42.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF2B1F17),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.subtitle_hold),
                    fontSize = 16.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5C3F2E),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                StickerTag(text = stringResource(R.string.sticker_hold_big))
                Spacer(modifier = Modifier.height(12.dp))
                PuffButton(
                    onShortPress = onShortFart,
                    onLongPressStart = onLongFartStart,
                    onLongPressEnd = onLongFartEnd
                )
            }
        }
    }
}

@Composable
fun PuffButton(
    onShortPress: () -> Unit,
    onLongPressStart: () -> Unit,
    onLongPressEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var longPressTriggered by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "button-scale"
    )
    val pressOffset = if (isPressed) 6.dp else 0.dp
    val shadowSize = if (isPressed) 6.dp else 16.dp
    val buttonBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFE08A),
            Color(0xFFFF7A59),
            Color(0xFFFF6A4A)
        )
    )

    Box(
        modifier = modifier
            .offset(y = pressOffset)
            .scale(scale)
            .size(180.dp)
            .shadow(shadowSize, CircleShape)
            .background(
                brush = buttonBrush,
                shape = CircleShape
            )
            .border(4.dp, Color(0xFFFFE9B5), CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        longPressTriggered = false
                        val released = tryAwaitRelease()
                        isPressed = false
                        if (longPressTriggered) {
                            onLongPressEnd()
                            longPressTriggered = false
                            return@detectTapGestures
                        }
                        if (released) {
                            onShortPress()
                        }
                        longPressTriggered = false
                    },
                    onLongPress = {
                        longPressTriggered = true
                        onLongPressStart()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(128.dp)
                .background(
                    color = Color(0xFFFFB469),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.button_label),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                color = Color(0xFF201410)
            )
        }
    }
}

@Composable
fun StickerTag(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .rotate(-6f)
            .background(
                color = Color(0xFFFFE08A),
                shape = RoundedCornerShape(18.dp)
            )
            .border(2.dp, Color(0xFF2B1F17), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            color = Color(0xFF2B1F17)
        )
    }
}

@Composable
fun PlayfulBubbles(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Bubble(size = 160.dp, offsetX = 16.dp, offsetY = 28.dp, color = Color(0xFFFFF0C7))
        Bubble(size = 90.dp, offsetX = 220.dp, offsetY = 60.dp, color = Color(0xFFFFD5A6))
        Bubble(size = 120.dp, offsetX = 40.dp, offsetY = 420.dp, color = Color(0xFFD8F1EE))
        Bubble(size = 70.dp, offsetX = 260.dp, offsetY = 520.dp, color = Color(0xFFFFE6C9))
        Bubble(size = 110.dp, offsetX = 200.dp, offsetY = 720.dp, color = Color(0xFFD7EFEA))
    }
}

@Composable
fun Bubble(size: Dp, offsetX: Dp, offsetY: Dp, color: Color) {
    Box(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .size(size)
            .background(color.copy(alpha = 0.5f), CircleShape)
    )
}

@Preview(showBackground = true)
@Composable
fun FartPreview() {
    FunnyPuffTheme {
        FartScreen(
            onShortFart = {},
            onLongFartStart = {},
            onLongFartEnd = {}
        )
    }
}
