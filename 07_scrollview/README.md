# 07 · ScrollView in Android (XML)

A phone screen has a fixed height. When your content is taller (a long form, a detail page, a settings screen), you wrap it in a **scroll container**. The user drags, and the content slides under a fixed "window".

This project is XML Views only (no Compose). Everything is on one scrolling screen, numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | The page and every scroll container, sections 1–5 |
| `app/src/main/java/com/paras/scrollview/MainActivity.kt` | Adds the list rows, and the section 5 playground: scrolling from code, listening to scroll |
| `app/src/main/res/values/styles.xml` | Reusable styles: `ScrollBox`, `Chip`, `Block` … |

## The three scroll containers

| Container | Scrolls | Comes from |
|---|---|---|
| `ScrollView` | vertically | Android itself |
| `HorizontalScrollView` | horizontally | Android itself |
| `NestedScrollView` | vertically | AndroidX (`androidx.core`, already pulled in by `core-ktx`) |

All three follow the same rules:

1. **Exactly one direct child.** Put your views in a LinearLayout or ConstraintLayout, and put *that* in the scroll container.
2. The child's size **along the scroll direction is `wrap_content`**. That's what lets it be taller (or wider) than the window. The scroll container always measures it at its full content size anyway.
3. The scroll container itself is usually `match_parent` (fill the screen) or a fixed size.

```xml
<ScrollView
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">
        <!-- as many views as you like -->
    </LinearLayout>
</ScrollView>
```

**ScrollView or NestedScrollView?** They look and behave the same for a single scrolling screen. The difference is **nested scrolling**: a NestedScrollView can share one drag gesture with a scrolling parent or child. You need it when:
- one scroll container sits **inside another** (this page: sections 2, 4 and 5 are inside the page's own scroll), or
- the scrolling content is inside a **CoordinatorLayout** and should collapse a toolbar (see `08_coordinatorlayout`).

When in doubt, `NestedScrollView` is never wrong.

---

## 1. Without scrolling

Six rows in a 120dp `LinearLayout`. The rows need about 250dp, so rows 4–6 are drawn outside the box and cut off. A plain layout **never** scrolls, however much content it has.

## 2. Vertical scroll

The same rows (20 of them) inside a 200dp `NestedScrollView`. Drag inside the box: it scrolls its own content first. When it reaches the end, the rest of the drag goes to the page. That hand-over is nested scrolling.

`android:scrollbars="vertical"` shows the thin scroll indicator while you scroll.

## 3. HorizontalScrollView

A strip of chips that's wider than the screen. Two things change compared to vertical:
- the child is a **horizontal** LinearLayout,
- the child's **width** is `wrap_content` (so it can be wider than the screen).

`android:scrollbars="none"` hides the indicator. Common for chip strips.

## 4. fillViewport

A short form in a 200dp scroll container, with a spacer (`0dp` + `layout_weight="1"`) meant to push the Submit button to the bottom.

- **`fillViewport="false"`** (default): the child is only as tall as its content. There's no extra space, so the spacer has nothing to fill and Submit sits right under the form.
- **`fillViewport="true"`**: when the content is **shorter** than the window, the child is stretched to fill it. Now the spacer takes the extra space and Submit goes to the bottom.

When the content is taller than the window, `fillViewport` does nothing and it scrolls as usual. That makes it perfect for "button at the bottom of a short screen, but still scrollable on a small phone or with the keyboard open".

Note: writing `layout_height="match_parent"` on the child does **not** do this. A scroll container always measures its child at content height; only `fillViewport` can make it taller.

## 5. Playground: scrolling from Kotlin

```kotlin
scroll.smoothScrollTo(0, y)          // animated scroll to a position (pixels)
scroll.scrollTo(0, y)                // instant jump
scroll.fullScroll(View.FOCUS_DOWN)   // all the way to the end (FOCUS_UP = the start)
scroll.scrollY                       // current position: pixels hidden above the top edge
scroll.canScrollVertically(1)        // can it still scroll down? (-1 = up)
```

To scroll to a specific view, use that view's `top`: its position inside the scrolling content.

```kotlin
scroll.smoothScrollTo(0, row15.top)
```

Listening to scroll (used for the **↑ Top** badge, which appears once you're 120dp down):

```kotlin
scroll.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
    backToTop.visibility = if (scrollY > threshold) View.VISIBLE else View.GONE
})
```

The info line under the box shows `scrollY`, the maximum scroll (`content height − window height`), and whether it can scroll further.

---

## Gotchas

| Problem | Why / fix |
|---|---|
| Crash: *ScrollView can host only one direct child* | Wrap the children in one LinearLayout or ConstraintLayout |
| Nothing scrolls | The scroll container is `wrap_content` inside a parent that lets it grow, so it becomes as tall as its content and there's nothing left to scroll. Give it a limited height: `match_parent`, a fixed dp, or `0dp` with constraints/weight |
| Inner scroll box doesn't scroll, the page does | Use `NestedScrollView` for the inner one (and the outer one) |
| Scroll position lost on rotation | The scroll container needs an `android:id`. Android only saves the state of views that have one |
| Keyboard covers the input you're typing in | Put the form in a ScrollView and set `android:windowSoftInputMode="adjustResize"` on the activity in the manifest |

## Don't use ScrollView for long lists

A ScrollView creates **every** child immediately and keeps them all in memory. 20 rows is fine. 1,000 rows (or rows loaded from a server) will be slow and use a lot of memory.

For lists, use **`RecyclerView`**. It only creates the rows that fit on screen (plus a few) and **recycles** them: a row that scrolls off the top is reused for the next one coming in at the bottom.

And don't put a RecyclerView **inside** a ScrollView. The ScrollView makes the RecyclerView as tall as all its rows, so it creates them all and the recycling is lost.

## In Compose

| Views | Compose |
|---|---|
| `ScrollView` + vertical LinearLayout | `Column(Modifier.verticalScroll(rememberScrollState()))` |
| `HorizontalScrollView` | `Row(Modifier.horizontalScroll(rememberScrollState()))` |
| `smoothScrollTo` | `scrollState.animateScrollTo(y)` |
| `RecyclerView` | `LazyColumn` / `LazyRow` |

## Try it yourself

1. Change section 1's `LinearLayout` into a `NestedScrollView` with a LinearLayout child. Can you reach row 6 now?
2. Add a second child directly inside the section 2 `NestedScrollView`. Read the crash message in Logcat.
3. In section 4, add 10 more `Block` views to the `fillViewport="true"` form. Does Submit still sit at the bottom? Can you still reach it?
4. In the playground, add a "To row 25" button.

## Run

Open `07_scrollview` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
