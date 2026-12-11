package com.paras.tabs.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.tabs.Agent
import com.paras.tabs.Role
import kotlinx.coroutines.launch

/**
 * THE MAIN LESSON: swipeable tabs = TabRow + HorizontalPager + ONE PagerState.
 *
 *   (Scrollable)TabRow = the strip of tab buttons at the top (Compose version of TabLayout).
 *   HorizontalPager    = the pages you can swipe left/right (Compose version of ViewPager2).
 *   PagerState         = the ONE value both of them read: "which page is showing?".
 *
 * The two directions of the flow:
 *
 *   (A) User TAPS a tab
 *         Tab.onClick ──► pagerState.animateScrollToPage(i)
 *                           │
 *                           ├──► HorizontalPager slides to page i
 *                           └──► pagerState.currentPage becomes i ──► TabRow moves its indicator
 *
 *   (B) User SWIPES the pager
 *         HorizontalPager ──► pagerState.currentPage changes
 *                               │
 *                               └──► TabRow reads it ──► indicator moves to the new tab
 *
 * In both cases PagerState is the single source of truth. Never keep a second
 * "var selectedTab" next to it: two values that must always agree WILL drift apart.
 * (The old View way needed TabLayoutMediator to glue TabLayout and ViewPager2 together.
 *  In Compose there's nothing to glue: both just read the same PagerState.)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AgentsTabsScreen(onAgentClick: (Agent) -> Unit) {
    // The list the tabs are built from. Tab i shows roles[i], page i shows roles[i].
    val roles = Role.entries

    // ----------------------------------------------------------------------------------------
    // 1. THE PAGER STATE: "which page is showing?"
    // ----------------------------------------------------------------------------------------
    // initialPage = which tab is selected the first time the screen opens.
    // pageCount   = a LAMBDA, so the pager can ask again if the list size changes.
    //
    // rememberPagerState is SAVEABLE: the current page survives
    //   - rotation,
    //   - going to AgentDetail and pressing Back (this NavBackStackEntry keeps its state),
    //   - the app being killed in the background and restored.
    // Try it: go to the Sentinels tab, open Sage, rotate, press Back. You're still on Sentinels.
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { roles.size })

    // animateScrollToPage() is a suspend function (the slide animation takes time),
    // so a tap handler needs a coroutine scope to launch it in.
    val scope = rememberCoroutineScope()

    // ----------------------------------------------------------------------------------------
    // 2. BACK BUTTON BEHAVIOUR FOR TABS
    // ----------------------------------------------------------------------------------------
    // Switching tabs does NOT add to the back stack (see Routes.kt). So by default,
    // pressing Back on the Controllers tab would close the app straight away.
    //
    // A common pattern (YouTube, Instagram...): Back first returns to the FIRST tab,
    // and only a Back on the first tab leaves the screen.
    //
    // enabled = only when we are NOT on tab 0. When it's disabled, Back goes to the NavHost
    // as usual (here: the app closes, because AgentsHome is the start destination).
    //
    // This BackHandler is composed INSIDE the AgentsHome destination, so it only exists while
    // this screen is shown. On AgentDetail, Back is handled by the NavHost as normal.
    BackHandler(enabled = pagerState.currentPage != 0) {
        scope.launch { pagerState.animateScrollToPage(0) }
    }

    Scaffold(
        topBar = {
            // The TabRow sits UNDER the app bar, inside the topBar slot. So it stays fixed at
            // the top while only the page content below it changes.
            Column {
                CenterAlignedTopAppBar(
                    title = { Text("AGENTS", fontWeight = FontWeight.Black, letterSpacing = 3.sp) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.primary,
                    ),
                )

                // ----------------------------------------------------------------------------
                // 3. THE TAB ROW
                // ----------------------------------------------------------------------------
                // selectedTabIndex = which tab is highlighted and where the indicator line sits.
                // We READ it from pagerState, we never store it separately.
                //
                // currentPage vs targetPage:
                //   currentPage = the page that fills most of the screen RIGHT NOW.
                //   targetPage  = the page the pager is settling on after the finger lifts.
                // currentPage makes the indicator follow your finger while you drag.
                //
                // Why ScrollableTabRow and not TabRow?
                //   TabRow           -> every tab gets an EQUAL share of the width, no scrolling.
                //                       Great for 2-3 short labels (AgentDetail uses it).
                //   ScrollableTabRow -> each tab is as wide as its label and the row scrolls
                //                       sideways if they don't fit. "CONTROLLER" and "INITIATOR"
                //                       are long, so with a plain TabRow on a small phone they
                //                       would be cut to "CONTRO...".
                // It also scrolls itself to keep the selected tab visible when you swipe.
                // Both take the same selectedTabIndex + Tab children, so switching is one word.
                ScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage,
                    edgePadding = 8.dp, // space before the first tab (default is 52.dp)
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    roles.forEachIndexed { index, role ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            // (A) TAP: ask the pager to slide to this page.
                            // We don't set any "selected" variable. The pager moves,
                            // currentPage changes, and the TabRow updates by itself.
                            onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                            text = {
                                Text(
                                    role.name,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->

        // ------------------------------------------------------------------------------------
        // 4. THE PAGER: the swipeable pages
        // ------------------------------------------------------------------------------------
        // The { page -> } lambda is called with a page NUMBER (0, 1, 2, 3) and must draw it.
        //
        // Pages are LAZY, like LazyColumn items: only the visible page (and the one you're
        // swiping towards) is composed. The other pages don't exist until you go to them.
        // beyondBoundsPageCount = 1 would keep 1 extra page on each side ready (pre-composed).
        // The default 0 is fine for light pages like these lists.
        //
        // (B) SWIPE: nothing to write here! Swiping changes pagerState.currentPage,
        // and the TabRow above already reads that.
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) { page ->
            // page number -> role -> the page content. Same index as the tab.
            RolePage(role = roles[page], onAgentClick = onAgentClick)
        }
    }
}
