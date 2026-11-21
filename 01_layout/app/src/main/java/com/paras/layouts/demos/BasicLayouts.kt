package com.paras.layouts.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.layouts.ui.theme.ValoTheme

/*
 * THE THREE BASIC LAYOUTS
 *
 *   Column = children top to bottom      (XML: LinearLayout orientation="vertical")
 *   Row    = children left to right      (XML: LinearLayout orientation="horizontal")
 *   Box    = children on top of each other (XML: FrameLayout)
 *
 * Almost every screen is just these three, nested inside each other.
 *
 * Two words to learn, and they are NOT the same thing:
 *   Arrangement = how children are spread along the MAIN axis
 *                 (Column: vertically, Row: horizontally)
 *   Alignment   = where children sit on the CROSS axis
 *                 (Column: left/center/right, Row: top/center/bottom)
 */

// ---------------------------------------------------------------- Column

@Composable
fun ColumnDemo() = DemoPage {
    Example("Plain Column", "Children go top to bottom. By default they hug the top-left (start) edge.") {
        Column {
            Tile("Jett", Red)
            Tile("Sova", Teal)
            Tile("Sage", Gold)
        }
    }

    Example(
        "horizontalAlignment = CenterHorizontally",
        "Alignment works on the cross axis. For a Column that's left / center / right.",
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Tile("Jett", Red)
            Tile("Sova", Teal)
            Tile("Sage", Gold)
        }
    }

    Example(
        "verticalArrangement = spacedBy(8.dp)",
        "Arrangement works on the main axis. spacedBy puts a fixed gap between children.",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("Jett", Red)
            Tile("Sova", Teal)
            Tile("Sage", Gold)
        }
    }

    Example(
        "verticalArrangement = SpaceBetween (height 180.dp)",
        "Arrangement only matters when the Column is taller than its children. Here there's spare space to share out.",
    ) {
        Column(Modifier.height(180.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Tile("Top", Red)
            Tile("Middle", Teal)
            Tile("Bottom", Gold)
        }
    }
}

// ---------------------------------------------------------------- Row

@Composable
fun RowDemo() = DemoPage {
    Example("Plain Row", "Children go left to right, packed at the start.") {
        Row {
            Tile("Ascent", Red)
            Tile("Bind", Teal)
            Tile("Haven", Gold)
        }
    }

    Example(
        "horizontalArrangement = SpaceEvenly",
        "Main axis of a Row is horizontal. The Row is full width, and the spare space is shared equally.",
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Tile("Ascent", Red)
            Tile("Bind", Teal)
            Tile("Haven", Gold)
        }
    }

    Example(
        "Arrangement.End",
        "Pushes everything to the end (right side in left-to-right languages).",
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Tile("Cancel", Sand)
            Tile("Lock in", Red)
        }
    }

    Example(
        "verticalAlignment = CenterVertically",
        "Cross axis of a Row is vertical. Children of different heights get lined up on their centres.",
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Tile("Short", Red)
            Tile("Tall", Teal, Modifier.height(80.dp))
            Tile("Medium", Gold, Modifier.height(50.dp))
        }
    }
}

// ---------------------------------------------------------------- Box

@Composable
fun BoxDemo() = DemoPage {
    Example("Plain Box", "Children are drawn on top of each other. The LAST child is on top.") {
        Box {
            Tile("Bottom layer, quite wide", Teal, Modifier.size(width = 220.dp, height = 90.dp))
            Tile("Top", Red)
        }
    }

    Example(
        "Modifier.align() on each child",
        "Inside a Box, every child can pick its own spot: 9 positions, TopStart to BottomEnd.",
    ) {
        Box(Modifier.fillMaxWidth().height(160.dp)) {
            Tile("TopStart", Red, Modifier.align(Alignment.TopStart))
            Tile("TopEnd", Teal, Modifier.align(Alignment.TopEnd))
            Tile("Center", Gold, Modifier.align(Alignment.Center))
            Tile("BottomStart", Teal, Modifier.align(Alignment.BottomStart))
            Tile("BottomEnd", Red, Modifier.align(Alignment.BottomEnd))
        }
    }

    Example(
        "contentAlignment = Center",
        "Sets the default spot for ALL children that don't call align() themselves.",
    ) {
        Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Tile("Spike planted", Red)
        }
    }

    Example("Real use: a badge on an avatar", "The most common reason to use a Box: put one thing over a corner of another.") {
        Box {
            Box(
                Modifier.size(64.dp).background(Teal, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("S", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp) // nudge it half outside the circle
                    .size(22.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("3", color = Sand, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// @Preview lets you see a layout in Android Studio (Split view) without running the app.
@Preview(showBackground = true, backgroundColor = 0xFF0F1923, heightDp = 900)
@Composable
private fun ColumnDemoPreview() = ValoTheme { ColumnDemo() }

@Preview(showBackground = true, backgroundColor = 0xFF0F1923, heightDp = 700)
@Composable
private fun RowDemoPreview() = ValoTheme { RowDemo() }

@Preview(showBackground = true, backgroundColor = 0xFF0F1923, heightDp = 800)
@Composable
private fun BoxDemoPreview() = ValoTheme { BoxDemo() }
