package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppStrings
import com.example.data.ChatMessage
import com.example.data.MessageRole
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NotoSansArabicFamily
import com.example.ui.theme.isRtlText
import kotlinx.coroutines.delay

@Composable
fun UserMessageBubble(
    message: ChatMessage,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val textIsRtl = remember(message.text) { isRtlText(message.text) }
    val direction = if (textIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 6.dp
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (message.attachedImageFlag) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = strings.attachedImageLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.attachedImageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = if (textIsRtl) NotoSansArabicFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                            textDirection = if (textIsRtl) TextDirection.Rtl else TextDirection.ContentOrLtr
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssistantMessageItem(
    text: String,
    sources: List<String>,
    modelUsed: String,
    isBookmarked: Boolean,
    isSpeakingThis: Boolean,
    isStreaming: Boolean,
    strings: AppStrings,
    onSpeak: (() -> Unit)? = null,
    onBookmark: (() -> Unit)? = null,
    onRegenerate: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1800)
            copiedFeedback = false
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_icon_emblem_1798343531803)
    } else null

    val messageIsRtl = remember(text) { isRtlText(text) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier.size(30.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_icon_emblem_1798343531803,
                    contentDescription = strings.appName,
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                )
            }
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (isStreaming) {
                Text(
                    text = "•",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }

        FormattedIslamicText(
            rawText = text,
            defaultRtl = messageIsRtl,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 2.dp)
        )

        if (sources.isNotEmpty() && !isStreaming) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.sourcesLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                sources.forEach { src ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = src,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (!isStreaming) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(text))
                        copiedFeedback = true
                    },
                    modifier = Modifier.testTag("copy_message_button")
                ) {
                    Icon(
                        imageVector = if (copiedFeedback) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                        contentDescription = if (copiedFeedback) strings.copied else strings.copy,
                        tint = if (copiedFeedback) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (onSpeak != null) {
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.testTag("speak_message_button")
                    ) {
                        Icon(
                            imageVector = if (isSpeakingThis) Icons.Rounded.Stop else Icons.Outlined.VolumeUp,
                            contentDescription = if (isSpeakingThis) strings.stopReading else strings.readAloud,
                            tint = if (isSpeakingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (onBookmark != null) {
                    IconButton(
                        onClick = onBookmark,
                        modifier = Modifier.testTag("bookmark_message_button")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) strings.savedBookmark else strings.saveBookmark,
                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (onRegenerate != null) {
                    IconButton(
                        onClick = onRegenerate,
                        modifier = Modifier.testTag("regenerate_message_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = strings.regenerate,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (modelUsed.isNotBlank()) {
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (modelUsed.contains("lite")) "Fast" else "Shamela AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun FormattedIslamicText(
    rawText: String,
    defaultRtl: Boolean,
    modifier: Modifier = Modifier
) {
    val lines = remember(rawText) { rawText.lines() }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                return@forEach
            }

            when {
                // Qur'an / Hadith Arabic blockquote card
                trimmed.startsWith(">") -> {
                    val quoteText = trimmed.removePrefix(">").trim()
                    val quoteRtl = isRtlText(quoteText) || defaultRtl
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(48.dp)
                                    .background(GoldAccent)
                                    .align(Alignment.CenterVertically)
                            )
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (quoteRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = parseInlineBold(quoteText),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = if (quoteRtl) AmiriFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                        fontSize = if (quoteRtl) (MaterialTheme.typography.bodyLarge.fontSize.value + 3f).sp
                                        else MaterialTheme.typography.bodyLarge.fontSize,
                                        lineHeight = if (quoteRtl) 34.sp else 26.sp,
                                        textDirection = if (quoteRtl) TextDirection.Rtl else TextDirection.ContentOrLtr
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Headings
                trimmed.startsWith("#") -> {
                    val heading = trimmed.trimStart('#').trim()
                    val lineRtl = isRtlText(heading) || defaultRtl
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (lineRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Text(
                            text = parseInlineBold(heading),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = if (lineRtl) NotoSansArabicFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                fontWeight = FontWeight.Bold,
                                textDirection = if (lineRtl) TextDirection.Rtl else TextDirection.ContentOrLtr
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        )
                    }
                }

                // Bullet item
                trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                    val itemText = trimmed.drop(2).trim()
                    val lineRtl = isRtlText(itemText) || defaultRtl
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (lineRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = parseInlineBold(itemText),
                                style = LocalTextStyle.current.merge(
                                    MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = if (lineRtl) NotoSansArabicFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                        textDirection = if (lineRtl) TextDirection.Rtl else TextDirection.ContentOrLtr
                                    )
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Paragraph
                else -> {
                    val lineRtl = isRtlText(trimmed) || defaultRtl
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (lineRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Text(
                            text = parseInlineBold(trimmed),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = if (lineRtl) NotoSansArabicFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                textDirection = if (lineRtl) TextDirection.Rtl else TextDirection.ContentOrLtr
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

private fun parseInlineBold(text: String): AnnotatedString = buildAnnotatedString {
    var idx = 0
    while (idx < text.length) {
        val start = text.indexOf("**", idx)
        if (start == -1) {
            append(text.substring(idx))
            break
        }
        append(text.substring(idx, start))
        val end = text.indexOf("**", start + 2)
        if (end == -1) {
            append(text.substring(start))
            break
        }
        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
            append(text.substring(start + 2, end))
        }
        idx = end + 2
    }
}

fun ChatMessage.isUserRole(): Boolean = MessageRole.fromId(role) == MessageRole.USER
