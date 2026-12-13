package com.javastudio.mobile.ui.screens.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.javastudio.mobile.ui.theme.CodeFont
import com.javastudio.mobile.ui.theme.StudioAmber
import com.javastudio.mobile.ui.theme.StudioBlue
import com.javastudio.mobile.ui.theme.StudioGreen
import com.javastudio.mobile.ui.theme.StudioNightMuted
import com.javastudio.mobile.ui.theme.StudioViolet

@Composable
fun JavaCodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    fontSize: Int = 14,
    showLineNumbers: Boolean = true,
    syntaxHighlighting: Boolean = true,
    showToolbar: Boolean = true,
) {
    val textStyle = TextStyle(
        fontFamily = CodeFont,
        fontSize = fontSize.sp,
        lineHeight = (fontSize * 1.55f).sp,
        color = MaterialTheme.colorScheme.onSurface,
    )
    val transformation = if (syntaxHighlighting) {
        JavaSyntaxTransformation(
            keyword = StudioBlue,
            string = StudioGreen,
            comment = StudioNightMuted,
            number = StudioAmber,
            annotation = StudioViolet,
        )
    } else VisualTransformation.None
    val vertical = rememberScrollState()

    Column(modifier) {
        Row(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(vertical)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            if (showLineNumbers) {
                val lineCount = value.text.count { it == '\n' } + 1
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .padding(end = 8.dp),
                ) {
                    for (line in 1..lineCount) {
                        Text(
                            text = line.toString(),
                            style = textStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                textStyle = textStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                visualTransformation = transformation,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrect = false,
                    keyboardType = KeyboardType.Ascii,
                ),
            )
        }
        if (showToolbar) {
            CodeToolbar(
                onInsert = { insert ->
                    val start = value.selection.start.coerceIn(0, value.text.length)
                    val end = value.selection.end.coerceIn(0, value.text.length)
                    val newText = value.text.replaceRange(start, end, insert)
                    onValueChange(
                        TextFieldValue(
                            text = newText,
                            selection = androidx.compose.ui.text.TextRange(start + insert.length),
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun CodeToolbar(onInsert: (String) -> Unit) {
    val symbols = listOf(
        "    ", "{", "}", "(", ")", "[", "]", "<", ">", ";", "\"", "'", ".", ",",
        "=", "+", "-", "*", "/", "&", "|", "!", "?", ":", "@", "\n",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        symbols.forEach { symbol ->
            TextButton(
                onClick = { onInsert(symbol) },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    when (symbol) {
                        "    " -> "Tab"
                        "\n" -> "↵"
                        else -> symbol
                    },
                    fontFamily = CodeFont,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private class JavaSyntaxTransformation(
    private val keyword: androidx.compose.ui.graphics.Color,
    private val string: androidx.compose.ui.graphics.Color,
    private val comment: androidx.compose.ui.graphics.Color,
    private val number: androidx.compose.ui.graphics.Color,
    private val annotation: androidx.compose.ui.graphics.Color,
) : VisualTransformation {
    private val pattern = Regex(
        """//[^\n]*|/\*[\s\S]*?\*/|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|@[A-Za-z_][A-Za-z0-9_]*|\b(?:abstract|assert|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|if|implements|import|instanceof|int|interface|long|native|new|package|private|protected|public|return|short|static|strictfp|super|switch|synchronized|this|throw|throws|transient|try|void|volatile|while|var|record|sealed|permits|yield|true|false|null)\b|\b\d+(?:\.\d+)?[fFdDlL]?\b""",
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val source = text.text
        val annotated = buildAnnotatedString {
            append(source)
            val claimed = BooleanArray(source.length)
            pattern.findAll(source).forEach { match ->
                if (match.range.isEmpty()) return@forEach
                if ((match.range.first..match.range.last).any { claimed[it] }) return@forEach
                val token = match.value
                val color = when {
                    token.startsWith("//") || token.startsWith("/*") -> comment
                    token.startsWith("\"") || token.startsWith("'") -> string
                    token.startsWith("@") -> annotation
                    token.firstOrNull()?.isDigit() == true -> number
                    else -> keyword
                }
                addStyle(SpanStyle(color = color), match.range.first, match.range.last + 1)
                for (index in match.range) claimed[index] = true
            }
        }
        return TransformedText(annotated, OffsetMapping.Identity)
    }
}
