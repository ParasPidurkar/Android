package com.paras.tabs

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.paras.tabs.screens.AgentDetailScreen
import com.paras.tabs.screens.AgentsTabsScreen

/**
 * The NavHost. It is deliberately SMALL: the tabs don't appear here at all.
 *
 * Why? Because tabs are not screens of the NavHost. They are pages INSIDE one screen
 * (AgentsHome). Look at what is missing: there is no composable<Duelists>,
 * no composable<Initiators>... Only 2 destinations for the whole app.
 *
 *   ┌──────────────── AgentsHome (1 destination) ───────────────┐
 *   │  [DUELISTS] [INITIATORS] [CONTROLLERS] [SENTINELS]   <- TabRow
 *   │  ┌──────────┬──────────┬──────────┬──────────┐
 *   │  │  page 0  │  page 1  │  page 2  │  page 3  │      <- HorizontalPager
 *   │  └──────────┴──────────┴──────────┴──────────┘
 *   └──────────────────────────┬────────────────────────────────┘
 *                              │ tap an agent: navigate(AgentDetail(id))
 *                              ▼
 *   ┌──────────────── AgentDetail (1 destination) ──────────────┐
 *   │  [ABILITIES] [PROFILE]                                <- TabRow, no pager
 *   └────────────────────────────────────────────────────────────┘
 */
@Composable
fun ValoTabsApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AgentsHome) {

        // ====================================================================================
        // AGENTS HOME: the tabbed screen.
        // ====================================================================================
        // Everything about tabs (which tab is selected, swiping, scroll position of each page)
        // is kept INSIDE this destination. When you go to AgentDetail and come back, this
        // entry was only hidden, not destroyed, so you return to the SAME tab you left.
        composable<AgentsHome> {
            AgentsTabsScreen(
                // Event goes UP: "the user tapped this agent". The NavHost decides what to do.
                onAgentClick = { agent -> navController.navigate(AgentDetail(agent.id)) },
            )
        }

        // ====================================================================================
        // AGENT DETAIL: a normal "deeper" screen that happens to have its own small tabs.
        // ====================================================================================
        composable<AgentDetail> { entry ->
            val route = entry.toRoute<AgentDetail>()
            AgentDetailScreen(
                agent = ValoData.agent(route.agentId),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
