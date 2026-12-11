package com.paras.tabs.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.tabs.Agent
import com.paras.tabs.Role
import com.paras.tabs.ValoData

/**
 * ONE PAGE of the pager = the content of ONE tab.
 *
 * Notice what this page does NOT know:
 *   - that it's inside a pager,
 *   - which tab is selected,
 *   - anything about navigation.
 * It only gets a Role and reports clicks. The same composable is reused for all 4 tabs,
 * just with a different role. That's why one RolePage function is enough for 4 tabs.
 *
 * PER-PAGE STATE
 * Each page has its OWN scroll position (its own LazyListState).
 * Scroll down on Duelists, swipe to Sentinels, swipe back: Duelists is still scrolled.
 * Why? rememberLazyListState() uses rememberSaveable inside, and the pager SAVES the
 * saveable state of a page when that page leaves the screen, then gives it back when the
 * page returns. (Plain remember { } values would be LOST when a page scrolls away,
 * because the page is removed from composition.)
 *
 * Rule of thumb for state inside a page:
 *   remember { }         -> lost when you swipe the page away
 *   rememberSaveable { } -> kept per page, also after rotation
 *   ViewModel            -> for real data loading, shared or per-tab
 */
@Composable
fun RolePage(role: Role, onAgentClick: (Agent) -> Unit) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        item {
            Text(
                role.title.uppercase(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
            )
            Text(role.tagline, color = MaterialTheme.colorScheme.secondary)
            Lesson("Swipe left/right or tap a tab. The tab and the page always move together.")
        }
        items(ValoData.agentsFor(role), key = { it.id }) { agent ->
            ValoRow(
                title = agent.name,
                subtitle = "${agent.origin} · Ult: ${agent.abilities.last().name}",
                // Tapping an agent is real navigation (DEEPER), not a tab switch.
                onClick = { onAgentClick(agent) },
            )
        }
    }
}
