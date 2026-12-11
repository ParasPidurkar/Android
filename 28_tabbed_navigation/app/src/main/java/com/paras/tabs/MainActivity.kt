package com.paras.tabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.paras.tabs.ui.theme.ValoTheme

/**
 * The only Activity. It does nothing except show ValoTabsApp().
 *
 * FLOW OF THE WHOLE APP (start here, then follow the files in this order):
 *
 *   MainActivity
 *     └─ ValoTabsApp            NavHost with 2 destinations: AgentsHome, AgentDetail
 *          ├─ AgentsTabsScreen  TabRow + HorizontalPager  -> the 4 role tabs (swipeable)
 *          │    └─ RolePage     what ONE tab's page shows (a list of agents)
 *          └─ AgentDetailScreen TabRow WITHOUT a pager     -> Abilities / Profile (tap only)
 *
 * Note: there is no ViewPager, no Fragment and no TabLayout here.
 * In Compose, TabRow replaces TabLayout and HorizontalPager replaces ViewPager2.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ValoTheme {
                ValoTabsApp()
            }
        }
    }
}
