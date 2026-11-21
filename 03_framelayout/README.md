# 03 · FrameLayout in Android (XML)

`FrameLayout` is the simplest ViewGroup. It does one thing: it puts every child in the **same place** (top-left by default), **one on top of another**, in the order you write them.

That makes it the tool for anything **layered**: text over an image, a badge on an icon, a loading spinner over a screen, a container that shows one screen at a time.

This project is XML Views only (no Compose). Everything is on one scrolling screen, numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | All the FrameLayouts, sections 1–8 |
| `app/src/main/java/com/paras/framelayout/MainActivity.kt` | `bringToFront`, swapping `foreground`, moving a child, the loading overlay |
| `app/src/main/res/drawable/bg_scrim.xml` | The dark gradient laid over the image in section 4 |
| `app/src/main/res/drawable/fg_locked.xml` | The "locked" foreground in section 7 |
| `app/src/main/res/values/styles.xml` | Reusable styles: `Square`, `Badge`, `GravityTag` … |

---

## 1. Stacking order

```xml
<FrameLayout ...>
    <TextView android:text="A" ... />   <!-- drawn 1st: bottom -->
    <TextView android:text="B" ... />   <!-- drawn 2nd -->
    <TextView android:text="C" ... />   <!-- drawn 3rd: top -->
</FrameLayout>
```

**Later child = drawn later = on top.** Without the margins, A, B and C would sit exactly on top of each other and you'd only see C.

Tap a square in the app: it calls `view.bringToFront()`, which moves that child to the end of the list, so it's drawn last. The label underneath shows the new child order.

## 2. layout_gravity: the only way to position a child

`LinearLayout` puts children *after* each other. `ConstraintLayout` places them *relative* to each other. `FrameLayout` does neither: each child is placed on its own, using only:

- **`android:layout_gravity`**: which of 9 spots inside the frame. Combine with `|`: `bottom|end`, `top|center_horizontal`, `center` …
- **margins**: to push it away from that spot.

| | start | center_horizontal | end |
|---|---|---|---|
| **top** | `top\|start` (default) | `top\|center_horizontal` | `top\|end` |
| **center_vertical** | `center_vertical\|start` | `center` | `center_vertical\|end` |
| **bottom** | `bottom\|start` | `bottom\|center_horizontal` | `bottom\|end` |

Use `start`/`end`, not `left`/`right`, so the layout flips correctly for right-to-left languages (Arabic, Hebrew).

> **`gravity` vs `layout_gravity`** (from 01_layout): `layout_gravity` is set on the **child** and asks the **parent** where to put it. `gravity` is set on a view and positions **its own content** (e.g. text inside a TextView). Section 1's squares use `gravity="bottom|end"` to put the letter in their corner.

## 3. How big is a FrameLayout?

With `wrap_content`, a FrameLayout is as big as its **biggest child** in each direction (plus padding). The demo has a 140×80 child and a 60×110 child; the frame ends up 140 wide and 110 tall. Children don't add up the way they do in a LinearLayout, because they overlap.

A child with `match_parent` fills the frame. That's how the scrim and the loading overlay cover everything.

## 4. Text over an image

The classic layered card, 4 children:

1. `ImageView` with `adjustViewBounds="true"`: the biggest child, so it decides the frame's size.
2. A plain `View` with `match_parent` × `match_parent` and a gradient background (`bg_scrim`): transparent at the top, dark at the bottom. Without it, light text on a light image is unreadable.
3. Title text with `layout_gravity="bottom|start"`.
4. A `NEW` tag with `layout_gravity="top|end"` and a margin.

## 5. Badges

Wrap the icon in a small `wrap_content` FrameLayout and put the badge after it with `layout_gravity="top|end"` (or `bottom|end` for an "online" dot).

To make a badge stick **out** past the icon's edge, give the *icon* a margin (6dp here). The frame grows by that margin, and the badge sits in the frame's corner: partly over the icon, partly sticking out past its edge.

## 6. elevation beats XML order

Order only decides drawing among views at the **same** elevation. A view with higher `android:elevation` (or `translationZ`) is always drawn on top and casts a shadow, even if it's written first. In the demo A comes first but has `elevation="8dp"`, so it covers B.

The shadow needs a background with a shape (an "outline"); a view with no background gets no shadow.

## 7. foreground

Every FrameLayout has two extra drawable layers:

- `android:background`: drawn **behind** all the children.
- `android:foreground`: drawn **on top of** all the children.

Common uses for `foreground`:
- A touch ripple over an image card: `android:foreground="?android:attr/selectableItemBackground"` plus `android:clickable="true"`. A ripple as *background* would be hidden under the image.
- A "disabled", "locked" or "selected" layer over the whole card, without adding another child.

Tap the card in the app to swap between the two. In Kotlin: `frameLayout.foreground = drawable`.

## 8. Playground: changing a FrameLayout from Kotlin

**Move badge** changes the child's `layout_gravity`. It's a *layout param*: a rule that belongs to the parent, not a property of the child. So in code it lives on the child's `FrameLayout.LayoutParams`:

```kotlin
val params = badge.layoutParams as FrameLayout.LayoutParams
params.gravity = Gravity.BOTTOM or Gravity.END
badge.layoutParams = params   // assigning it back makes the parent lay out again
```

Every `android:layout_*` attribute works this way (`layout_width`, `layout_margin`, `layout_weight` …): they're read by the parent, and their type depends on the parent (`FrameLayout.LayoutParams`, `LinearLayout.LayoutParams` …).

**Show loading** shows a full-size overlay for 2 seconds:

```xml
<FrameLayout android:id="@+id/loading_overlay"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#CC0F1923"
    android:clickable="true"
    android:visibility="gone">
    <ProgressBar android:layout_gravity="center" ... />
</FrameLayout>
```

- **Last child** → drawn on top of everything.
- **`clickable="true"`** → it catches taps, so the user can't press things underneath while it's loading.
- **`visibility`**: `VISIBLE` shows it, `GONE` hides it (no drawing, no space, no touches). There's also `INVISIBLE`: not drawn but still takes up space.

---

## Where else you'll see FrameLayout

- **Fragment containers**: `<FrameLayout android:id="@+id/container" .../>` is the usual empty box that `supportFragmentManager.beginTransaction().replace(R.id.container, ...)` puts a screen into. (`FragmentContainerView` is the modern replacement, and it is a FrameLayout underneath.)
- **The root of every screen**: the view you pass to `setContentView` is placed inside a FrameLayout with id `android.R.id.content`.
- **`CardView`** and **`MaterialCardView`** extend FrameLayout.

**When not to use it:** if children should sit next to or below each other, use LinearLayout or ConstraintLayout. Positioning lots of children in a FrameLayout with hard-coded margins breaks on different screen sizes.

In Compose, the equivalent is `Box { }` with `Modifier.align(Alignment.BottomEnd)` instead of `layout_gravity`.

## Try it yourself

1. In section 1, delete the margins from B and C. Which square can you see? Now tap it.
2. In section 4, delete the scrim `View`. Is the title still readable?
3. Set `android:elevation="8dp"` on B in section 6 too. Who wins when elevations are equal?
4. Add a `TextView` "Please wait" to the loading overlay, below the spinner, using `layout_gravity="center"` and a `layout_marginTop`.

## Run

Open `03_framelayout` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
