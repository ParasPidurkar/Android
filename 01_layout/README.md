# 01 · Layouts and Views in Android

Everything you see in an Android app is placed on screen by a **layout**. A layout answers two questions for every element: **how big is it** and **where does it go**.

Android has two ways to build a UI, and this project teaches both with the same examples:

| | **Views** (classic, since 2008) | **Jetpack Compose** (modern, since 2021) |
|---|---|---|
| UI is written in | XML files in `res/layout/` | Kotlin functions marked `@Composable` |
| Building blocks | `View`, `ViewGroup` (`LinearLayout`, `FrameLayout`, `ConstraintLayout` ...) | `Column`, `Row`, `Box`, `LazyColumn` ... |
| Changing the screen | You call setters: `textView.text = "..."` | You change state, the UI redraws itself |
| Where you'll see it | Most existing apps, older tutorials, Stack Overflow | New apps, Google's recommended way today |

You'll meet both in real projects, so it's worth understanding both. Part 1 explains Views, Part 2 explains Compose, Part 3 compares them side by side.

---

## Contents

- [The app](#the-app)
- [Part 1: Views](#part-1-views)
  - [1.1 What a View is](#11-what-a-view-is)
  - [1.2 The view tree](#12-the-view-tree)
  - [1.3 From XML to the screen](#13-from-xml-to-the-screen)
  - [1.4 Size: width, height, dp and sp](#14-size-width-height-dp-and-sp)
  - [1.5 Padding vs margin, gravity vs layout_gravity](#15-padding-vs-margin-gravity-vs-layout_gravity)
  - [1.6 Common views](#16-common-views)
  - [1.7 Layouts (ViewGroups)](#17-layouts-viewgroups)
  - [1.8 Talking to views from Kotlin](#18-talking-to-views-from-kotlin)
  - [1.9 How Views get measured and drawn](#19-how-views-get-measured-and-drawn)
  - [1.10 Resources and styles](#110-resources-and-styles)
- [Part 2: Compose layouts](#part-2-compose-layouts)
- [Part 3: Views vs Compose](#part-3-views-vs-compose)
- [Try it yourself](#try-it-yourself)
- [Run](#run)

---

## The app

Open the app and go through the tabs from left to right. The first seven tabs are Compose. The last tab, **XML Views**, opens a second screen that shows the same ideas built with XML Views.

| Tab | Shows | Code |
|---|---|---|
| Column | Stack children vertically. Arrangement vs Alignment. | `demos/BasicLayouts.kt` |
| Row | Children side by side. | `demos/BasicLayouts.kt` |
| Box | Children on top of each other, a badge on an avatar. | `demos/BasicLayouts.kt` |
| Modifier | Size, padding, background, border, clip. Order matters. | `demos/ModifierAndWeight.kt` |
| Weight | Sharing the leftover space. | `demos/ModifierAndWeight.kt` |
| Lists | `LazyColumn` and `LazyRow`. | `demos/ListsAndCard.kt` |
| Agent card | A real card built from all of the above. | `demos/ListsAndCard.kt` |
| XML Views | Opens the Views version (below). | `demos/ViewsTab.kt` |

The **XML Views** screen (`ViewsActivity`) has six sections:

| Section | Shows |
|---|---|
| 1. LinearLayout vertical | `gravity` vs `layout_gravity` |
| 2. LinearLayout horizontal | `layout_weight` with `0dp` |
| 3. FrameLayout | a badge on an avatar |
| 4. RelativeLayout | `toEndOf`, `below`, `alignParentEnd` |
| 5. ConstraintLayout | the same agent card as Compose, in one flat layout |
| 6. EditText + Button + TextView | a click handler written in Kotlin |

### Files

```
01_layout/app/src/main/
├── AndroidManifest.xml                 two Activities: MainActivity (Compose) and ViewsActivity (XML)
├── java/com/paras/layouts/
│   ├── MainActivity.kt                 setContent { LayoutApp() }  → Compose
│   ├── LayoutApp.kt                    the tab bar and the tab switching
│   ├── demos/
│   │   ├── Common.kt                   Tile, Example, DemoPage helpers
│   │   ├── BasicLayouts.kt             Column, Row, Box
│   │   ├── ModifierAndWeight.kt        Modifier, weight
│   │   ├── ListsAndCard.kt             LazyColumn, LazyRow, AgentCard
│   │   └── ViewsTab.kt                 the button that opens ViewsActivity
│   ├── views/
│   │   └── ViewsActivity.kt            setContentView(...)  → XML Views, findViewById, ViewBinding
│   └── ui/theme/Theme.kt               Compose colours
└── res/
    ├── layout/activity_views.xml       the XML layout for ViewsActivity
    ├── values/colors.xml               colours for the XML screen
    ├── values/styles.xml               reusable bundles of XML attributes
    └── drawable/bg_*.xml               rounded rectangles and circles
```

---

## Part 1: Views

### 1.1 What a View is

A **View** is a rectangle on the screen that can **draw itself** and **react to touches**. Every button, piece of text, image and text field is a View.

```
┌───────────────────────┐
│  Lock in              │   ← a Button is a View
└───────────────────────┘
  x, y, width, height       every View has a position and a size
  onDraw()                  every View knows how to draw itself
  onTouchEvent()            every View can react to touches
```

A **ViewGroup** is a View that holds other Views (its *children*) and decides their size and position. Every *layout* is a ViewGroup: `LinearLayout`, `FrameLayout`, `ConstraintLayout` and so on.

```
View                       ← the base class of everything on screen
├── TextView
│   ├── Button             (a Button is a TextView with a background and a click effect)
│   └── EditText           (a TextView you can type into)
├── ImageView
└── ViewGroup              ← a View that contains Views
    ├── LinearLayout
    ├── FrameLayout
    │   └── ScrollView
    ├── RelativeLayout
    ├── ConstraintLayout
    └── RecyclerView
```

### 1.2 The view tree

A screen is a **tree** of Views. ViewGroups are the branches, normal Views are the leaves. Here's the agent card from section 5 of the XML screen:

```
ConstraintLayout                 (the card)
├── TextView    card_avatar      "J" in a red circle
├── TextView    card_name        "Jett"
├── TextView    card_role        "Duelist"
├── TextView    card_kd          "K/D 2.00"
├── TextView    stat_kills       "24 Kills"
├── TextView    stat_deaths      "12 Deaths"
└── TextView    stat_assists     "3 Assists"
```

Android Studio can show you this tree for any running app: **Tools → Layout Inspector**.

### 1.3 From XML to the screen

You normally write the tree in an XML file in `res/layout/`. Each tag is one View, nested tags are children:

```xml
<!-- res/layout/activity_views.xml (simplified) -->
<LinearLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:id="@+id/result_text"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="No agent locked in yet" />

    <Button
        android:id="@+id/lock_in_button"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="Lock in" />
</LinearLayout>
```

The Activity then loads it:

```kotlin
class ViewsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_views)   // read the XML, build the Views, show them
    }
}
```

Turning XML into real View objects is called **inflating**. `setContentView()` does it for you. A `LayoutInflater` does the same thing by hand (you'll see it in RecyclerView adapters and ViewBinding).

The XML is just a convenient way to write the tree. You could build the same thing in Kotlin, `LinearLayout(this).apply { addView(TextView(...)) }`, but almost nobody does.

### 1.4 Size: width, height, dp and sp

Every View **must** have `layout_width` and `layout_height`. There are four kinds of value:

| Value | Meaning | Compose equivalent |
|---|---|---|
| `wrap_content` | as big as my content (text, image ...) | the default, write nothing |
| `match_parent` | as big as my parent allows | `Modifier.fillMaxWidth()` / `fillMaxHeight()` |
| `48dp` | exactly this size | `Modifier.size(48.dp)` |
| `0dp` | let the parent decide (used with `layout_weight` and in `ConstraintLayout`) | `Modifier.weight(1f)` |

**Units:**

- **dp** (density-independent pixels): use for sizes, padding, margins. `48dp` is about the same physical size on every phone, whether the screen is low or high resolution.
- **sp** (scale-independent pixels): use **only for text size**. Like dp, but also grows when the user picks a bigger font in the phone's settings.
- **px**: real screen pixels. Avoid it: `48px` is huge on an old phone and tiny on a new one.

### 1.5 Padding vs margin, gravity vs layout_gravity

Attributes that start with **`layout_`** are read by the **parent**: "where and how big should you put me". All other attributes are read by the **View itself**.

```
         margin (layout_margin): space OUTSIDE, read by the parent
   ┌───────────────────────────────┐
   │ ┌───────────────────────────┐ │
   │ │  padding: space INSIDE    │ │
   │ │   ┌───────────────────┐   │ │
   │ │   │     content       │   │ │
   │ │   └───────────────────┘   │ │
   │ │        background         │ │
   │ └───────────────────────────┘ │
   └───────────────────────────────┘
```

| Attribute | Who reads it | Meaning |
|---|---|---|
| `android:padding` | the View | space between my edge and my content (the background fills it) |
| `android:layout_margin` | the parent | space around me, outside my background |
| `android:gravity` | the View | where **my content** goes inside me (text in a TextView, children in a LinearLayout) |
| `android:layout_gravity` | the parent | where **I** go inside my parent |

Section 1 of the XML screen shows both: the LinearLayout has `gravity="center_horizontal"` so all children are centred, and one child has `layout_gravity="end"` to sit on the right instead.

### 1.6 Common views

| View | What it's for | Key attributes |
|---|---|---|
| `TextView` | Show text | `text`, `textSize` (sp), `textColor`, `textStyle`, `maxLines`, `ellipsize` |
| `EditText` | Let the user type | `hint`, `inputType` (text, number, email, password ...) |
| `Button` | Something to tap | `text`, then `setOnClickListener` in Kotlin |
| `ImageView` | Show an image | `src`, `scaleType` (fitCenter, centerCrop ...), `contentDescription` |
| `CheckBox`, `Switch`, `RadioButton` | On/off choices | `checked`, `setOnCheckedChangeListener` |
| `ProgressBar` | Loading spinner or bar | `indeterminate`, `progress` |
| `ScrollView` | Scroll **one** child that's taller than the screen | can only hold a single child |
| `RecyclerView` | Long or endless lists, only creates the rows you can see | needs an Adapter and a ViewHolder |

`ImageView` needs a `contentDescription` (or `@null` if it's decorative) so screen readers like TalkBack can describe it.

### 1.7 Layouts (ViewGroups)

#### LinearLayout: one direction

Stacks children in a line, `vertical` (top to bottom) or `horizontal` (left to right). The simplest layout and the one you'll use most for small groups.

```xml
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal">

    <!-- width 0dp + weight: share the width 1 : 2 : 1 -->
    <TextView android:layout_width="0dp" android:layout_weight="1" ... />
    <TextView android:layout_width="0dp" android:layout_weight="2" ... />
    <TextView android:layout_width="0dp" android:layout_weight="1" ... />
</LinearLayout>
```

**`layout_weight`**: the LinearLayout first gives every child the size it asks for. The space that's left is then shared out by weight. Set the size to `0dp` in the weighted direction so the share is exact. A single child with `weight=1` simply takes all the spare space, which is how you push a button to the end of a row (section 6 of the XML screen).

#### FrameLayout: on top of each other

Draws all children in the same spot, the last child on top. Each child picks its corner with `layout_gravity`. Used for overlays: a badge on an avatar, a loading spinner over content, a play button over a video thumbnail.

```xml
<FrameLayout android:layout_width="wrap_content" android:layout_height="wrap_content">
    <ImageView android:layout_width="64dp" android:layout_height="64dp" ... />
    <TextView  android:layout_gravity="top|end" android:text="3" ... />   <!-- badge -->
</FrameLayout>
```

#### RelativeLayout: next to each other

Each child is positioned compared to the parent (`alignParentEnd`, `centerVertical`) or to a sibling by id (`toEndOf`, `below`, `alignStart`). It's older: you'll find it in existing code, but use ConstraintLayout for new XML.

```xml
<RelativeLayout ...>
    <ImageView android:id="@+id/avatar" android:layout_alignParentStart="true" ... />
    <TextView  android:id="@+id/name"   android:layout_toEndOf="@id/avatar" ... />
    <TextView  android:layout_below="@id/name" android:layout_alignStart="@id/name" ... />
</RelativeLayout>
```

#### ConstraintLayout: pins and springs

The most powerful XML layout, and the default in Android Studio's templates. Each child is **constrained** (pinned) to the parent or to other children, with attributes named `layout_constraint<MySide>_to<OtherSide>Of`.

```xml
<androidx.constraintlayout.widget.ConstraintLayout ...>

    <ImageView
        android:id="@+id/avatar"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" ... />

    <TextView
        android:id="@+id/name"
        android:layout_width="0dp"
        app:layout_constraintStart_toEndOf="@id/avatar"
        app:layout_constraintEnd_toStartOf="@id/kd"
        app:layout_constraintTop_toTopOf="@id/avatar" ... />

    <TextView
        android:id="@+id/kd"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="@id/avatar" ... />
</androidx.constraintlayout.widget.ConstraintLayout>
```

Rules to remember:

- Every child needs **at least one horizontal and one vertical constraint**. Without them it jumps to the top-left corner at runtime, even if it looked right in the editor.
- `layout_width="0dp"` means **match constraints**: stretch between whatever my start and end are pinned to. That's how `name` fills the gap between the avatar and the K/D.
- Pinning both sides (start *and* end) to things centres the view between them.
- A **chain** is a group of views pinned to each other in both directions. Three stats with `0dp` width in a chain share the width equally, like `layout_weight`. `chainStyle="packed"` groups them tightly together instead (the name + role in the card).
- Everything is in **one flat ViewGroup**, with no nesting. That's what made ConstraintLayout fast for complex screens (see 1.9).

#### Others you'll see

- `GridLayout`: rows and columns of cells.
- `CoordinatorLayout`: coordinates scrolling effects, like a toolbar that collapses when you scroll.
- `RecyclerView` + `LinearLayoutManager` / `GridLayoutManager`: lists and grids.

### 1.8 Talking to views from Kotlin

XML only describes **what** is on screen. Behaviour, like "when this button is tapped, change that text", is written in Kotlin. To change a View you first need a reference to it, using its id.

**Ids:** `android:id="@+id/lock_in_button"` creates the id. The `+` means "create it if it doesn't exist". Android generates `R.id.lock_in_button`, a number that names this View.

**The old way: `findViewById`**

```kotlin
val kdText = findViewById<TextView>(R.id.card_kd)
kdText.text = "K/D 2.00"
```

It works, but you have to give the right type yourself. A wrong id or type compiles fine and only crashes when the app runs.

**The modern way: ViewBinding**

Turn it on in `app/build.gradle.kts`:

```kotlin
android {
    buildFeatures {
        viewBinding = true
    }
}
```

Android then generates a class for each layout file. `activity_views.xml` becomes `ActivityViewsBinding`, with a typed field for every View that has an id (`lock_in_button` becomes `lockInButton`):

```kotlin
class ViewsActivity : ComponentActivity() {
    private lateinit var binding: ActivityViewsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.lockInButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            binding.resultText.text = if (name.isEmpty()) "Type a name first" else "Locked in: $name"
        }
    }
}
```

It's typed, can't point at a View from a different layout, and any mistake fails at build time. Prefer it over `findViewById`. `ViewsActivity.kt` shows both.

**Views are imperative.** Nothing updates on its own: to change the screen you call a setter on the View object (`text = ...`, `visibility = View.GONE`, `isEnabled = false`). Compose works the other way round (Part 3).

### 1.9 How Views get measured and drawn

Every time the screen needs to update, Android walks the view tree in three passes:

```
1. measure   parent → children:  "you may be at most 360dp wide"
             children → parent:  "then I'll be 120 x 40"
2. layout    parent → children:  "your top-left corner is at (16, 8)"
3. draw      each View paints itself, parents before children
```

Some layouts measure their children **more than once**. A `LinearLayout` with weights measures children twice, a `RelativeLayout` always measures twice. Nest a few of those inside each other, and the passes multiply: 2 × 2 × 2 = 8 measures for the deepest View. That's why Views code tries to keep the tree **flat**, and why `ConstraintLayout` (one flat level) became the standard for complex screens.

Tips that follow from this:

- Avoid deep nesting of weighted LinearLayouts and RelativeLayouts.
- Don't put a `ScrollView` around a `RecyclerView`: the RecyclerView would have to create every row.
- `visibility="gone"` removes a View from layout, `invisible` hides it but keeps its space.

### 1.10 Resources and styles

XML Views lean on **resources**, files in `res/` that Android gives an id:

| Folder | Holds | Used as |
|---|---|---|
| `res/layout/` | layout XML files | `R.layout.activity_views` |
| `res/values/colors.xml` | colours | `@color/red` |
| `res/values/strings.xml` | text (and translations) | `@string/app_name` |
| `res/values/styles.xml` | styles, themes | `@style/Tile` |
| `res/drawable/` | images and shapes | `@drawable/bg_circle` |

A **style** is a named group of attributes, so you don't repeat them on every View:

```xml
<style name="Tile">
    <item name="android:background">@drawable/bg_tile</item>
    <item name="android:paddingHorizontal">12dp</item>
    <item name="android:textStyle">bold</item>
</style>

<TextView style="@style/Tile" android:backgroundTint="@color/red" android:text="Jett" />
```

Attributes on the View override the style. The Compose version of a style is just a reusable function, like `Tile()` in `demos/Common.kt`.

In a real app, put text in `strings.xml` instead of writing it in the layout, so it can be translated. This demo writes it inline to keep everything in one file.

---

## Part 2: Compose layouts

### 2.1 How Compose lays things out

Same idea as Views (1.9), but in a **single pass**: each child is measured **once**. So nesting Rows and Columns is cheap, and you don't need a "flat" layout to be fast.

```
          Parent
   ┌────────┴─────────┐
   │ 1. "You may be 0..360dp wide"     constraints go DOWN
   ▼
  Child measures itself
   │ 2. "I am 120 x 40"                size comes back UP
   ▼
          Parent
     3. "Then you go at (16, 8)"       parent PLACES the child
```

A child never chooses its own position. It only asks for a size. The parent does the placing. That's why `align()` and `weight()` only exist inside a specific parent.

### 2.2 The three building blocks

```
Column              Row                  Box
┌───────┐          ┌───┬───┬───┐        ┌─────────┐
│ A     │          │ A │ B │ C │        │ A ┌───┐ │
├───────┤          └───┴───┴───┘        │   │ B │ │   B is drawn over A
│ B     │                               │   └───┘ │   (last child = on top)
├───────┤                               └─────────┘
│ C     │
└───────┘
```

```kotlin
Column {            // top to bottom          (XML: LinearLayout vertical)
    Text("Jett")
    Text("Sova")
}

Row {               // left to right          (XML: LinearLayout horizontal)
    Text("Ascent")
    Text("Bind")
}

Box {               // on top of each other   (XML: FrameLayout)
    Image(...)
    Text("NEW", Modifier.align(Alignment.TopEnd))
}
```

### 2.3 Arrangement vs Alignment

Every Row and Column has two axes:

| | Main axis (the direction it stacks) | Cross axis (the other one) |
|---|---|---|
| **Column** | vertical → `verticalArrangement` | horizontal → `horizontalAlignment` |
| **Row** | horizontal → `horizontalArrangement` | vertical → `verticalAlignment` |

- **Arrangement** spreads children along the main axis: `Top`/`Start`, `Center`, `Bottom`/`End`, `SpaceBetween`, `SpaceAround`, `SpaceEvenly`, `spacedBy(8.dp)`.
- **Alignment** lines children up on the cross axis: `Start`, `CenterHorizontally`, `End` (Column) or `Top`, `CenterVertically`, `Bottom` (Row).

```kotlin
Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,   // spread out left → right
    verticalAlignment = Alignment.CenterVertically,     // line up on the centre line
) { ... }
```

Arrangement only has a visible effect when there's **spare space**. A Column that wraps its content has no spare height, so `SpaceBetween` does nothing. Give it a height or `fillMaxHeight()` first.

### 2.4 Modifier, and why order matters

A `Modifier` changes one element: its size, padding, background, border, clicks. You chain them, and they apply **in order, left to right**. Each one wraps everything after it.

```kotlin
Text("Margin",  Modifier.padding(16.dp).background(Red))  // empty space, THEN red  → acts like a margin
Text("Padding", Modifier.background(Red).padding(16.dp))  // red, THEN space inside → normal padding
```

Compose has **no margin**. Padding before the background *is* the margin.

```kotlin
Modifier                         // nothing = wrap the content (the default)
Modifier.size(48.dp)             // exact width and height
Modifier.width(200.dp)
Modifier.fillMaxWidth()          // as wide as the parent allows
Modifier.fillMaxWidth(0.5f)      // half of that
Modifier.fillMaxSize()           // all width and height
```

Any composable you write should take `modifier: Modifier = Modifier` and apply it to its outer element, so whoever uses it can size and place it (see `Tile` and `AgentCard`).

### 2.5 Weight: sharing the leftover space

`Modifier.weight()` only exists inside a `Row` or `Column`. The parent measures the children **without** weight first. The space that's left is split between the weighted ones, in proportion. Same as `layout_weight` in a LinearLayout.

```kotlin
Row {
    Icon(..., Modifier.size(48.dp))         // fixed: measured first
    Text("Name", Modifier.weight(1f))       // gets ALL the remaining width
    Text("K/D")                             // fixed: pushed to the right edge
}

Row {
    Text("Score")
    Spacer(Modifier.weight(1f))  // invisible, eats the gap
    Text("Settings")             // ends up on the far right
}
```

### 2.6 Lazy lists

`Column` + `verticalScroll` builds **every** child immediately: fine for a few, slow for hundreds. `LazyColumn` and `LazyRow` only build the items on screen and recycle them as you scroll. It's `RecyclerView` without the Adapter and ViewHolder.

```kotlin
LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    item { Text("Header") }                          // a single item
    items(agents, key = { it.name }) { agent ->      // one item per agent
        AgentCard(agent)
    }
}
```

- `key` gives each item a stable id, so the right state stays with the right row when the list changes.
- **Never** put a `LazyColumn` inside a `Column` with `verticalScroll`. Both scroll vertically, and the app crashes ("infinite height constraints"). Same rule as `RecyclerView` in a `ScrollView`. A `LazyRow` inside a `LazyColumn` is fine.

### 2.7 Putting it together: the agent card

```
Column  (surface background, rounded corners, padding 12)
├── Row  (verticalAlignment = CenterVertically)
│   ├── Box     48dp circle, first letter in the Center
│   ├── Spacer  12dp
│   ├── Column  weight(1f)       ← takes all spare width
│   │   ├── Text  "Jett"
│   │   └── Text  "Duelist"
│   └── Text   "K/D 2.00"        ← pushed to the right by the weight
├── Spacer 10dp
└── Row  (spacedBy 8dp)
    ├── Stat Kills    weight(1f) ┐
    ├── Stat Deaths   weight(1f) ├ three equal boxes
    └── Stat Assists  weight(1f) ┘
```

Compare with the ConstraintLayout version in 1.7: same card, but Compose nests Rows and Columns where ConstraintLayout pins everything in one flat level. Code: `AgentCard()` in `demos/ListsAndCard.kt`, and section 5 of `res/layout/activity_views.xml`.

---

## Part 3: Views vs Compose

### Two ways of thinking

**Views are imperative.** You build the tree once, then *tell* each View what to change:

```kotlin
binding.lockInButton.setOnClickListener {
    binding.resultText.text = "Locked in: Jett"   // find the view, change it
}
```

**Compose is declarative.** You *describe* what the screen looks like for the current state. When the state changes, Compose calls your function again and updates what's different:

```kotlin
var lockedIn by remember { mutableStateOf<String?>(null) }

Text(if (lockedIn == null) "No agent locked in yet" else "Locked in: $lockedIn")
Button(onClick = { lockedIn = "Jett" }) { Text("Lock in") }
```

No ids, no `findViewById`, no setters. You change `lockedIn`, and the Text updates itself.

### The same thing in both

| Views (XML) | Compose |
|---|---|
| `LinearLayout` vertical | `Column` |
| `LinearLayout` horizontal | `Row` |
| `FrameLayout` | `Box` |
| `RelativeLayout` / `ConstraintLayout` | nested `Row` / `Column` / `Box` (or `ConstraintLayout` from a separate library) |
| `ScrollView` | `Column(Modifier.verticalScroll(rememberScrollState()))` |
| `RecyclerView` + Adapter + ViewHolder | `LazyColumn` / `LazyRow` |
| `TextView` | `Text` |
| `EditText` | `TextField` / `OutlinedTextField` |
| `Button` | `Button` |
| `ImageView` | `Image` |
| `layout_width="wrap_content"` | nothing, it's the default |
| `layout_width="match_parent"` | `Modifier.fillMaxWidth()` |
| `layout_width="48dp"` | `Modifier.width(48.dp)` |
| `layout_weight="1"` + `0dp` | `Modifier.weight(1f)` |
| `gravity` | `horizontalAlignment` / `verticalAlignment` / `contentAlignment` |
| `layout_gravity` | `Modifier.align(...)` |
| `layout_margin` | `Modifier.padding()` **before** `background()` |
| `padding` | `Modifier.padding()` **after** `background()` |
| `visibility="gone"` | `if (show) { ... }` |
| `style="@style/Tile"` | a function: `Tile(...)` |
| `setOnClickListener { }` | `onClick = { }` or `Modifier.clickable { }` |
| `findViewById` / ViewBinding | not needed |

### Which one to use

- **New screens and new apps:** Compose. It's what Google recommends today and what new libraries are built for.
- **Existing apps:** you'll often find XML Views, and you need to read them. Both can live in the same app, like here: a Compose screen can open an XML Activity, `ComposeView` puts Compose inside an XML layout, and `AndroidView` puts a View inside Compose.
- **Learning:** the layout ideas are the same in both: a parent measures and places its children, rows and columns, stacking, weights, padding vs margin. Learn them once and you can read either.

---

## Try it yourself

**Views (`res/layout/activity_views.xml`)**

1. In section 1, change `layout_gravity="end"` to `center`, then remove it. What happens?
2. In section 2, change the middle weight from `2` to `0`, and set its `layout_width` back to `wrap_content`.
3. In the ConstraintLayout card, delete `app:layout_constraintTop_toTopOf="parent"` from `card_avatar` and run the app. (Android Studio will also warn you.)
4. Open `activity_views.xml` in Android Studio and switch to the **Design** view. Drag the constraint handles and watch the XML change.

**Compose (`demos/*.kt`)**

5. In `RowDemo`, change `Arrangement.SpaceEvenly` to `SpaceBetween`, then `SpaceAround`. Look at the edges.
6. In the "Order matters" examples, add `.border(2.dp, Teal)` at different places in the chain.
7. In `AgentCard`, remove `Modifier.weight(1f)` from the name Column. Where does the K/D go?
8. Wrap the `LazyColumn` in `LazyListDemo` with `Column(Modifier.verticalScroll(rememberScrollState()))` and watch it crash. Then undo it.
9. Open any demo file in Android Studio, switch to **Split** view, and use the `@Preview`s to see changes without running the app.

**Both**

10. Add a fourth stat ("ACS") to the agent card in Compose **and** in XML. Which one was less work?

## Run

Open `01_layout` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. The app runs on Android 7.0 (API 24) and newer.
