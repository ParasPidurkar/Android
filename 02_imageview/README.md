# 02 · ImageView in Android (XML)

An `ImageView` is the View that shows a picture. The picture itself is a **Drawable**: a PNG/JPG/WebP in `res/drawable`, a vector (`.xml`), a shape, or a Bitmap you loaded from somewhere.

This project is XML Views only (no Compose). Everything is on one scrolling screen, numbered to match the sections below.

| File | What's in it |
|---|---|
| `app/src/main/res/layout/activity_main.xml` | All the ImageViews, sections 1–7 |
| `app/src/main/java/com/paras/imageview/MainActivity.kt` | `clipToOutline` and the playground buttons |
| `app/src/main/res/drawable/img_map.xml` | The wide 240dp × 135dp picture used for the scaleType demos |
| `app/src/main/res/drawable/ic_*.xml` | Small 24dp white icons (white so they can be tinted) |
| `app/src/main/res/values/styles.xml` | Reusable styles, e.g. `ScaleImage` for every scaleType cell |

All images are vector drawables, so the project has no binary image files.

---

## 1. The basics

```xml
<ImageView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:src="@drawable/img_map"
    android:contentDescription="@string/cd_map" />
```

- **`android:src`**: the image to show. `@drawable/img_map` means `res/drawable/img_map.xml` (or `.png`, `.webp` …, you never write the extension).
- **`wrap_content`**: the view becomes the image's **intrinsic size**. For a vector that's its `android:width`/`android:height`; for a PNG it's the pixel size divided by the screen density folder it's in (`drawable-xxhdpi` etc.).
- **`android:contentDescription`**: what TalkBack reads aloud. Describe what the image *means*. For purely decorative images use `@null` so TalkBack skips them. Lint warns when this is missing.

## 2. scaleType

When the ImageView's box isn't the same shape as the image, `scaleType` decides what happens. The app shows all eight side by side with the same image and box.

| scaleType | Scales? | Keeps aspect ratio? | Fills the box? | Result |
|---|---|---|---|---|
| `fitCenter` (default) | up or down | yes | no | Whole image visible, centred, empty bands |
| `centerCrop` | up or down | yes | **yes** | Box full, edges cropped. Most used for photos |
| `fitXY` | up or down | **no** | yes | Stretched/squashed. Rarely what you want |
| `center` | **no** | yes | no | Original size, centred. Cropped if bigger than the box |
| `centerInside` | **down only** | yes | no | Like `fitCenter`, but never enlarges a small image |
| `fitStart` / `fitEnd` | up or down | yes | no | Like `fitCenter`, aligned to top/left or bottom/right |
| `matrix` | whatever you set | – | – | Drawn at top-left using a `Matrix` you supply in code |

Rule of thumb: **photos and thumbnails → `centerCrop`**, **icons and logos → `fitCenter`**.

Watch the corner squares in `img_map`: if a scaleType hides them, it cropped the image.

## 3. adjustViewBounds

```xml
<ImageView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:adjustViewBounds="true"
    android:src="@drawable/img_map" />
```

Without `adjustViewBounds`, a full-width image with `wrap_content` height keeps the image's original height, so you get an empty band (or overflow). With it set to `true`, the ImageView resizes its height to match the image's aspect ratio. This is the standard way to show a full-width banner/photo.

## 4. src vs background

Every View has a `background`. ImageView adds `src`.

- `src` is the **content**: it obeys `scaleType`, `tint`, padding.
- `background` is always **stretched to the full view bounds**, ignoring `scaleType`.

You can use both: the background draws first, `src` on top. Section 6 uses a background as a frame/shape and `src` as the picture.

## 5. tint and alpha

```xml
<ImageView android:src="@drawable/ic_star" android:tint="@color/red" />
```

- **`android:tint`** recolours the image. One white icon file can become any colour, so you don't need `ic_star_red`, `ic_star_blue` … In Kotlin: `imageView.imageTintList = ColorStateList.valueOf(color)`, set it to `null` to remove.
- **`android:alpha`** (0.0–1.0) makes the whole view see-through. Works on any View, not just ImageView.

## 6. Rounded corners and circles

ImageView has no `cornerRadius` attribute. The plain-Android way:

1. Give it a shape background (`bg_rounded.xml` or the oval `bg_circle.xml`).
2. Turn on clipping to that shape's outline:

```kotlin
binding.circleImage.clipToOutline = true
```

There's an XML attribute `android:clipToOutline` too, but only from API 31, so this project sets it in code (works from API 21). Use `scaleType="centerCrop"` so the picture fills the shape.

In bigger apps you'll often see `ShapeableImageView` from the Material Components library, or an image-loading library doing the rounding instead.

The third image in this section shows another common trick: a small tinted icon with `padding` inside a coloured circle background. Padding shrinks the area `src` is drawn in, but the background still fills the whole view.

## 7. Changing an ImageView from Kotlin

Each XML attribute has a Kotlin setter. The playground buttons use these:

| XML | Kotlin |
|---|---|
| `android:src="@drawable/x"` | `imageView.setImageResource(R.drawable.x)` |
| `android:scaleType="centerCrop"` | `imageView.scaleType = ImageView.ScaleType.CENTER_CROP` |
| `android:tint="@color/red"` | `imageView.imageTintList = ColorStateList.valueOf(...)` |
| `android:alpha="0.5"` | `imageView.alpha = 0.5f` |
| `android:rotation="90"` | `imageView.rotation = 90f` |
| `android:contentDescription` | `imageView.contentDescription = "..."` |

Other ways to set the picture: `setImageDrawable(drawable)`, `setImageBitmap(bitmap)`, `setImageURI(uri)`.

Try "Next image" until you reach a 24dp icon, then "Next scaleType" to `CENTER`: the icon stays tiny because `center` never scales.

---

## Images from the internet

`ImageView` can't download a URL by itself. Real apps use a library that downloads, caches and decodes off the main thread, for example **Coil** or **Glide**:

```kotlin
// Coil: implementation("io.coil-kt:coil:2.7.0")
imageView.load("https://example.com/agent.png") {
    placeholder(R.drawable.ic_star)
    crossfade(true)
}
```

(Also needs `<uses-permission android:name="android.permission.INTERNET" />` in the manifest.) Not included in this project, to keep it dependency-free.

## Try it yourself

1. Change the cell height in the `ScaleImage` style from `120dp` to `60dp`. Which scaleTypes now look different?
2. Replace `img_map` with a real photo: drop `photo.jpg` into `res/drawable/` and use `@drawable/photo`.
3. Make the circle in section 6 a rounded square by switching its background to `bg_rounded`.
4. Add a "Reset" button to the playground that sets rotation, alpha, tint and scaleType back to defaults.

## Run

Open `02_imageview` in Android Studio and press **Run**, or from a terminal:

```
./gradlew installDebug
```

Requirements: Android Studio with SDK 34. Runs on Android 7.0 (API 24) and newer.
