package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CallDirection
import com.example.data.CallKind
import com.example.data.CallLogEntity
import com.example.ui.components.AnimeAvatar
import com.example.ui.components.FloatingSakuraPetals
import com.example.ui.components.formatChatTimestamp
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalSakuraColors
import com.example.ui.theme.SakuraPink
import com.example.viewmodel.ActiveCallSession
import kotlinx.coroutines.delay

@Composable
fun CallsTab(
    calls: List<CallLogEntity>,
    onStartCall: (name: String, emoji: String, colorIdx: Int, kind: CallKind) -> Unit,
    onClearCalls: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val extended = LocalSakuraColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("calls_list"),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 96.dp
        )
    ) {
        // Create Call Link card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Join my SakuraChat call room! https://sakurachat.app/call/kyoto-bloom"
                            )
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Call Link"))
                    }
                    .testTag("create_call_link_card"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(extended.sakuraGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = "Create call link", tint = Color.White)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Create call link", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Share a link for your SakuraChat voice or video call",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (calls.isNotEmpty()) {
                    TextButton(onClick = onClearCalls) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }
        }

        if (calls.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.Call,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("No recent calls", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tap any contact's phone icon to start a call!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(calls, key = { it.id }) { call ->
                val isMissed = call.direction == CallDirection.MISSED.name
                val kind = CallKind.entries.firstOrNull { it.name == call.kind } ?: CallKind.VOICE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartCall(call.contactName, call.avatarEmoji, call.avatarColorIndex, kind) }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                        .testTag("call_row_${call.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimeAvatar(
                        emoji = call.avatarEmoji,
                        colorIndex = call.avatarColorIndex,
                        size = 50.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = call.contactName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMissed) extended.missedRed else MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (call.direction) {
                                    CallDirection.MISSED.name -> Icons.AutoMirrored.Rounded.CallMissed
                                    CallDirection.OUTGOING.name -> Icons.AutoMirrored.Rounded.CallMade
                                    else -> Icons.AutoMirrored.Rounded.CallReceived
                                },
                                contentDescription = call.direction,
                                tint = if (isMissed) extended.missedRed else extended.onlineGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formatChatTimestamp(call.timestamp) +
                                    if (call.durationSec > 0) " • ${formatDuration(call.durationSec)}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { onStartCall(call.contactName, call.avatarEmoji, call.avatarColorIndex, kind) }) {
                        Icon(
                            imageVector = if (kind == CallKind.VIDEO) Icons.Rounded.Videocam else Icons.Rounded.Call,
                            contentDescription = "Call back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveCallOverlay(
    session: ActiveCallSession,
    onEndCall: (durationSec: Int) -> Unit
) {
    var seconds by remember { mutableIntStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }
    var videoOn by remember { mutableStateOf(session.kind == CallKind.VIDEO) }

    LaunchedEffect(session) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    val pulse = rememberInfiniteTransition(label = "call_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "ring_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0F2E), Color(0xFF2B1344), Color(0xFF0E0B1A))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        FloatingSakuraPetals(petalCount = 12)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = if (videoOn) "Sakura Video Call" else "Sakura Voice Call",
                color = Color(0xFFD8CCF2),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = session.contactName,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (seconds < 2) "Calling…" else formatDuration(seconds),
                color = SakuraPink,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(SakuraPink.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .size(138.dp)
                        .scale((ringScale + 1f) / 2f)
                        .clip(CircleShape)
                        .background(Color(0xFFB388FF).copy(alpha = 0.22f))
                )
                AnimeAvatar(
                    emoji = session.avatarEmoji,
                    colorIndex = session.avatarColorIndex,
                    size = 112.dp
                )
            }
            Spacer(Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color(0x66211B3A),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CallControlButton(
                        icon = if (muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = "Mute",
                        active = muted,
                        onClick = { muted = !muted }
                    )
                    CallControlButton(
                        icon = if (videoOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = "Video",
                        active = videoOn,
                        onClick = { videoOn = !videoOn }
                    )
                    CallControlButton(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = "Speaker",
                        active = speaker,
                        onClick = { speaker = !speaker }
                    )
                    IconButton(
                        onClick = { onEndCall(seconds) },
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF4D6D))
                            .testTag("end_call_button")
                    ) {
                        Icon(
                            Icons.Rounded.CallEnd,
                            contentDescription = "End call",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (active) SakuraPink else Color.White.copy(alpha = 0.14f))
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
    }
}
