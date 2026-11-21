package com.paras.layouts.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.layouts.ui.theme.ValoTheme

/*
 * MODIFIER
 *
 * A Modifier changes how ONE element is sized, placed, drawn or touched.
 * You chain them: Modifier.padding(8.dp).background(Red).size(40.dp)
 *
 * The chain is applied in order, from left to right, like layers of an onion:
 * each modifier wraps everything that comes after it.
 * So padding-then-background and background-then-padding look different. See the first example.
 *
 * XML attribute          Compose
 * ---------------------  -------------------------------------------
 * layout_width="wrap"    nothing (wrapping is the default)
 * layout_width="match"   Modifier.fillMaxWidth()
 * layout_width="120dp"   Modifier.width(120.dp)
 * padding                Modifier.padding()  AFTER background/border
 * layout_margin          Modifier.padding()  BEFORE background/border (there is no margin)
 * background             Modifier.background()
 */

@Composable
fun ModifierDemo() = DemoPage {
    Example(
        "Order matters: padding → background",
        "Padding first leaves an empty ring, THEN paints. That outer padding works like a margin.",
    ) {
        Text("Margin", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp).background(Red))
    }

    Example(
        "Order matters: background → padding",
        "Paint first, then pad. The colour now fills the padding too. That's normal padding.",
    ) {
        Text("Padding", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.background(Red).padding(16.dp))
    }

    Example("Sizes", "No size = wrap the content. Or set an exact size, or fill some of the parent.") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile("wrap content (default)", Sand)
            Tile("width(200.dp)", Teal, Modifier.width(200.dp))
            Tile("fillMaxWidth(0.5f)", Gold, Modifier.fillMaxWidth(0.5f))
            Tile("fillMaxWidth()", Red, Modifier.fillMaxWidth())
        }
    }

    Example("border + clip", "clip cuts the drawing to a shape. border draws an outline in a shape.") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("border", Sand, Modifier.border(3.dp, Red, RoundedCornerShape(6.dp)).padding(3.dp))
            Tile("clip", Gold, Modifier.clip(RoundedCornerShape(50)))
        }
    }
}

/*
 * WEIGHT
 *
 * Modifier.weight() only exists inside a Row or a Column (it's a RowScope / ColumnScope function).
 * The Row first measures the children WITHOUT weight. Whatever space is left is split
 * between the weighted children, in proportion to their weights.
 *
 * Same idea as XML android:layout_weight with layout_width="0dp".
 */

@Composable
fun WeightDemo() = DemoPage {
    Example("Equal weights", "weight(1f) on each: three equal columns, no matter how wide the screen is.") {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile("1", Red, Modifier.weight(1f))
            Tile("1", Teal, Modifier.weight(1f))
            Tile("1", Gold, Modifier.weight(1f))
        }
    }

    Example("Different weights", "1 : 2 : 1, so the middle one gets half of the width.") {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile("1", Red, Modifier.weight(1f))
            Tile("2", Teal, Modifier.weight(2f))
            Tile("1", Gold, Modifier.weight(1f))
        }
    }

    Example(
        "Mix fixed and weighted",
        "The fixed children take their size first, the weighted one fills what's left.",
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile("Icon", Gold, Modifier.size(48.dp))
            Tile("Takes the rest", Teal, Modifier.weight(1f).height(48.dp))
            Tile("48", Red, Modifier.size(48.dp))
        }
    }

    Example(
        "Spacer(Modifier.weight(1f))",
        "An empty weighted Spacer eats the spare space and pushes the next child to the far end.",
    ) {
        Row(Modifier.fillMaxWidth()) {
            Tile("Score 13", Sand)
            Spacer(Modifier.weight(1f))
            Tile("Settings", Red)
        }
    }

    Example("Weight in a Column (height 200.dp)", "Same thing on the vertical axis.") {
        Column(Modifier.height(200.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile("Header (fixed)", Sand, Modifier.fillMaxWidth())
            Tile("Content, weight(1f)", Teal, Modifier.fillMaxWidth().weight(1f))
            Tile("Footer (fixed)", Sand, Modifier.fillMaxWidth())
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1923, heightDp = 800)
@Composable
private fun ModifierDemoPreview() = ValoTheme { ModifierDemo() }

@Preview(showBackground = true, backgroundColor = 0xFF0F1923, heightDp = 900)
@Composable
private fun WeightDemoPreview() = ValoTheme { WeightDemo() }
