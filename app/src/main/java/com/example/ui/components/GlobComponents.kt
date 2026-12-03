package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CodeHeaderSurface
import com.example.ui.theme.CodeSurface
import com.example.ui.theme.GlobPurple
import com.example.ui.theme.GlobPurpleBright
import com.example.ui.theme.GlobPurpleDeep
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlobColors
import com.example.utils.FeedbackHelper
import com.example.viewmodel.ThinkingPhase
import kotlinx.coroutines.delay

@Composable
fun GlobLogoMark(
    size: Dp = 72.dp,
    glowEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val boxShape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (glowEnabled) {
                    Modifier.shadow(
                        elevation = 20.dp,
                        shape = boxShape,
                        ambientColor = GlobPurpleBright,
                        spotColor = GlobPurple
                    )
                } else Modifier
            )
            .clip(boxShape)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        GlobPurpleBright.copy(alpha = 0.7f),
                        Color.White.copy(alpha = 0.25f),
                        GlobPurpleDeep.copy(alpha = 0.7f)
                    )
                ),
                shape = boxShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_glob_ai_logo),
            contentDescription = "Glob AI Logo",
            modifier = Modifier.size(size),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val globColors = LocalGlobColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = globColors.glassSurface,
        border = BorderStroke(1.dp, globColors.glassBorder),
        tonalElevation = 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun ThinkingCookingIndicator(
    phase: ThinkingPhase,
    modifier: Modifier = Modifier
) {
    if (phase != ThinkingPhase.THINKING && phase != ThinkingPhase.COOKING) return

    val infinite = rememberInfiniteTransition(label = "thinking_dots")
    val dot1 by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = LinearEasing), RepeatMode.Reverse),
        label = "d1"
    )
    val dot2 by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 180, LinearEasing), RepeatMode.Reverse),
        label = "d2"
    )
    val dot3 by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, 360, LinearEasing), RepeatMode.Reverse),
        label = "d3"
    )

    val label = if (phase == ThinkingPhase.THINKING) "Thinking..." else "Cooking..."
    val globColors = LocalGlobColors.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = globColors.glassSurface,
        border = BorderStroke(1.dp, globColors.glassBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlobLogoMark(size = 24.dp, glowEnabled = false)
            AnimatedContent(targetState = label, label = "phase_text") { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(dot1, dot2, dot3).forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(GlobPurpleBright.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

private sealed interface MessageSegment {
    data class PlainText(val text: String) : MessageSegment
    data class CodeBlock(val language: String, val code: String) : MessageSegment
}

@Composable
fun MarkdownCodeMessage(
    content: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val segments = remember(content) { parseMessageSegments(content) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        segments.forEach { segment ->
            when (segment) {
                is MessageSegment.PlainText -> {
                    if (segment.text.isNotBlank()) {
                        SelectionContainer {
                            Text(
                                text = formatInlineMarkdown(segment.text, textColor),
                                style = MaterialTheme.typography.bodyLarge,
                                color = textColor
                            )
                        }
                    }
                }
                is MessageSegment.CodeBlock -> {
                    CodeBlockCard(
                        language = segment.language,
                        code = segment.code
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeBlockCard(
    language: String,
    code: String
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlobPurple.copy(alpha = 0.32f), RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = CodeSurface
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CodeHeaderSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = GlobPurpleBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = language.ifBlank { "code" }.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD8B4FE)
                    )
                }

                TextButton(
                    onClick = {
                        FeedbackHelper.copyToClipboard(context, "Glob AI Code", code)
                        copied = true
                    }
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = "Copy code",
                        tint = if (copied) Color(0xFF34D399) else Color(0xFFE5E7EB),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (copied) "Copied" else "Copy Code",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (copied) Color(0xFF34D399) else Color(0xFFE5E7EB)
                    )
                }
            }

            SelectionContainer {
                Text(
                    text = highlightCodeSyntax(code),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(14.dp)
                )
            }
        }
    }
}

private fun parseMessageSegments(input: String): List<MessageSegment> {
    val result = mutableListOf<MessageSegment>()
    val regex = Regex("```([a-zA-Z0-9_+#.-]*)\\n?([\\s\\S]*?)```")
    var lastIndex = 0
    for (match in regex.findAll(input)) {
        if (match.range.first > lastIndex) {
            result.add(MessageSegment.PlainText(input.substring(lastIndex, match.range.first).trim()))
        }
        val lang = match.groupValues[1].trim()
        val code = match.groupValues[2].trimEnd()
        result.add(MessageSegment.CodeBlock(lang, code))
        lastIndex = match.range.last + 1
    }
    if (lastIndex < input.length) {
        result.add(MessageSegment.PlainText(input.substring(lastIndex).trim()))
    }
    if (result.isEmpty()) {
        result.add(MessageSegment.PlainText(input))
    }
    return result
}

private fun formatInlineMarkdown(raw: String, baseColor: Color): AnnotatedString {
    val lines = raw.lines()
    return buildAnnotatedString {
        lines.forEachIndexed { idx, line ->
            val trimmed = line.trimStart()
            val cleanLine = when {
                trimmed.startsWith("### ") -> trimmed.removePrefix("### ")
                trimmed.startsWith("## ") -> trimmed.removePrefix("## ")
                trimmed.startsWith("# ") -> trimmed.removePrefix("# ")
                trimmed.startsWith("- ") -> "• ${trimmed.removePrefix("- ")}"
                trimmed.startsWith("* ") -> "• ${trimmed.removePrefix("* ")}"
                else -> line
            }
            val isHeading = trimmed.startsWith("#")
            if (isHeading) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                    append(cleanLine.replace("**", ""))
                }
            } else {
                appendBoldAndCodeSpans(cleanLine, baseColor)
            }
            if (idx < lines.lastIndex) append("\n")
        }
    }
}

private fun AnnotatedString.Builder.appendBoldAndCodeSpans(line: String, baseColor: Color) {
    val tokenRegex = Regex("(\\*\\*[^*]+\\*\\*|`[^`]+`)")
    var cursor = 0
    for (m in tokenRegex.findAll(line)) {
        if (m.range.first > cursor) {
            append(line.substring(cursor, m.range.first))
        }
        val token = m.value
        if (token.startsWith("**")) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                append(token.removeSurrounding("**"))
            }
        } else {
            withStyle(
                SpanStyle(
                    fontFamily = JetBrainsMonoFamily,
                    background = GlobPurple.copy(alpha = 0.16f),
                    color = baseColor
                )
            ) {
                append(token.removeSurrounding("`"))
            }
        }
        cursor = m.range.last + 1
    }
    if (cursor < line.length) {
        append(line.substring(cursor))
    }
}

private val CODE_KEYWORDS = setOf(
    "fun", "val", "var", "class", "object", "interface", "data", "sealed", "enum",
    "return", "if", "else", "when", "for", "while", "import", "package", "private",
    "public", "override", "suspend", "async", "await", "function", "const", "let",
    "def", "from", "try", "catch", "throw", "true", "false", "null", "None", "new",
    "int", "string", "bool", "void", "export", "default", "struct", "impl"
)

private fun highlightCodeSyntax(code: String): AnnotatedString {
    val baseColor = Color(0xFFE2E8F0)
    val keywordColor = Color(0xFFC084FC)
    val stringColor = Color(0xFF34D399)
    val commentColor = Color(0xFF64748B)
    val numberColor = Color(0xFFFBBF24)

    return buildAnnotatedString {
        val lines = code.lines()
        lines.forEachIndexed { lineIdx, line ->
            val trimmed = line.trimStart()
            if (trimmed.startsWith("//") || trimmed.startsWith("#")) {
                withStyle(SpanStyle(color = commentColor, fontStyle = FontStyle.Italic)) {
                    append(line)
                }
            } else {
                val tokenRegex = Regex("(\"[^\"]*\"|'[^']*'|\\b[A-Za-z_][A-Za-z0-9_]*\\b|\\b\\d+(?:\\.\\d+)?\\b)")
                var cursor = 0
                for (m in tokenRegex.findAll(line)) {
                    if (m.range.first > cursor) {
                        withStyle(SpanStyle(color = baseColor)) {
                            append(line.substring(cursor, m.range.first))
                        }
                    }
                    val tok = m.value
                    val color = when {
                        tok.startsWith("\"") || tok.startsWith("'") -> stringColor
                        tok in CODE_KEYWORDS -> keywordColor
                        tok.first().isDigit() -> numberColor
                        else -> baseColor
                    }
                    withStyle(SpanStyle(color = color)) {
                        append(tok)
                    }
                    cursor = m.range.last + 1
                }
                if (cursor < line.length) {
                    withStyle(SpanStyle(color = baseColor)) {
                        append(line.substring(cursor))
                    }
                }
            }
            if (lineIdx < lines.lastIndex) append("\n")
        }
    }
}
