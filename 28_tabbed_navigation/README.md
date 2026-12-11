# Tabbed Navigation with Jetpack Compose

A Valorant **Agents** app. The home screen has one tab per role (**Duelist | Initiator | Controller | Sentinel**). Swipe or tap to switch roles, then tap an agent to open its detail screen. The detail screen has its own small tabs (**Abilities | Profile**).

The app shows two kinds of tabs:

| Screen | Tabs | Swipe? | Built with |
|---|---|---|---|
| `AgentsTabsScreen` | 4 role tabs | Yes | `ScrollableTabRow` + `HorizontalPager` + `PagerState` |
| `AgentDetailScreen` | Abilities / Profile | No | `TabRow` + `rememberSaveable` Int + `when` |

Read `26_navigation` first. This project uses its `NavHost`, `NavController` and `@Serializable` routes, and only explains what tabs add on top.

## Files, in reading order

| # | File | What to learn there |
|---|---|---|
| 1 | `MainActivity.kt` | The map of the whole app. |
| 2 | `ValoData.kt` | `Role` enum = the list the tabs are built from. |
| 3 | `Routes.kt` | **Tabs are not destinations.** Only 2 routes. |
| 4 | `ValoTabsApp.kt` | The NavHost. Tabs don't appear here at all. |
| 5 | `screens/AgentsTabsScreen.kt` | **Main lesson.** TabRow + Pager + PagerState, tap/swipe flow, Back handling. |
| 6 | `screens/RolePage.kt` | One page = one tab's content. State per page. |
| 7 | `screens/AgentDetailScreen.kt` | Tabs without a pager. |

## 1. What is tabbed navigation?

Tabs switch between **sibling** views of the same section. No tab is the parent of another. They are peers you move between **sideways**.

```
              ◄── sideways (tabs) ──►
   ┌──────────┬────────────┬────────────┬──────────┐
   │ DUELIST  │ INITIATOR  │ CONTROLLER │ SENTINEL │
   └────┬─────┴────────────┴────────────┴──────────┘
        │
        │ deeper (navigate)
        ▼
     AgentDetail (Jett)
```

- **Sideways** (tabs): you change *which page* is shown. Nothing is added to the back stack.
- **Deeper** (`navigate()`): you open a new screen on top. Back closes it.

Most real apps mix the two, as this one does.

### Tabs vs. other patterns

| Pattern | Use it for | Example |
|---|---|---|
| **Top tabs** | 2–6 related views *inside one section* | Agent roles, Chats/Updates/Calls |
| **Bottom navigation bar** | 3–5 *top-level sections of the whole app* | Home / Store / Career / Profile |
| **Navigation drawer** | Many destinations, or ones used less often | Settings, Help, Patch notes |
| **Hierarchical (NavHost)** | Going deeper, list → detail | Agent list → Jett |

Rule of thumb: if the views are **filters or categories of the same kind of thing**, use top tabs. If they are **different parts of the app**, use a bottom bar.

## 2. The three pieces

```kotlin
val pagerState = rememberPagerState(pageCount = { roles.size })    // the single source of truth

ScrollableTabRow(selectedTabIndex = pagerState.currentPage) {      // the tab strip
    roles.forEachIndexed { i, role ->
        Tab(
            selected = pagerState.currentPage == i,
            onClick  = { scope.launch { pagerState.animateScrollToPage(i) } },
            text     = { Text(role.name) },
        )
    }
}

HorizontalPager(state = pagerState) { page ->                       // the swipeable pages
    RolePage(roles[page])
}
```

| Piece | Job | View-system equivalent |
|---|---|---|
| `PagerState` | Knows which page is showing. | (internal to ViewPager2) |
| `TabRow` / `ScrollableTabRow` | Draws the tabs and the indicator line. | `TabLayout` |
| `HorizontalPager` | Draws the pages and handles swiping. | `ViewPager2` + `FragmentStateAdapter` |
| *(nothing)* | Keeps tabs and pages in sync. | `TabLayoutMediator` |

The last row is the key point: in Compose there is no mediator, because **both the TabRow and the Pager read the same `PagerState`**. They can't get out of sync.

## 3. The flow: tap vs. swipe

```
 (A) TAP a tab
     Tab.onClick
        └─► scope.launch { pagerState.animateScrollToPage(2) }
               ├─► HorizontalPager slides to page 2
               └─► pagerState.currentPage = 2 ─► recomposition ─► TabRow moves indicator to tab 2

 (B) SWIPE the pager
     finger drags HorizontalPager
        └─► pagerState.currentPage changes
               └─► recomposition ─► TabRow moves indicator
```

Notice that **you write code only for (A)**. Swiping already updates `PagerState`, and the TabRow already reads it.

Why `scope.launch`? `animateScrollToPage()` is a `suspend` function, because the slide animation takes time. An `onClick` lambda isn't a coroutine, so it starts one with `rememberCoroutineScope()`. Use `scrollToPage(i)` instead if you want to jump without animating.

### `currentPage` vs. `targetPage` vs. `settledPage`

| Property | Meaning | Use it for |
|---|---|---|
| `currentPage` | The page closest to the snap position *right now*. Changes during a drag. | The tab indicator (follows your finger) |
| `targetPage` | Where the pager will stop after the finger lifts or the animation ends. | Preloading the next page's data |
| `settledPage` | The page the pager last **stopped** on. Doesn't change during a scroll. | Analytics ("user viewed Sentinels"), starting a video |

## 4. Tabs are NOT back stack destinations

Look at `Routes.kt`: there are only **two** routes, `AgentsHome` and `AgentDetail`. The four role tabs all live inside `AgentsHome`.

```
 Action                          Back stack
 ─────────────────────────────── ───────────────────────────
 App opens (Duelists tab)         [AgentsHome]
 Swipe to Initiators              [AgentsHome]           ← unchanged
 Tap tab Sentinels                [AgentsHome]           ← unchanged
 Tap Sage                         [AgentsHome, AgentDetail(sage)]
 Back                             [AgentsHome]           ← still on Sentinels!
```

Two consequences:

**1. You come back to the tab you left.** `rememberPagerState` is saveable, and it belongs to the `AgentsHome` back stack entry. Opening `AgentDetail` only *hides* that entry; it doesn't destroy it. So when you go back, the pager is still on Sentinels. This also survives rotation and process death.

**2. By default, Back ignores tabs.** Pressing Back on the Controllers tab would close the app, because the back stack only holds `[AgentsHome]`. Many apps prefer "Back returns to the first tab, then exits". That's this code in `AgentsTabsScreen`:

```kotlin
BackHandler(enabled = pagerState.currentPage != 0) {
    scope.launch { pagerState.animateScrollToPage(0) }
}
```

- `enabled = false` on tab 0 → the handler steps aside, and Back goes to the NavHost as usual (app closes).
- The handler is composed inside the `AgentsHome` destination, so it only exists while that screen is shown. On `AgentDetail`, Back closes the detail screen as normal.

> ⚠️ Don't call `navigate()` on every tab switch to "get Back to work". You'd end up with `[Home, Duelist, Initiator, Duelist, Sentinel, ...]`, and Back would replay every tab the user ever touched. Users hate that.

## 5. State inside each page

The pager is **lazy**, like `LazyColumn`. Only the visible page (plus the one you're swiping towards) is composed. A page that scrolls away is **removed from composition**.

So what happens to state inside a page?

| Inside `RolePage` | After swiping away and back |
|---|---|
| `remember { mutableStateOf(...) }` | ❌ Lost. The page was removed and composed again from scratch. |
| `rememberSaveable { ... }` | ✅ Kept. The pager saves each page's saveable state. |
| `rememberLazyListState()` | ✅ Kept, because it's saveable inside. **Scroll position per tab is preserved.** |
| A `viewModel()` | ✅ Kept. It's scoped to the NavBackStackEntry, not to the page. Watch out: every page then shares **one** ViewModel instance unless you give each its own `key`. |

Try it: scroll down a little on Duelists, swipe to Sentinels, swipe back. You're still scrolled down.

**Preloading:** `HorizontalPager(beyondBoundsPageCount = 1)` keeps one extra page composed on each side. Swiping then feels smoother for heavy pages, but costs memory. (In newer Compose versions this parameter is called `beyondViewportPageCount`.)

## 6. `TabRow` vs. `ScrollableTabRow`

```
 TabRow (fixed, equal widths)        ScrollableTabRow (wraps content, scrolls)
 ┌──────────┬──────────┐             ┌─────────┬───────────┬────────────┬───
 │ABILITIES │ PROFILE  │             │ DUELIST │ INITIATOR │ CONTROLLER │ SEN…  ◄ scrolls
 └──────────┴──────────┘             └─────────┴───────────┴────────────┴───
```

| | `TabRow` | `ScrollableTabRow` |
|---|---|---|
| Tab width | Screen width ÷ number of tabs | As wide as its label |
| Too many tabs | Labels get squashed or cut | Row scrolls sideways |
| Good for | 2–3 short labels | Many or long labels (CONTROLLER, INITIATOR) |
| Extra | — | Scrolls itself to keep the selected tab visible; `edgePadding` sets the space before the first tab |

Both take the same `selectedTabIndex` and `Tab { }` children, so switching between them changes one word. (Material 3 1.3+ also has `PrimaryTabRow` and `SecondaryTabRow`, which are styled variants of the same idea.)

## 7. Tabs without a pager

`AgentDetailScreen` has tabs you can only tap. With no pager, there's no `PagerState`, so the selected index lives in a plain saveable Int:

```kotlin
var selectedTab by rememberSaveable { mutableIntStateOf(0) }

TabRow(selectedTabIndex = selectedTab) {
    tabs.forEachIndexed { i, title ->
        Tab(selected = selectedTab == i, onClick = { selectedTab = i }, text = { Text(title) })
    }
}

when (selectedTab) {
    0 -> AbilitiesTab(agent)
    1 -> ProfileTab(agent)
}
```

Use this when the sections are small, when a swipe gesture would clash with something else on the screen (a map, a carousel, a horizontal slider), or when swiping just doesn't make sense.

## 8. How the View system does it (for comparison)

If you meet tabs in an older XML project (like the `CoordinatorLayout` one), it looks like this:

```xml
<com.google.android.material.appbar.AppBarLayout ...>
    <com.google.android.material.tabs.TabLayout android:id="@+id/tabs" ... />
</com.google.android.material.appbar.AppBarLayout>

<androidx.viewpager2.widget.ViewPager2 android:id="@+id/pager"
    app:layout_behavior="@string/appbar_scrolling_view_behavior" ... />
```

```kotlin
pager.adapter = object : FragmentStateAdapter(this) {          // one Fragment per tab
    override fun getItemCount() = Role.entries.size
    override fun createFragment(position: Int) = RoleFragment.newInstance(Role.entries[position])
}
TabLayoutMediator(tabs, pager) { tab, position ->               // the "glue"
    tab.text = Role.entries[position].name
}.attach()
```

| View system | Compose |
|---|---|
| `TabLayout` | `TabRow` / `ScrollableTabRow` |
| `ViewPager2` | `HorizontalPager` |
| `FragmentStateAdapter` + one Fragment per tab | The `{ page -> }` lambda + one composable |
| `TabLayoutMediator` | Not needed: both read `PagerState` |
| `tabMode="scrollable"` | `ScrollableTabRow` |

## 9. Bigger apps: tabs with their own back stacks

In this app the tabs are simple pages. In bigger apps (usually with a **bottom bar**), each tab is a whole section with its own screens, like Home → Match → Round. Then:

- Each tab becomes a **navigation destination** (or a nested graph), and switching tabs *does* call `navigate()`.
- You use these options so each tab remembers its own stack and they don't pile up:

```kotlin
navController.navigate(tabRoute) {
    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
```

| Option | Effect |
|---|---|
| `popUpTo(start) { saveState = true }` | Clear the old tab's screens off the stack, but **save** them. |
| `launchSingleTop = true` | Tapping the current tab again doesn't open a second copy. |
| `restoreState = true` | Coming back to a tab restores the screens it had open. |

Top tabs like the role tabs here almost never need this. Keep them as pages inside one destination.

## 10. Common mistakes

| Mistake | What goes wrong | Fix |
|---|---|---|
| A separate `var selectedTab` *and* a `PagerState` | Tab and page drift apart (swipe doesn't move the tab, or the reverse) | Read the tab index from `pagerState.currentPage` |
| `rememberPagerState(pageCount = { list.size })` placed inside the pager or a page | A new state every time, so the pager resets | Create it once, at the top of the tabbed screen |
| `animateScrollToPage()` called directly in `onClick` | Doesn't compile: it's a suspend function | `scope.launch { ... }` with `rememberCoroutineScope()` |
| `navigate()` on every tab switch | Back replays every tab change | Tabs are pages, not destinations; use `BackHandler` if needed |
| `remember { }` for state inside a page | Reset every time the page is swiped away | `rememberSaveable` or a ViewModel |
| `TabRow` with 5+ long labels | Labels get cut ("CONTRO…") | `ScrollableTabRow` |
| One `viewModel()` called in every page | All pages share one instance | `viewModel(key = "role-$page")`, or one shared ViewModel on purpose |
| A horizontal slider/map inside a swipeable page | The swipe gestures fight each other | Use tabs without a pager, or `userScrollEnabled = false` |

## 11. Try it yourself

1. **Remember your tab:** go to Sentinels → open Sage → rotate the phone → press Back. You're still on Sentinels.
2. **Back goes to the first tab:** on Controllers, press Back. You land on Duelists. Press Back again and the app closes.
3. **State per page:** in `RolePage`, change `rememberLazyListState()` to `remember { LazyListState() }`. Scroll, swipe away and back: the scroll position is now lost.
4. **Change the start tab:** set `initialPage = 2` in `rememberPagerState`. The app opens on Controllers.
5. **Turn off swiping:** add `userScrollEnabled = false` to `HorizontalPager`. Now only taps switch tabs.
6. **Add a tab:** add a fifth role to the `Role` enum (and an agent for it). The tab and the page appear without any other change.
7. **Equal-width tabs:** replace `ScrollableTabRow` with `TabRow` and remove `edgePadding`. On a small phone, look at what happens to "CONTROLLER".

## Run it

Open the `28_tabbed_navigation` folder in Android Studio and press Run, or use the command line:

```bash
./gradlew installDebug
```

The package is `com.paras.tabs`, so it installs next to the other Valorant apps instead of replacing them.
