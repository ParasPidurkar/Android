# 04 · LinearLayout in Android (XML)

`LinearLayout` puts its children in **one line**, one after another: top to bottom (`vertical`) or start to end (`horizontal`). It's the most used layout in classic Android, and the easiest to reason about.

This project is XML Views only (no Compose). Everything is on one scrolling screen, numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | All the LinearLayouts, sections 1–8. Sections 1–7 need no Kotlin at all |
| `app/src/main/java/com/paras/linearlayout/MainActivity.kt` | The section 8 playground: orientation, gravity, weights, `addView`/`removeView` |
| `app/src/main/res/drawable/divider_line.xml`, `divider_gap.xml` | Drawables for `android:divider` (section 6) |
| `app/src/main/res/values/styles.xml` | Reusable styles, e.g. `Block` for every coloured box |

---

## 1. orientation

```xml
<LinearLayout android:orientation="vertical"> ... </LinearLayout>
```

- `vertical`: children stacked top to bottom.
- `horizontal`: children side by side, start to end.

**The default is `horizontal`.** Forgetting `orientation` on a layout you meant to be vertical is a classic bug: the children line up in a row and run off the right edge.

## 2. layout_weight

Weight hands out the **leftover** space, after every child has taken its normal size.

```xml
<TextView android:layout_width="0dp" android:layout_weight="1" ... />
<TextView android:layout_width="0dp" android:layout_weight="2" ... />
<TextView android:layout_width="0dp" android:layout_weight="1" ... />
```

Total weight = 4, so the children get ¼, ²⁄₄ and ¼ of the width.

**Why `0dp`?** With `0dp` the child's normal size is zero, so *all* its space comes from the weight and the split is exact. With `wrap_content` + weight, each child first takes its content size and then the leftover is shared, so children with longer text end up wider. `0dp` is also faster: the layout doesn't have to measure the child twice.

Set `0dp` on the size **along** the orientation: `layout_width` in a horizontal layout, `layout_height` in a vertical one.

Two patterns you'll use constantly:

| Pattern | How |
|---|---|
| **Fill the rest** (search box + button) | One child `0dp` + `weight="1"`, the others `wrap_content` |
| **Push apart** (one item left, one right) | An empty `<View android:layout_width="0dp" android:layout_weight="1"/>` between them, acting as a spring |

## 3. weightSum

Normally the total is the sum of the children's weights. `android:weightSum` on the **parent** sets the total yourself, so weights become fractions:

```xml
<LinearLayout android:weightSum="10">
    <TextView android:layout_width="0dp" android:layout_weight="7" />   <!-- 70% -->
</LinearLayout>
```

The remaining 30% stays empty. Useful for "this button is 70% of the screen width".

## 4. gravity vs layout_gravity

| Attribute | Set on | Does what |
|---|---|---|
| `android:gravity` | the **LinearLayout** | Moves **all** children as one group inside it (`center`, `bottom\|end` …) |
| `android:layout_gravity` | **one child** | Positions just that child, **only across** the orientation |

The trap: in a **vertical** LinearLayout, a child's `layout_gravity` can only be `start`, `center_horizontal` or `end`. Up/down is decided by the order of the children, so `top`/`bottom` are ignored. In a **horizontal** one it's the other way around: only `top`, `center_vertical`, `bottom` work. The demo's grey `end ✗` block shows `end` being ignored in a horizontal layout.

To move children *along* the orientation, use the parent's `gravity`, a spacer View with weight, or margins.

## 5. baselineAligned

In a horizontal LinearLayout, texts are lined up on their **baseline** (the line letters sit on) by default. That's why a big `24` and a small `kills` read as one line of text. With `baselineAligned="false"` they're aligned by their top edges instead.

Setting it to `false` is also a small speed-up for rows that don't contain text side by side (e.g. weighted columns), because the layout skips the baseline calculation. Lint suggests it in those cases.

## 6. Dividers

LinearLayout can draw a drawable between its children by itself:

```xml
<LinearLayout
    android:orientation="vertical"
    android:divider="@drawable/divider_line"
    android:showDividers="middle"
    android:dividerPadding="12dp">
```

- `showDividers`: any of `beginning`, `middle`, `end`, `none`, combined with `|`.
- `dividerPadding`: inset on both ends of each divider.
- The drawable **must have a `<size>`**: its height (vertical layout) or width (horizontal) is the divider's thickness. A shape without a size draws nothing.

Trick: a **transparent** divider with an 8dp size gives equal 8dp gaps between all children, without a margin on each one (section 6, second demo).

## 7. Nesting: a real row

Real screens combine LinearLayouts. A typical list row:

```
horizontal LinearLayout, gravity=center_vertical
├── ImageView         (52dp avatar)
├── vertical LinearLayout   width=0dp, weight=1     ← takes all the middle space
│   ├── TextView  name       (maxLines=1, ellipsize=end)
│   └── TextView  subtitle   (maxLines=1, ellipsize=end)
└── TextView          (ONLINE badge)
```

The `weight="1"` on the middle column is what keeps the badge on screen: the column gets only the space that's left, and long text gets cut with `…` instead of pushing the badge out.

The stat bar below it is three weighted vertical columns with a divider between them.

**Don't nest too deep.** Each level adds measuring work, and weights inside weights make the layout measure children several times. For complex screens with many nested levels, `ConstraintLayout` can build the same thing flat.

## 8. Playground: changing a LinearLayout from Kotlin

| Button | XML equivalent | Kotlin |
|---|---|---|
| Orientation | `android:orientation` | `layout.orientation = LinearLayout.VERTICAL` |
| Gravity | `android:gravity` | `layout.gravity = Gravity.CENTER` |
| Weights | `layout_width="0dp"` + `layout_weight="1"` on each child | change each child's `LinearLayout.LayoutParams` |
| Add child | a new tag in the XML | `layout.addView(view)` |
| Remove child | – | `layout.removeViewAt(index)` |

Weights live on the **child's** `LinearLayout.LayoutParams`, because they're instructions for the parent:

```kotlin
val params = child.layoutParams as LinearLayout.LayoutParams
params.width = 0
params.weight = 1f
child.layoutParams = params   // assigning it back makes the parent lay out again
```

Creating a styled view in code: `TextView(context, null, 0, R.style.Block)` applies the style's view attributes (background, padding …), but **not** its `android:layout_*` items, so you still create `LayoutParams` yourself. See `newBlock()` in `MainActivity.kt`.

Things to try in the app: switch to vertical with weights on (children share the height), add children until they don't fit with weights off (they get cut off at the edge, because a LinearLayout never wraps to a new line), then turn weights on.

---

## When to use something else

- **Children need to wrap to a new line** → LinearLayout never wraps. Use `FlexboxLayout` or a `RecyclerView` with a grid.
- **Things overlap** → `FrameLayout` (see 03_framelayout).
- **Deep nesting, or "align this to that other view"** → `ConstraintLayout`.
- **A long or endless list** → `RecyclerView`. A LinearLayout creates every child up front.

In Compose, a vertical LinearLayout is `Column { }`, a horizontal one is `Row { }`, and `layout_weight` is `Modifier.weight(1f)`.

## Try it yourself

1. In section 1, delete `android:orientation="vertical"` from the first demo. What happens?
2. In section 2's "1 : 2 : 1" row, change the widths from `0dp` to `wrap_content` and give the middle block long text. Are the shares still 1 : 2 : 1?
3. In section 7, remove `layout_weight="1"` from the middle column and set its width to `wrap_content`. Where does the ONLINE badge go?
4. Make the section 6 settings list show a divider above the first item and below the last too.

## Run

Open `04_linearlayout` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
