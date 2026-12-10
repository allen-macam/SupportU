package com.example.supportu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MarkdownPurple = Color(0xFFB784ED)
private val numberedLine = Regex("""^(\d+)[.)]\s+(.*)$""")

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        text.lines().forEach { rawLine ->
            val line = rawLine.trim()
            val indent = if (rawLine.takeWhile { it == ' ' }.length >= 2) 16.dp else 0.dp
            val numbered = numberedLine.matchEntire(line)

            when {
                line.isEmpty() -> Spacer(Modifier.height(2.dp))

                line.startsWith("#") -> Text(
                    line.trimStart('#').trim().replace("**", ""),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )

                line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ") -> Row(
                    modifier = Modifier.padding(start = indent)
                ) {
                    Text("•", color = MarkdownPurple, fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        inlineMarkdown(line.drop(2)),
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                numbered != null -> Row(
                    modifier = Modifier.padding(start = indent)
                ) {
                    Text(
                        numbered.groupValues[1] + ".",
                        color = MarkdownPurple,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        inlineMarkdown(numbered.groupValues[2]),
                        color = Color.White,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                else -> Text(
                    inlineMarkdown(line),
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

private fun inlineMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    text.replace("`", "").split("**").forEachIndexed { index, part ->
        if (index % 2 == 1) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(part) }
        } else {
            append(part)
        }
    }
}