package com.paras.tabs

import kotlinx.serialization.Serializable

/**
 * ROUTES: only TWO screens in the NavHost, even though the app shows 4 role tabs.
 *
 * This is the most important idea of this project:
 *
 *   TABS are NOT destinations.
 *   The 4 role tabs (Duelists, Initiators, ...) all live INSIDE ONE destination: AgentsHome.
 *   Switching tabs does NOT call navigate(). It only changes which PAGE is shown.
 *   So switching tabs never adds anything to the back stack.
 *
 *   Back stack while you swipe between tabs:      [AgentsHome]      (never changes)
 *   Back stack after you tap an agent:            [AgentsHome, AgentDetail]
 *
 * Tabs move you SIDEWAYS (between siblings).
 * navigate() moves you DEEPER (from a list to a detail).
 * 26_navigation was about "deeper". This project is about "sideways", and how the two mix.
 */

/** The screen that holds the TabRow and the 4 role pages. */
@Serializable
object AgentsHome

/** One agent. It has its own small tabs (Abilities / Profile) that are not swipeable. */
@Serializable
data class AgentDetail(val agentId: String)
