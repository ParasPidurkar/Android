package com.paras.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.paras.layouts.demos.AgentCardDemo
import com.paras.layouts.demos.BoxDemo
import com.paras.layouts.demos.ColumnDemo
import com.paras.layouts.demos.LazyListDemo
import com.paras.layouts.demos.ModifierDemo
import com.paras.layouts.demos.RowDemo
import com.paras.layouts.demos.ViewsTab
import com.paras.layouts.demos.WeightDemo

// One tab per lesson. Read them left to right: each one builds on the one before.
private val tabs = listOf("Column", "Row", "Box", "Modifier", "Weight", "Lists", "Agent card", "XML Views")

/**
 * The whole screen is itself a layout:
 *
 *   Column                      <- stacks its children top to bottom
 *   ├── ScrollableTabRow        <- takes the height it needs
 *   └── Box(weight = 1f)        <- takes ALL the height that's left, shows the chosen demo
 */
@Composable
fun LayoutApp() {
    // rememberSaveable: the chosen tab survives a screen rotation
    var selected by rememberSaveable { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding() // keep clear of the status bar, nav bar and camera cut-out
    ) {
        ScrollableTabRow(selectedTabIndex = selected) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selected == index,
                    onClick = { selected = index },
                    text = { Text(title) },
                )
            }
        }

        Box(Modifier.weight(1f)) {
            when (selected) {
                0 -> ColumnDemo()
                1 -> RowDemo()
                2 -> BoxDemo()
                3 -> ModifierDemo()
                4 -> WeightDemo()
                5 -> LazyListDemo()
                6 -> AgentCardDemo()
                else -> ViewsTab()
            }
        }
    }
}
