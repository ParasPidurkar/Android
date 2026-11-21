package com.paras.layouts.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Colours for the demo tiles, so you can tell children apart
val Red = Color(0xFFFF4655)
val Teal = Color(0xFF4CD6B0)
val Gold = Color(0xFFF5C451)
val Sand = Color(0xFFECE8E1)
val Ink = Color(0xFF0F1923)

/**
 * A small coloured box with a label. Used as a "child" in every demo.
 *
 * Note the `modifier: Modifier = Modifier` parameter. Every reusable composable should
 * take one and apply it FIRST, so the caller can size and place it (weight, align, ...).
 */
@Composable
fun Tile(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * One example inside a demo: a title, a one-line explanation, then the example
 * drawn inside a thin frame. The frame shows the PARENT's bounds, so you can see
 * how much space the children take and where they get placed.
 */
@Composable
fun Example(title: String, note: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            content()
        }
    }
}

/** A demo page: a vertically scrolling Column with some padding. */
@Composable
fun DemoPage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // the page is taller than the screen, so let it scroll
            .padding(16.dp),
        content = content,
    )
}
