# 06 · ConstraintLayout in Android (XML)

`ConstraintLayout` places each view by tying its sides to something else: the **parent**, **another view**, or an invisible **helper** (guideline, barrier). Think of each constraint as a rubber band pulling one side of the view.

It can do what LinearLayout, FrameLayout and RelativeLayout do, usually in one **flat** layout with no nesting. It's Google's recommended layout for XML screens, and it's what Android Studio's visual Layout Editor is built around.

This project is XML Views only (no Compose). Everything is on one scrolling screen, numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | All the ConstraintLayouts, sections 1–10. Sections 1–9 need no Kotlin at all |
| `app/src/main/java/com/paras/constraintlayout/MainActivity.kt` | The section 10 playground: `ConstraintSet`, chains from code, `Group`, animation |
| `app/build.gradle.kts` | Adds the `androidx.constraintlayout:constraintlayout` library |
| `app/src/main/res/values/styles.xml` | Reusable styles: `Block`, `Badge`, `FormLabel`, `Stat` … |

## Setup

ConstraintLayout is a **library**, not part of Android itself:

```kotlin
// app/build.gradle.kts
implementation("androidx.constraintlayout:constraintlayout:2.1.4")
```

Because of that:
- the tag is the full class name: `<androidx.constraintlayout.widget.ConstraintLayout>`
- its attributes use the `app:` namespace, declared once at the top of the XML file:
  `xmlns:app="http://schemas.android.com/apk/res-auto"`

---

## 1. Constraints 101

The attribute name reads as a sentence:

```
app:layout_constraint  Top  _to  Bottom  Of = "@id/title"
                       └me┘      └them─┘
"my TOP side goes to the BOTTOM side of title"
```

The sides are `Top`, `Bottom`, `Start`, `End` and `Baseline`. The target is `"parent"` or `"@id/someView"`.

**Rule: every view needs at least one horizontal (Start/End) and one vertical (Top/Bottom) constraint.** In Android Studio's preview a view without them may look fine where you dragged it, but when the app runs it jumps to the top-left corner. Android Studio marks this as a `MissingConstraints` error.

Margins work as usual and push the view away from what it's constrained to. A margin only works on a side that has a constraint.

## 2. Centering and bias

Constrain **both** opposite sides and the view is pulled equally by two rubber bands, so it sits in the middle:

```xml
app:layout_constraintStart_toStartOf="parent"
app:layout_constraintEnd_toEndOf="parent"
```

`layout_constraintHorizontal_bias` (or `Vertical_bias`) changes the balance: `0` = all the way to the start/top, `0.5` = centre (default), `1` = end/bottom. Works on any view with both sides constrained, not just against the parent.

## 3. Relative to other views

Exactly like RelativeLayout, but with one consistent naming scheme:

| RelativeLayout | ConstraintLayout |
|---|---|
| `layout_below="@id/a"` | `layout_constraintTop_toBottomOf="@id/a"` |
| `layout_toEndOf="@id/a"` | `layout_constraintStart_toEndOf="@id/a"` |
| `layout_alignTop="@id/a"` | `layout_constraintTop_toTopOf="@id/a"` |
| `layout_alignBaseline="@id/a"` | `layout_constraintBaseline_toBaselineOf="@id/a"` |

## 4. `0dp` = match constraints

**Don't use `match_parent` for a child of ConstraintLayout.** It ignores the constraints. Use `0dp`, which here means **"as big as my constraints allow"**:

```xml
<TextView
    android:layout_width="0dp"
    app:layout_constraintStart_toEndOf="@id/search_label"
    app:layout_constraintEnd_toStartOf="@id/go_button" />
```

The view stretches exactly from `search_label` to `go_button`. For full width, constrain Start and End to `parent` with `0dp`.

## 5. Dimension ratio

Set one dimension, make the other `0dp`, and add a ratio:

```xml
android:layout_width="0dp"            <!-- full width from the Start/End constraints -->
android:layout_height="0dp"           <!-- computed from the ratio -->
app:layout_constraintDimensionRatio="16:9"
```

The image is always 16:9 whatever the screen width, with no Kotlin. The square demo also uses `layout_constraintWidth_percent="0.4"`: 40% of the parent's width.

## 6. Chains

Views linked to each other **in both directions** (A's End → B's Start **and** B's Start → A's End) form a chain. The first view, the **head**, sets the style for all of them:

| `layout_constraintHorizontal_chainStyle` | Result |
|---|---|
| `spread` (default) | Equal space around every view |
| `spread_inside` | First and last touch the edges, equal space between |
| `packed` | Pushed together in the middle. The head's `bias` moves the whole group |
| weighted | Any style, with `0dp` widths + `layout_constraintHorizontal_weight` |

The weighted chain is ConstraintLayout's version of LinearLayout's `layout_weight`.

In Android Studio: select the views → right-click → **Chains → Create Horizontal Chain** writes all these constraints for you.

## 7. Guideline

An invisible line, never drawn, that other views can constrain to:

```xml
<androidx.constraintlayout.widget.Guideline
    android:id="@+id/guide_30"
    android:orientation="vertical"
    app:layout_constraintGuide_percent="0.3" />
```

Position it with `layout_constraintGuide_percent` (0–1), `layout_constraintGuide_begin` (dp from the start/top) or `layout_constraintGuide_end`. Good for keylines like "all content starts 16dp in" or "the left column is 30% wide". The red line in the demo is a separate 1dp View, only there so you can see where the guideline is.

## 8. Barrier

A line that moves to the edge of the **largest** of several views:

```xml
<androidx.constraintlayout.widget.Barrier
    app:barrierDirection="end"
    app:constraint_referenced_ids="label_name,label_rank,label_agent" />
```

The values constrain their Start to the barrier, so they always start right after the **longest** label. A guideline couldn't do this: with a fixed position, a longer label (or a translation into German) would overlap the values.

## 9. A real card, flat

A profile card with **one** ConstraintLayout and no nested layouts:

- Banner: `0dp` width + `dimensionRatio="3:1"`.
- Avatar: `Top_toBottomOf=banner` **and** `Bottom_toBottomOf=banner`. Both sides are tied to the same edge, so the avatar is centred **on** that edge, half over the banner. This is hard to do with any other layout.
- Name: `0dp` wide between the avatar and the Follow button, so long names get cut with `…` instead of overlapping.
- Stats: a 3-view chain with `0dp` widths = three equal columns.

## 10. Playground: ConstraintSet from Kotlin

A `ConstraintSet` holds a copy of all the constraints. You edit the copy, then apply it in one go:

```kotlin
val set = ConstraintSet()
set.clone(layout)                                   // 1. copy the current constraints
set.setHorizontalBias(R.id.chain_a, 0.2f)           // 2. edit the copy
TransitionManager.beginDelayedTransition(layout)    // 3. optional: animate the change
set.applyTo(layout)                                 // 4. apply
```

- **Chain style**: rebuilds the A-B-C chain with `createHorizontalChainRtl(...)` and the next style.
- **Bias slider**: sets the chain head's bias. You only see it move when the style is `packed`; the other styles use up all the free space.
- **Stack / Row**: rebuilds the same three views as a **vertical** chain, animated with `TransitionManager`.
- **Hide B + C**: sets the visibility of a **`Group`**. A Group isn't drawn; it passes its visibility on to every view in `constraint_referenced_ids`. `GONE` views shrink to a point, and the chain re-flows around them.

---

## Common mistakes

| Mistake | Fix |
|---|---|
| View jumps to the top-left when the app runs | Missing a horizontal or vertical constraint |
| `match_parent` on a child | Use `0dp` + constraints on both sides |
| Long text runs under the next view | Make it `0dp` and constrain its End to that view |
| Margin does nothing | Margins only work on a side that has a constraint |
| Chain doesn't form | Each link needs constraints in **both** directions |
| Chain style ignored | `chainStyle` only counts on the **head** (first view) |

## Which layout should I use?

| Need | Use |
|---|---|
| Simple list of things in one direction | LinearLayout (04) |
| Layers, overlays, one child at a time | FrameLayout (03) |
| Anything else, or a screen with nested layouts | **ConstraintLayout** |
| Existing code you're maintaining | Whatever is already there. RelativeLayout (05) still works fine |

In Compose: `Row`/`Column`/`Box` cover most cases, and there's also a Compose `ConstraintLayout` (`androidx.constraintlayout:constraintlayout-compose`) for the rest.

## Try it yourself

1. In section 1, delete `layout_constraintTop_toTopOf` from the first block and run the app. Where does it go?
2. In section 4, change the middle view's width from `0dp` to `match_parent`. What happens?
3. In section 7, change `layout_constraintGuide_percent` to `0.5`, then replace it with `layout_constraintGuide_begin="100dp"`.
4. In section 8, rename "Favourite agent" to "Agent". Do the values move?
5. In section 9, change the avatar's `Top_toBottomOf` to `Top_toTopOf`. Where does it go now?

## Run

Open `06_constraintlayout` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
