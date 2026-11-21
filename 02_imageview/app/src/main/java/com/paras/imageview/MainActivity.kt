package com.paras.imageview

import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.paras.imageview.databinding.ActivityMainBinding

/**
 * res/layout/activity_main.xml = WHAT is on screen (all the ImageViews)
 * this file                    = what they DO (clipping, and the playground buttons)
 */
class MainActivity : ComponentActivity() {

    /*
     * ======================================================================================
     *  private lateinit var binding: ActivityMainBinding
     * ======================================================================================
     *
     *  WHAT IT IS
     *  ----------
     *  `binding` is our handle to every view in activity_main.xml, with the right type and
     *  checked when you build. Through it we write `binding.playgroundImage` instead of
     *  `findViewById<ImageView>(R.id.playground_image)`.
     *
     *  WHERE ActivityMainBinding COMES FROM
     *  ------------------------------------
     *  We never wrote this class. Because app/build.gradle.kts has
     *
     *      buildFeatures { viewBinding = true }
     *
     *  the Android Gradle Plugin reads every XML file in res/layout/ at build time and GENERATES
     *  one Java class per layout, in:
     *      app/build/generated/data_binding_base_class_source_out/debug/out/com/paras/imageview/databinding/
     *
     *  Naming rule: layout file name in snake_case -> PascalCase + "Binding"
     *      activity_main.xml  ->  ActivityMainBinding
     *      item_agent_row.xml ->  ItemAgentRowBinding
     *
     *  WHAT IS INSIDE THE GENERATED CLASS (simplified)
     *  -----------------------------------------------
     *      public final class ActivityMainBinding implements ViewBinding {
     *          private final ScrollView rootView;
     *          public final ImageView basicImage;        // from android:id="@+id/basic_image"
     *          public final ImageView roundedImage;      // from @+id/rounded_image
     *          public final ImageView circleImage;       // from @+id/circle_image
     *          public final ImageView playgroundImage;   // from @+id/playground_image
     *          public final TextView  playgroundInfo;    // from @+id/playground_info
     *          public final Button    nextImageButton;   // from @+id/next_image_button
     *          ...
     *          public ScrollView getRoot() { return rootView; }   // the top tag of the XML
     *
     *          public static ActivityMainBinding inflate(LayoutInflater inflater) {
     *              View root = inflater.inflate(R.layout.activity_main, null, false);
     *              return bind(root);   // bind() does the findViewById calls for us, once
     *          }
     *      }
     *
     *  - Only views WITH an android:id get a field. The scaleType ImageViews in section 2 have
     *    no id, so there is no binding field for them (we never need to touch them from code).
     *  - id names are converted to camelCase: next_image_button -> nextImageButton.
     *  - Each field has the EXACT type from the XML (ImageView, Button, TextView ...),
     *    so no casting is needed.
     *
     *  WHY NOT JUST findViewById?
     *  --------------------------
     *      val img = findViewById<ImageView>(R.id.playground_image)
     *
     *    1. Type safety: you choose the type yourself. Write <TextView> for an ImageView and it
     *       compiles fine, then crashes with ClassCastException when the app runs.
     *    2. Null safety: an id that exists in ANOTHER layout still compiles, but returns null at
     *       runtime -> NullPointerException. With binding, a missing view is simply not a field,
     *       so it's a compile error.
     *    3. Speed and less code: bind() looks every view up once; findViewById searches the
     *       view tree again on every call, and you repeat it for every view.
     *
     *  WHY EACH KEYWORD
     *  ----------------
     *  private   -> Only this Activity should touch its own views. Other classes shouldn't
     *               reach in and change our UI.
     *
     *  var       -> We assign it later (in onCreate), not where it's declared, so it can't be
     *               `val`. (A `val` must get its value immediately or in the constructor.)
     *
     *  lateinit  -> The problem: we can't create the binding when the Activity object is
     *               constructed, because `layoutInflater` needs a fully set-up Context, which
     *               only exists once Android calls onCreate(). So at construction time there
     *               is no value to give it yet.
     *
     *               Option A (without lateinit):
     *                   private var binding: ActivityMainBinding? = null
     *                   ...binding?.playgroundImage   or   binding!!.playgroundImage
     *               -> `?.` / `!!` everywhere, even though we KNOW it's set after onCreate.
     *
     *               Option B (lateinit):
     *                   private lateinit var binding: ActivityMainBinding
     *               -> "Trust me, I'll set this before I use it." The type stays non-null, so we
     *                  can write `binding.playgroundImage` directly.
     *
     *               If you DO use it before assigning it, Kotlin throws a clear error:
     *                   UninitializedPropertyAccessException: lateinit property binding has
     *                   not been initialized
     *               (lateinit only works with `var`, non-null types, and not with Int/Boolean
     *               etc. primitives.)
     *
     *  : ActivityMainBinding -> The type. Tells Kotlin which views (fields) exist on it.
     *
     *  HOW IT'S USED (see onCreate below)
     *  ----------------------------------
     *      binding = ActivityMainBinding.inflate(layoutInflater)   // 1. XML -> real View objects
     *      setContentView(binding.root)                             // 2. show the root (ScrollView)
     *      binding.playgroundImage.setImageResource(...)            // 3. use any view, fully typed
     *
     *  Common mistake: calling setContentView(R.layout.activity_main) AND inflating a binding.
     *  That inflates the layout TWICE: the screen shows one copy, `binding` points at the other
     *  (invisible) copy, and your changes "don't do anything". Always pass binding.root.
     *
     *  IN A FRAGMENT IT'S DIFFERENT
     *  ----------------------------
     *  A Fragment's views can be destroyed while the Fragment object lives on (e.g. on the back
     *  stack). Keeping a binding there leaks the old views, so fragments use a nullable
     *  `_binding` that is set to null in onDestroyView(). An Activity's views live exactly as
     *  long as the Activity, so lateinit is the simple, correct choice here.
     */
    private lateinit var binding: ActivityMainBinding

    // The images the "Next image" button cycles through: drawable + its description for TalkBack
    private val images = listOf(
        R.drawable.img_map to R.string.cd_map,
        R.drawable.ic_star to R.string.cd_star,
        R.drawable.ic_shield to R.string.cd_shield,
        R.drawable.ic_crosshair to R.string.cd_crosshair,
    )

    // Every ImageView.ScaleType you can set (MATRIX is skipped: it needs a Matrix set in code to be useful)
    private val scaleTypes = listOf(
        ImageView.ScaleType.FIT_CENTER,
        ImageView.ScaleType.CENTER_CROP,
        ImageView.ScaleType.FIT_XY,
        ImageView.ScaleType.CENTER,
        ImageView.ScaleType.CENTER_INSIDE,
        ImageView.ScaleType.FIT_START,
        ImageView.ScaleType.FIT_END,
    )

    private val tints = listOf(null, R.color.red, R.color.teal, R.color.gold)

    private var imageIndex = 0
    private var scaleIndex = 0
    private var tintIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Section 6: cut each image to the shape of its background (bg_rounded / bg_circle).
        // The XML attribute android:clipToOutline only exists on API 31+, the setter works from API 21.
        binding.roundedImage.clipToOutline = true
        binding.circleImage.clipToOutline = true

        setUpPlayground()
    }

    private fun setUpPlayground() {
        val image = binding.playgroundImage

        binding.nextImageButton.setOnClickListener {
            imageIndex = (imageIndex + 1) % images.size
            val (drawable, description) = images[imageIndex]
            showImage(image, drawable, description)
            updateInfo()
        }

        binding.nextScaleButton.setOnClickListener {
            scaleIndex = (scaleIndex + 1) % scaleTypes.size
            image.scaleType = scaleTypes[scaleIndex]
            updateInfo()
        }

        binding.tintButton.setOnClickListener {
            tintIndex = (tintIndex + 1) % tints.size
            // imageTintList = the Kotlin version of android:tint. null removes the tint.
            image.imageTintList = tints[tintIndex]?.let {
                ColorStateList.valueOf(ContextCompat.getColor(this, it))
            }
            updateInfo()
        }

        binding.rotateButton.setOnClickListener {
            // animate() smoothly changes a property instead of jumping to the new value
            image.animate().rotationBy(90f).setDuration(250).start()
        }

        binding.fadeButton.setOnClickListener {
            val target = if (image.alpha > 0.5f) 0.25f else 1f
            image.animate().alpha(target).setDuration(250).start()
        }

        updateInfo()
    }

    // setImageResource = the Kotlin version of android:src
    private fun showImage(view: ImageView, @DrawableRes drawable: Int, @StringRes description: Int) {
        view.setImageResource(drawable)
        view.contentDescription = getString(description)
    }

    private fun updateInfo() {
        val imageName = resources.getResourceEntryName(images[imageIndex].first)
        val tintName = tints[tintIndex]?.let { resources.getResourceEntryName(it) } ?: "none"
        binding.playgroundInfo.text =
            "src=$imageName  scaleType=${scaleTypes[scaleIndex].name}  tint=$tintName"
    }
}
