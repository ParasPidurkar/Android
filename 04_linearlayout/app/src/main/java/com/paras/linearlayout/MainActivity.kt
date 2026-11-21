package com.paras.linearlayout

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.core.view.children
import com.paras.linearlayout.databinding.ActivityMainBinding

/**
 * res/layout/activity_main.xml = WHAT is on screen (sections 1-7 are pure XML)
 * this file                    = the playground in section 8, plus the avatar clipping
 */
class MainActivity : ComponentActivity() {

    // ViewBinding: generated from activity_main.xml, one typed field per view with an id.
    // (02_imageview/MainActivity.kt explains this line in depth.)
    private lateinit var binding: ActivityMainBinding

    // The gravity values the "Gravity" button cycles through, with a readable name
    private val gravities = listOf(
        Gravity.TOP or Gravity.START to "top|start (default)",
        Gravity.CENTER to "center",
        Gravity.BOTTOM or Gravity.END to "bottom|end",
        Gravity.CENTER_HORIZONTAL to "center_horizontal",
        Gravity.CENTER_VERTICAL to "center_vertical",
    )
    private var gravityIndex = 0

    private var useWeights = false

    // Colours given to children added with "Add child"
    private val blockColors = listOf(R.color.red, R.color.teal, R.color.gold, R.color.sand, R.color.muted)
    private var addedCount = 3 // the XML already has children 1, 2, 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Section 7: cut the avatar to its circle background (see 02_imageview, section 6)
        binding.rowAvatar.clipToOutline = true

        setUpPlayground()
    }

    private fun setUpPlayground() {
        val box = binding.playground

        binding.orientationButton.setOnClickListener {
            // android:orientation in XML
            box.orientation =
                if (box.orientation == LinearLayout.HORIZONTAL) LinearLayout.VERTICAL
                else LinearLayout.HORIZONTAL
            // Weight works along the orientation, so the children's sizes must flip too
            applyWeights()
            updateInfo()
        }

        binding.gravityButton.setOnClickListener {
            gravityIndex = (gravityIndex + 1) % gravities.size
            // android:gravity in XML: moves ALL the children as one group
            box.gravity = gravities[gravityIndex].first
            updateInfo()
        }

        binding.weightButton.setOnClickListener {
            useWeights = !useWeights
            applyWeights()
            updateInfo()
        }

        binding.addButton.setOnClickListener {
            addedCount++
            box.addView(newBlock(addedCount)) // addView = add a child at the end
            applyWeights()
            updateInfo()
        }

        binding.removeButton.setOnClickListener {
            if (box.childCount > 0) {
                box.removeViewAt(box.childCount - 1)
                addedCount = box.childCount
            }
            updateInfo()
        }

        updateInfo()
    }

    /**
     * layout_width / layout_height / layout_weight belong to the child's LinearLayout.LayoutParams:
     * rules the PARENT reads when it lays the children out (same idea as layout_gravity in 03_framelayout).
     *
     * Weights ON : size along the orientation = 0dp, weight = 1   -> equal shares of the space
     * Weights OFF: wrap_content, weight = 0                       -> each child is its natural size
     */
    private fun applyWeights() {
        val horizontal = binding.playground.orientation == LinearLayout.HORIZONTAL
        binding.playground.children.forEach { child ->
            val params = child.layoutParams as LinearLayout.LayoutParams
            val size = if (useWeights) 0 else ViewGroup.LayoutParams.WRAP_CONTENT
            if (horizontal) {
                params.width = size
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT
            } else {
                params.width = ViewGroup.LayoutParams.WRAP_CONTENT
                params.height = size
            }
            params.weight = if (useWeights) 1f else 0f
            child.layoutParams = params // assigning it back makes the parent lay out again
        }
    }

    /** Builds the same kind of TextView as style="@style/Block" in the XML, but in code. */
    private fun newBlock(number: Int): TextView {
        // The 4th constructor argument applies a style's VIEW attributes (background, padding, text ...).
        // It does NOT apply android:layout_* items: those are LayoutParams, set separately below.
        val block = TextView(this, null, 0, R.style.Block)
        block.text = number.toString()
        val color = ContextCompat.getColor(this, blockColors[(number - 1) % blockColors.size])
        block.backgroundTintList = ColorStateList.valueOf(color)
        block.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        return block
    }

    private fun updateInfo() {
        val box = binding.playground
        val orientation = if (box.orientation == LinearLayout.HORIZONTAL) "horizontal" else "vertical"
        binding.playgroundInfo.text = buildString {
            appendLine("orientation = $orientation")
            appendLine("gravity     = ${gravities[gravityIndex].second}")
            appendLine("weights     = ${if (useWeights) "0dp + weight 1 each" else "wrap_content, no weight"}")
            append("children    = ${box.childCount}")
        }
    }
}
