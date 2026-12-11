# 08 · CoordinatorLayout in Android (XML)

`CoordinatorLayout` is a **FrameLayout whose children can react to each other**. On its own it stacks children exactly like a FrameLayout (`layout_gravity` works the same). What it adds is **Behaviors**: rules attached to a child that say *"when that view scrolls or moves, do this"*.

It's the outer frame of many Material screens: a header that collapses as you scroll, a floating button that moves out of a Snackbar's way, a panel you drag up from the bottom.

This project is XML Views only (no Compose). Unlike the other projects, the **whole screen is the demo**: open the app and scroll. The cards in the content are numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | The CoordinatorLayout and its 5 children, with a tree diagram at the top |
| `app/src/main/java/com/paras/coordinatorlayout/MainActivity.kt` | Collapse listener, switching scroll flags, Snackbar, driving the bottom sheet |
| `app/src/main/res/values/themes.xml` | The Material theme these widgets need |
| `app/build.gradle.kts` | Adds `com.google.android.material:material` |

## Setup

CoordinatorLayout and the widgets that work with it come from the **Material Components** library:

```kotlin
implementation("com.google.android.material:material:1.12.0")
```

Two things change compared to projects 01–07:

1. **The theme must be a Material theme** (`Theme.Material3.…` or `Theme.MaterialComponents.…`). With the old `@android:style/Theme.Material`, AppBarLayout and FloatingActionButton crash when the layout is inflated. See `themes.xml`; the manifest points to `@style/Theme.Valo`.
2. **The activity is an `AppCompatActivity`**, because Material Components are built on AppCompat.

Bonus side effect: with a Material theme, every `<Button>` automatically becomes a `MaterialButton`, coloured with `backgroundTint` instead of `background`.

---

## The screen

```
CoordinatorLayout
├── AppBarLayout                         1. header: reacts to the content's scrolling
│   └── CollapsingToolbarLayout             240dp → toolbar height
│       ├── ImageView       parallax
│       ├── View            dark gradient so the title is readable
│       └── MaterialToolbar pin
├── NestedScrollView                     2. content: layout_behavior = appbar_scrolling_view_behavior
├── FloatingActionButton (mini, star)    4. anchored to the header's bottom edge
├── FloatingActionButton (+)             5. bottom|end, moves up for Snackbars
└── LinearLayout (bottom sheet)          6. BottomSheetBehavior, starts hidden
```

## 1. What CoordinatorLayout does

- Lays out children like a FrameLayout: stacked, positioned with `layout_gravity`, later children on top.
- Lets a child have a **Behavior** (`CoordinatorLayout.Behavior`). A Behavior can watch other children (dependencies), react to **nested scrolling** from a scrolling child, and handle touches.
- Behaviors only work on **direct children** of the CoordinatorLayout.

## 2. The collapsing header

Three pieces work together:

**The scrolling content** reports its scrolling:

```xml
<androidx.core.widget.NestedScrollView
    app:layout_behavior="@string/appbar_scrolling_view_behavior">
```

That behavior places the content **below** the AppBarLayout and keeps it there as the header shrinks. It must be a `NestedScrollView` or `RecyclerView`: a plain `ScrollView` doesn't report nested scrolling, so the header would never move (see `07_scrollview`).

**The AppBarLayout** receives that scrolling and moves its children according to their `layout_scrollFlags`.

**The CollapsingToolbarLayout** shrinks from its full height (240dp) down to its pinned toolbar, and its children choose how they move with `app:layout_collapseMode`:

| collapseMode | Effect |
|---|---|
| `parallax` | Moves slower than the scroll (`layout_collapseParallaxMultiplier`, 0–1), for a depth effect |
| `pin` | Stays fixed at the top; used for the toolbar |
| (none) | Scrolls normally with the header |

`app:contentScrim` fades in a solid colour as it collapses, and `app:title` animates from a big title over the image into the toolbar.

To know how far it has collapsed (the toolbar's subtitle in the app):

```kotlin
appBar.addOnOffsetChangedListener { appBar, verticalOffset ->
    // verticalOffset: 0 = fully open, -totalScrollRange = fully collapsed
}
```

`appBar.setExpanded(true, true)` opens it from code (with animation).

## 3. Scroll flags

`app:layout_scrollFlags` on the AppBarLayout's child picks the effect. Card 3's button cycles through these:

| Flags | Feels like |
|---|---|
| `scroll\|exitUntilCollapsed` | Collapses to the toolbar and stops there. Re-opens only at the very top |
| `scroll\|exitUntilCollapsed\|snap` | Same, but snaps fully open or fully closed when you let go |
| `scroll\|enterAlways\|enterAlwaysCollapsed` | Leaves completely; any upward scroll brings the toolbar back; the full image returns only at the top |
| `scroll` | The whole header scrolls away like normal content |
| (none) | Header never moves |

`scroll` must be part of every combination: without it, the other flags do nothing.

In code they're LayoutParams (read by the parent AppBarLayout), the same idea as `layout_gravity` in 03 and `layout_weight` in 04:

```kotlin
val params = collapsingToolbar.layoutParams as AppBarLayout.LayoutParams
params.scrollFlags = AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL or
        AppBarLayout.LayoutParams.SCROLL_FLAG_SNAP
collapsingToolbar.layoutParams = params
```

For a **simple toolbar that hides when you scroll down** (no image), put a `MaterialToolbar` directly in the AppBarLayout with `scroll|enterAlways`.

## 4. Anchored FAB

```xml
<com.google.android.material.floatingactionbutton.FloatingActionButton
    app:layout_anchor="@id/app_bar"
    app:layout_anchorGravity="bottom|end" />
```

`layout_anchor` attaches a child to **another view** instead of the parent. `layout_anchorGravity` picks the spot on that view. The view is centred on that point, so the star button sits half over the header's bottom edge and moves with it. When the header collapses, the FAB's default Behavior hides it.

## 5. Snackbar pushes the FAB

```kotlin
Snackbar.make(coordinatorLayout, "Loadout saved", Snackbar.LENGTH_LONG)
    .setAction("Undo") { ... }
    .show()
```

Because the Snackbar is shown on the CoordinatorLayout, the `+` FAB's default Behavior sees it and slides up out of its way, then back down. There's no code for that in `MainActivity.kt`. With a plain FrameLayout root, the Snackbar would cover the button.

## 6. Bottom sheet

Any direct child becomes a bottom sheet with one attribute:

```xml
<LinearLayout
    app:layout_behavior="com.google.android.material.bottomsheet.BottomSheetBehavior"
    app:behavior_peekHeight="84dp"
    app:behavior_hideable="true">
```

| State | Shows |
|---|---|
| `STATE_HIDDEN` | Nothing (needs `behavior_hideable="true"`) |
| `STATE_COLLAPSED` | Only `peekHeight` of it: the "peek" |
| `STATE_EXPANDED` | All of it |
| `STATE_DRAGGING` / `STATE_SETTLING` | In motion |

From code, get the Behavior object and change its state:

```kotlin
val behavior = BottomSheetBehavior.from(bottomSheet)
behavior.state = BottomSheetBehavior.STATE_EXPANDED
behavior.addBottomSheetCallback(...)   // hear about user drags too
```

This is a **persistent** bottom sheet: part of the screen, and the content behind it stays usable. For a pop-up sheet that dims the screen and closes on outside tap (a **modal** sheet), use `BottomSheetDialogFragment` instead.

## 7. Behaviors

| Child | Behavior | Where it comes from |
|---|---|---|
| AppBarLayout | `AppBarLayout.Behavior` | built in (default) |
| NestedScrollView | `AppBarLayout.ScrollingViewBehavior` | `app:layout_behavior="@string/appbar_scrolling_view_behavior"` |
| FloatingActionButton | `FloatingActionButton.Behavior` | built in (default) |
| Bottom sheet | `BottomSheetBehavior` | `app:layout_behavior="…BottomSheetBehavior"` |

You can write your own by extending `CoordinatorLayout.Behavior<V>`. For example, "hide this bar when the user scrolls down" overrides `onStartNestedScroll` and `onNestedScroll`. Material already ships `HideBottomViewOnScrollBehavior` for that.

---

## Common mistakes

| Problem | Fix |
|---|---|
| Crash inflating AppBarLayout/FAB: *"You need to use a Theme.AppCompat theme"* or *"…Theme.MaterialComponents…"* | Use a Material theme (see `themes.xml`) |
| Header doesn't collapse | The content needs `app:layout_behavior="@string/appbar_scrolling_view_behavior"` and must be a `NestedScrollView`/`RecyclerView` |
| Content hidden under the header | Same missing `layout_behavior`: without it, the content isn't placed below the AppBarLayout |
| Scroll flags do nothing | Include `scroll`; and the flags go on a **direct child** of the AppBarLayout |
| FAB doesn't move for the Snackbar | The FAB must be a **direct child** of the CoordinatorLayout, and the Snackbar must be made with a view inside it |
| Last items hidden behind the FAB | Add `paddingBottom` to the scrolling content (this project uses 120dp) |

## In Compose

| Views | Compose |
|---|---|
| CoordinatorLayout + AppBarLayout | `Scaffold(topBar = { LargeTopAppBar(scrollBehavior = …) })` + `Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)` |
| `exitUntilCollapsed` | `TopAppBarDefaults.exitUntilCollapsedScrollBehavior()` |
| `enterAlways` | `TopAppBarDefaults.enterAlwaysScrollBehavior()` |
| FAB + Snackbar | `Scaffold(floatingActionButton = …, snackbarHost = …)` handles the movement |
| Bottom sheet | `BottomSheetScaffold` (persistent) / `ModalBottomSheet` (modal) |

## Try it yourself

1. Change the content's `NestedScrollView` to a plain `ScrollView`. Does the header still collapse?
2. Set `app:layout_collapseParallaxMultiplier` to `0` and then `1`. What's the difference?
3. Wrap the `+` FAB in a `FrameLayout` and show a Snackbar. Does it still move?
4. Set `app:behavior_peekHeight="0dp"` and `app:behavior_hideable="false"`. What can you do now?
5. Replace the CollapsingToolbarLayout with just a `MaterialToolbar` using `scroll|enterAlways`.

## Run

Open `08_coordinatorlayout` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
