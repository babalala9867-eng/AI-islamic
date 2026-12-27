package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.VoiceCallPhase

@Composable
fun VoiceCallScreen(
    phase: VoiceCallPhase,
    amplitude: Float,
    partialTranscript: String,
    userTranscript: String,
    aiTranscript: String,
    errorMessage: String?,
    language: AppLanguage,
    strings: AppStrings,
    onTapOrb: () -> Unit,
    onToggleMute: () -> Unit,
    onInterrupt: () -> Unit,
    onEndCall: () -> Unit
) {
    BackHandler(onBack = onEndCall)

    val transition = rememberInfiniteTransition(label = "voice_orb")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (phase) {
                    VoiceCallPhase.SPEAKING -> 650
                    VoiceCallPhase.THINKING -> 900
                    VoiceCallPhase.LISTENING -> 1150
                    else -> 2200
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val phaseLabel = when (phase) {
        VoiceCallPhase.LISTENING -> strings.voiceCallListening
        VoiceCallPhase.THINKING -> strings.voiceCallThinking
        VoiceCallPhase.SPEAKING -> strings.voiceCallSpeaking
        VoiceCallPhase.MUTED -> strings.voiceCallMuted
        VoiceCallPhase.IDLE -> strings.voiceCallTapToSpeak
    }

    val liveCaption = when {
        !errorMessage.isNullOrBlank() -> errorMessage
        phase == VoiceCallPhase.SPEAKING || phase == VoiceCallPhase.THINKING -> aiTranscript.ifBlank { userTranscript }
        partialTranscript.isNotBlank() -> partialTranscript
        userTranscript.isNotBlank() -> userTranscript
        else -> ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF061E17),
                        Color(0xFF0B3529),
                        Color(0xFF071A14)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.voiceCallTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent
                    )
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = language.nativeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Animated acoustic orb
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .testTag("voice_call_orb"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = this.center
                    val baseRadius = size.minDimension * 0.28f
                    val dynamicBoost = amplitude * (size.minDimension * 0.08f)
                    val r1 = (baseRadius + dynamicBoost) * pulse * 1.48f
                    val r2 = (baseRadius + dynamicBoost) * pulse * 1.18f
                    val r3 = (baseRadius + dynamicBoost * 0.6f) * (0.98f + (pulse - 1f) * 0.4f)

                    val haloColor = when (phase) {
                        VoiceCallPhase.SPEAKING -> GoldAccent
                        VoiceCallPhase.THINKING -> Color(0xFF83D9BD)
                        VoiceCallPhase.MUTED -> Color(0xFF6B7B75)
                        else -> Color(0xFF47C59C)
                    }

                    drawCircle(
                        color = haloColor.copy(alpha = 0.12f),
                        radius = r1,
                        center = center
                    )
                    drawCircle(
                        color = haloColor.copy(alpha = 0.22f),
                        radius = r2,
                        center = center
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF6E7BD),
                                haloColor,
                                Color(0xFF0A4A36)
                            ),
                            center = center,
                            radius = r3.coerceAtLeast(10f)
                        ),
                        radius = r3,
                        center = center
                    )
                }

                Surface(
                    onClick = onTapOrb,
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier.size(160.dp)
                ) {}
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.titleMedium,
                color = if (errorMessage != null) Color(0xFFFFB4AB) else Color.White,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Live transcript box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                if (liveCaption.isNotBlank()) {
                    Text(
                        text = liveCaption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.8f))

            // Controls row
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Surface(
                    onClick = onToggleMute,
                    shape = CircleShape,
                    color = if (phase == VoiceCallPhase.MUTED) Color.White
                    else Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("voice_call_mute_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (phase == VoiceCallPhase.MUTED) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "Mute",
                            tint = if (phase == VoiceCallPhase.MUTED) Color(0xFF072A20) else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                if (phase == VoiceCallPhase.SPEAKING || phase == VoiceCallPhase.THINKING) {
                    Surface(
                        onClick = onInterrupt,
                        shape = CircleShape,
                        color = GoldAccent.copy(alpha = 0.92f),
                        modifier = Modifier
                            .size(60.dp)
                            .testTag("voice_call_interrupt_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = strings.voiceCallInterrupt,
                                tint = Color(0xFF1F1604),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = onEndCall,
                    shape = CircleShape,
                    color = Color(0xFFD93F3A),
                    modifier = Modifier
                        .size(68.dp)
                        .testTag("voice_call_end_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = strings.voiceCallEnd,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}
