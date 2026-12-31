package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MessageStatus
import com.example.ui.theme.AvatarPalette
import com.example.ui.theme.LocalSakuraColors
import com.example.ui.theme.SakuraPink
import com.example.ui.theme.SakuraPinkLight
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class PetalSpec(
    val startX: Float,
    val startY: Float,
    val size: Float,
    val speed: Float,
    val driftAmp: Float,
    val phase: Float,
    val rotationSpeed: Float,
    val alpha: Float
)

@Composable
fun FloatingSakuraPetals(
    modifier: Modifier = Modifier,
    petalCount: Int = 18
) {
    val petals = remember(petalCount) {
        val rng = Random(42)
        List(petalCount) {
            PetalSpec(
                startX = rng.nextFloat(),
                startY = rng.nextFloat(),
                size = 6f + rng.nextFloat() * 10f,
                speed = 0.06f + rng.nextFloat() * 0.08f,
                driftAmp = 0.03f + rng.nextFloat() * 0.05f,
                phase = rng.nextFloat() * 2f * PI.toFloat(),
                rotationSpeed = 40f + rng.nextFloat() * 90f,
                alpha = 0.25f + rng.nextFloat() * 0.45f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "petals")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petal_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        petals.forEach { p ->
            val t = (p.startY + progress * (p.speed * 16f)) % 1.15f - 0.08f
            val xNorm = (p.startX + sin((progress * 2f * PI + p.phase).toDouble()).toFloat() * p.driftAmp)
            val cx = xNorm * w
            val cy = t * h
            val angle = progress * p.rotationSpeed * 4f + p.phase * 57f
            rotate(degrees = angle, pivot = Offset(cx, cy)) {
                val path = Path().apply {
                    moveTo(cx, cy - p.size)
                    cubicTo(
                        cx + p.size * 0.9f, cy - p.size * 0.4f,
                        cx + p.size * 0.7f, cy + p.size * 0.8f,
                        cx, cy + p.size
                    )
                    cubicTo(
                        cx - p.size * 0.7f, cy + p.size * 0.8f,
                        cx - p.size * 0.9f, cy - p.size * 0.4f,
                        cx, cy - p.size
                    )
                    close()
                }
                drawPath(
                    path = path,
                    color = (if (p.alpha > 0.5f) SakuraPinkLight else SakuraPink).copy(alpha = p.alpha)
                )
            }
        }
    }
}

@Composable
fun SakuraAiRing(
    size: Dp = 44.dp,
    strokeWidth: Dp = 3.5.dp,
    showOrbImage: Boolean = true,
    modifier: Modifier = Modifier
) {
    val extended = LocalSakuraColors.current
    val transition = rememberInfiniteTransition(label = "ai_ring")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ai_ring_angle"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sakura_ai_avatar)
    } else null

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            rotate(degrees = angle) {
                drawCircle(
                    brush = Brush.sweepGradient(extended.aiRingColors),
                    style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
                )
            }
        }
        if (showOrbImage) {
            AsyncImage(
                model = R.drawable.img_sakura_ai_avatar,
                contentDescription = "Sakura AI",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size - strokeWidth * 2 - 2.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun AnimeAvatar(
    emoji: String,
    colorIndex: Int,
    size: Dp = 52.dp,
    isOnline: Boolean = false,
    hasUnreadRing: Boolean = false,
    isAi: Boolean = false,
    modifier: Modifier = Modifier
) {
    val extended = LocalSakuraColors.current
    if (isAi) {
        SakuraAiRing(size = size, strokeWidth = 3.dp, showOrbImage = true, modifier = modifier)
        return
    }
    val gradient = AvatarPalette[colorIndex.mod(AvatarPalette.size)]
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        if (hasUnreadRing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 2.5.dp,
                        brush = Brush.sweepGradient(extended.statusUnreadColors),
                        shape = CircleShape
                    )
                    .padding(3.5.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = (size.value * 0.44f).sp)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = (size.value * 0.46f).sp)
            }
        }
        if (isOnline && !hasUnreadRing) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.28f).coerceAtLeast(11f).dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(extended.onlineGreen)
            )
        }
    }
}

@Composable
fun ReadReceiptIcon(
    status: String,
    modifier: Modifier = Modifier,
    size: Dp = 15.dp
) {
    val extended = LocalSakuraColors.current
    val parsed = MessageStatus.entries.firstOrNull { it.name == status } ?: MessageStatus.READ
    val tint = if (parsed == MessageStatus.READ) extended.readReceiptBlue
    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    val icon = if (parsed == MessageStatus.SENT) Icons.Rounded.Done else Icons.Rounded.DoneAll
    Icon(
        imageVector = icon,
        contentDescription = parsed.name.lowercase(),
        tint = tint,
        modifier = modifier.size(size)
    )
}

@Composable
fun TypingDots(
    modifier: Modifier = Modifier,
    dotColor: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { idx ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 520, delayMillis = idx * 140),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$idx"
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = alpha))
            )
        }
    }
}

@Composable
fun AnimeQrCodeCard(
    seed: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "qr_scan")
    val scanY by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )
    val matrix = remember(seed) {
        val rng = Random(seed.hashCode())
        val n = 21
        Array(n) { r ->
            BooleanArray(n) { c ->
                val inFinder = (r < 7 && c < 7) || (r < 7 && c >= n - 7) || (r >= n - 7 && c < 7)
                if (inFinder) false else rng.nextFloat() > 0.45f
            }
        }
    }

    Box(
        modifier = modifier
            .size(210.dp)
            .clip(CircleShape.takeIf { false } ?: androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val n = 21
            val cell = size.width / n
            val ink = Color(0xFF1A102E)
            // Draw data dots
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(c * cell + cell * 0.08f, r * cell + cell * 0.08f),
                            size = Size(cell * 0.84f, cell * 0.84f),
                            cornerRadius = CornerRadius(cell * 0.28f, cell * 0.28f)
                        )
                    }
                }
            }
            // Finder patterns
            val finders = listOf(0 to 0, 0 to (n - 7), (n - 7) to 0)
            finders.forEach { (r, c) ->
                val x = c * cell
                val y = r * cell
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(x, y),
                    size = Size(7 * cell, 7 * cell),
                    cornerRadius = CornerRadius(cell * 1.4f, cell * 1.4f),
                    style = Stroke(width = cell * 0.9f)
                )
                drawRoundRect(
                    color = Color(0xFFFF6FA5),
                    topLeft = Offset(x + 2 * cell, y + 2 * cell),
                    size = Size(3 * cell, 3 * cell),
                    cornerRadius = CornerRadius(cell * 0.8f, cell * 0.8f)
                )
            }
            // Center Sakura emblem badge
            drawCircle(color = Color.White, radius = cell * 2.1f, center = center)
            drawCircle(
                brush = Brush.linearGradient(listOf(Color(0xFFFF6FA5), Color(0xFFB388FF))),
                radius = cell * 1.65f,
                center = center
            )
            // Animated scan laser line
            val ly = scanY * size.height
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0xFFFF6FA5), Color(0xFF5CE1E6), Color.Transparent)
                ),
                start = Offset(0f, ly),
                end = Offset(size.width, ly),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Text("🌸", fontSize = 18.sp)
    }
}

fun formatChatTimestamp(timestamp: Long): String {
    val now = Calendar.getInstance()
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when {
        now.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR) ->
            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
        now.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) - cal.get(Calendar.DAY_OF_YEAR) == 1 -> "Yesterday"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

fun formatMessageTime(timestamp: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))

fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return if (m > 0) "${m}m ${s.toString().padStart(2, '0')}s" else "0:${s.toString().padStart(2, '0')}"
}
