package com.paras.tabs.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.tabs.Agent

/**
 * SECOND KIND OF TABS: tabs WITHOUT a pager (tap only, no swipe).
 *
 * Not every tab bar needs swiping. For a couple of small sections inside one screen,
 * a TabRow + one Int + a `when` is enough:
 *
 *   tap tab ──► selectedTab = index ──► recomposition ──► `when (selectedTab)` shows other content
 *
 * Here there IS a "var selectedTab", because there is no PagerState to hold it.
 * It's still a single source of truth: the TabRow reads it and the `when` reads it.
 *
 * Compare with AgentsTabsScreen:
 *
 *                     | AgentsTabsScreen          | AgentDetailScreen
 *   ------------------+---------------------------+-------------------------------
 *   Source of truth   | PagerState                | rememberSaveable Int
 *   Swipe?            | yes (HorizontalPager)     | no
 *   Change tab        | animateScrollToPage(i)    | selectedTab = i
 *   Content           | HorizontalPager { page -> | when (selectedTab) { ... }
 */
private val DETAIL_TABS = listOf("ABILITIES", "PROFILE")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentDetailScreen(agent: Agent, onBack: () -> Unit) {
    // rememberSaveable (not remember): the selected tab survives rotation.
    // It belongs to THIS AgentDetail entry. Open another agent and it starts at ABILITIES again,
    // because that's a new entry on the back stack with its own fresh state.
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(agent.name.uppercase(), fontWeight = FontWeight.Black, letterSpacing = 3.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                DETAIL_TABS.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        // No coroutine, no animation call: just change the Int.
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = FontWeight.Bold) },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                // Only the selected tab's content is in the composition.
                // The other one is removed, so any plain remember { } inside it is reset.
                when (selectedTab) {
                    0 -> AbilitiesTab(agent)
                    1 -> ProfileTab(agent)
                }
                Lesson("These tabs have no pager: tap only. Back closes the whole screen, not the tab.")
            }
        }
    }
}

@Composable
private fun AbilitiesTab(agent: Agent) {
    agent.abilities.forEach { ability ->
        InfoRow(
            label = ability.key,
            value = ability.name,
            highlight = ability.key == "X", // the ultimate
        )
    }
}

@Composable
private fun ProfileTab(agent: Agent) {
    InfoRow("ROLE", agent.role.title)
    InfoRow("ORIGIN", agent.origin)
    InfoRow("ULTIMATE", agent.abilities.last().name, highlight = true)
    Text(agent.role.tagline, color = MaterialTheme.colorScheme.secondary)
}
