# 05 · RelativeLayout in Android (XML)

`RelativeLayout` places each child by **rules**: relative to the **parent** ("stick to the parent's bottom edge") or relative to a **sibling** ("go below `@id/title`"). It lets you build screens that would need several nested LinearLayouts with a single, flat layout.

This project is XML Views only (no Compose). Everything is on one scrolling screen, numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | All the RelativeLayouts, sections 1–7. Sections 1–6 need no Kotlin at all |
| `app/src/main/java/com/paras/relativelayout/MainActivity.kt` | The section 7 playground: adding rules from code with `addRule` |
| `app/src/main/res/values/styles.xml` | Reusable styles, e.g. `Block` for every coloured box |

> **Status today:** RelativeLayout still works and you'll find it in lots of existing code, but Google recommends **ConstraintLayout** for new screens. ConstraintLayout does everything RelativeLayout does and more, and is faster. Learning RelativeLayout first makes ConstraintLayout easy: the ideas are the same.

---

## 1. No rules = overlap

A child with no rules goes to the **top-left** corner. Three children with no rules all pile up there, exactly like in a FrameLayout. Nothing is placed after anything else, unlike LinearLayout. RelativeLayout only does work when you give it rules.

## 2. Rules relative to the parent

All of these take `"true"`:

| Rule | Child goes to |
|---|---|
| `layout_alignParentTop` / `Bottom` | the parent's top / bottom edge |
| `layout_alignParentStart` / `End` | the parent's start (left) / end (right) edge |
| `layout_centerHorizontal` | the middle, left to right |
| `layout_centerVertical` | the middle, top to bottom |
| `layout_centerInParent` | the centre, both ways |

Combine one vertical and one horizontal rule to reach any of the 9 spots: `alignParentBottom` + `alignParentEnd` = bottom-right corner.

Setting **both** `alignParentTop` and `alignParentBottom` stretches the child to the parent's full height (same for Start + End and the width).

## 3. Rules relative to a sibling: position

These take the **id** of another child:

| Rule | Child goes |
|---|---|
| `layout_above="@id/x"` | above x (its bottom edge touches x's top) |
| `layout_below="@id/x"` | below x |
| `layout_toStartOf="@id/x"` | before x (to its left) |
| `layout_toEndOf="@id/x"` | after x (to its right) |

Important: each of these sets **only one direction**. `layout_below` decides the vertical position, but says nothing about left/right, so the child stays at the left edge. That's why every block in section 3 has a second rule like `layout_alignStart="@id/you"` or `layout_alignTop="@id/you"`. Try it in the playground: the "below only" rule puts MOVER at the left edge.

## 4. Lining up with a sibling

These also take an id and make **one edge match the same edge** of the other view:

| Rule | Lines up |
|---|---|
| `layout_alignTop` / `layout_alignBottom` | top / bottom edges |
| `layout_alignStart` / `layout_alignEnd` | start / end edges |
| `layout_alignBaseline` | the text baselines (big "24" next to small "kills") |

Using **two opposite** align rules stretches the child: `alignTop` + `alignBottom` on the red block makes it exactly as tall as `tall`.

## 5. Fill the space between

RelativeLayout has **no weight**. To make a child fill the space between two others, anchor both sides:

```xml
<TextView
    android:layout_width="match_parent"
    android:layout_toEndOf="@id/left_block"
    android:layout_toStartOf="@id/right_block" />
```

`match_parent` here means "as wide as the rules allow": from the end of `left_block` to the start of `right_block`. This is RelativeLayout's version of LinearLayout's "one child with `weight=1`".

## 6. A real row, no nesting

The same list row as 04_linearlayout section 7. The LinearLayout version needs a horizontal layout **plus** a nested vertical one. Here it's **one** layout with four children:

```
avatar    alignParentStart + centerVertical
badge     alignParentEnd   + centerVertical
name      toEndOf avatar + toStartOf badge + alignTop avatar
subtitle  below name     + alignStart name + toStartOf badge
```

Flatter layouts are less work to measure and draw. That's the main reason RelativeLayout (and later ConstraintLayout) became popular.

## 7. Playground: rules from Kotlin

Rules live on the child's `RelativeLayout.LayoutParams`, because the **parent** reads them:

```kotlin
val params = RelativeLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
params.addRule(RelativeLayout.BELOW, R.id.anchor)     // android:layout_below="@id/anchor"
params.addRule(RelativeLayout.ALIGN_END, R.id.anchor) // android:layout_alignEnd="@id/anchor"
params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)    // android:layout_alignParentBottom="true"
mover.layoutParams = params
```

- **Next rule**: gives MOVER a new set of rules relative to ANCHOR.
- **Move anchor**: moves ANCHOR to a different spot. MOVER follows, because its rules point at ANCHOR's id rather than at a fixed position.

Things to notice:
- Move ANCHOR to the right edge, then pick `toEndOf=anchor`: there's no room to its right, so MOVER gets squeezed or disappears. Rules don't stop a view from being pushed off-screen.
- The `XML ↔ Kotlin` names differ: `layout_toEndOf` is `END_OF`, `layout_toStartOf` is `START_OF`.
- To remove a single rule: `params.removeRule(RelativeLayout.BELOW)`. The playground creates fresh `LayoutParams` instead, which clears every old rule at once.

---

## Gotchas

- **Circular dependency**: A `below` B and B `below` A can't be solved. Android logs `Circular dependencies cannot exist in RelativeLayout` and the result is wrong. Keep rules pointing one way.
- **Wrong or missing id**: a rule pointing at an id that isn't a child of **this** RelativeLayout is silently ignored. The view just ends up top-left.
- **`@+id` vs `@id`**: `@+id/name` *creates* an id, `@id/name` *refers* to one. Use `@+id` where the view is declared. Referring to a sibling declared further down the file works too (use `@+id` in the reference then, so the id exists at that point).
- **`alignParentBottom` inside a `wrap_content` parent**: a parent whose height comes from its children can't also put a child at its bottom; it ends up taking much more space than expected. Give the parent a fixed or `match_parent` height when you use bottom rules (as section 2 does with `200dp`).
- **Two measure passes**: RelativeLayout measures its children twice. Fine for a screen, noticeable in big nested lists. Another reason ConstraintLayout replaced it.

## RelativeLayout → ConstraintLayout

| RelativeLayout | ConstraintLayout |
|---|---|
| `layout_alignParentTop="true"` | `app:layout_constraintTop_toTopOf="parent"` |
| `layout_below="@id/x"` | `app:layout_constraintTop_toBottomOf="@id/x"` |
| `layout_toEndOf="@id/x"` | `app:layout_constraintStart_toEndOf="@id/x"` |
| `layout_alignTop="@id/x"` | `app:layout_constraintTop_toTopOf="@id/x"` |
| `layout_centerHorizontal="true"` | constrain both Start and End to `parent` |
| `match_parent` between two views | `0dp` ("match constraints") with both sides constrained |

In Compose there's no direct equivalent; use `Box`, `Row`/`Column`, or the Compose `ConstraintLayout`.

## Try it yourself

1. In section 3, remove `layout_alignStart` from "above". Where does it go?
2. In section 5, change the middle block's width from `match_parent` to `wrap_content`. What changes?
3. In section 6, give the subtitle `layout_alignParentBottom="true"` and see what happens to the row's height.
4. Add a rule set to the playground that puts MOVER exactly on top of ANCHOR, using `ALIGN_TOP` and `ALIGN_START`.

## Run

Open `05_relativelayout` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
