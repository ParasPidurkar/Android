package com.paras.layouts.demos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.layouts.ui.theme.ValoTheme

data class Agent(val name: String, val role: String, val color: Color, val kills: Int, val deaths: Int, val assists: Int)

val agents = listOf(
    Agent("Jett", "Duelist", Red, 24, 12, 3),
    Agent("Sova", "Initiator", Teal, 15, 14, 11),
    Agent("Sage", "Sentinel", Gold, 9, 10, 17),
    Agent("Omen", "Controller", Sand, 13, 13, 8),
    Agent("Reyna", "Duelist", Red, 21, 15, 2),
    Agent("Killjoy", "Sentinel", Gold, 12, 11, 6),
    Agent("Breach", "Initiator", Teal, 10, 16, 14),
    Agent("Viper", "Controller", Sand, 16, 9, 7),
    Agent("Phoenix", "Duelist", Red, 18, 17, 4),
    Agent("Cypher", "Sentinel", Gold, 11, 12, 9),
    Agent("Skye", "Initiator", Teal, 14, 13, 12),
    Agent("Brimstone", "Controller", Sand, 8, 11, 10),
)

val maps = listOf("Ascent", "Bind", "Haven", "Split", "Icebox", "Breeze", "Fracture", "Pearl", "Lotus", "Sunset")

/*
 * LAZY LISTS
 *
 * Column + verticalScroll creates EVERY child up front. Fine for 10 items, slow for 1000.
 * LazyColumn / LazyRow only create the items you can see, and reuse them while you scroll.
 * (XML: RecyclerView, but with no Adapter and no ViewHolder.)
 *
 * Inside the lazy list you don't write children directly, you describe them:
 *   item { ... }               one item
 *   items(list) { thing -> }   one item per element of the list
 *
 * Don't put a LazyColumn inside a Column that has verticalScroll: both want to scroll
 * the same way, and the app crashes. That's why this demo doesn't use DemoPage.
 */
@Composable
fun LazyListDemo() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),           // padding around the whole list, scrolls with it
        verticalArrangement = Arrangement.spacedBy(8.dp), // gap between items
    ) {
        item {
            Text("Maps (LazyRow, scroll sideways)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        item {
            // A LazyRow inside a LazyColumn is fine: they scroll in different directions.
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(maps) { map -> Tile(map, Sand) }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("Agents (LazyColumn, scroll down)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        // key = a stable id per item, so Compose can keep track of rows when the list changes
        items(agents, key = { it.name }) { agent ->
            AgentCard(agent)
        }
    }
}

/*
 * PUTTING IT TOGETHER: a real card built only from Row, Column, Box and Modifiers.
 *
 *   Column (card: background, rounded, padding)
 *   ├── Row (verticalAlignment = Center)
 *   │   ├── Box (circle avatar, letter in the Center)
 *   │   ├── Column (weight 1f: takes all spare width)
 *   │   │   ├── Text name
 *   │   │   └── Text role
 *   │   └── Text "K / D"            <- pushed to the right by the weighted Column
 *   └── Row (3 stats, each weight 1f = equal thirds)
 *       ├── Stat  Kills
 *       ├── Stat  Deaths
 *       └── Stat  Assists
 */
@Composable
fun AgentCard(agent: Agent, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).background(agent.color, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(agent.name.take(1), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    agent.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis, // long name on a small phone: "Brimst…" instead of pushing K/D off screen
                )
                Text(agent.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            val kd = agent.kills.toFloat() / agent.deaths
            Text(
                "K/D %.2f".format(kd),
                color = if (kd >= 1f) Teal else Red,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat("Kills", agent.kills, Modifier.weight(1f))
            Stat("Deaths", agent.deaths, Modifier.weight(1f))
            Stat("Assists", agent.assists, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Stat(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("$value", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AgentCardDemo() = DemoPage {
    Example(
        "Everything combined",
        "Row + Column + Box + weight + Spacer + Modifiers. The layout tree is drawn in the comment above AgentCard().",
    ) {
        AgentCard(agents.first())
    }
    Example("Same card, different data", "The layout adapts: the name column shrinks, K/D stays on the right.") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AgentCard(agents[2])
            AgentCard(agents[11])
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F1923)
@Composable
private fun AgentCardPreview() = ValoTheme { Box(Modifier.padding(16.dp)) { AgentCard(agents.first()) } }

@Preview(showBackground = true, backgroundColor = 0xFF0F1923, heightDp = 700)
@Composable
private fun LazyListDemoPreview() = ValoTheme { LazyListDemo() }
