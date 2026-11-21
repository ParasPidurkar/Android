package com.paras.framelayout

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import com.paras.framelayout.databinding.ActivityMainBinding

/**
 * res/layout/activity_main.xml = WHAT is on screen (all the FrameLayouts)
 * this file                    = what they DO (bringToFront, foreground swap, moving a child, loading overlay)
 */
class MainActivity : ComponentActivity() {

    // ViewBinding: generated from activity_main.xml, one typed field per view with an id.
    // (02_imageview/MainActivity.kt explains this line in depth.)
    private lateinit var binding: ActivityMainBinding

    // The 9 spots the "Move badge" button cycles through, with a readable name for each
    private val gravities = listOf(
        Gravity.TOP or Gravity.START to "top|start",
        Gravity.TOP or Gravity.CENTER_HORIZONTAL to "top|center_horizontal",
        Gravity.TOP or Gravity.END to "top|end",
        Gravity.CENTER_VERTICAL or Gravity.END to "center_vertical|end",
        Gravity.BOTTOM or Gravity.END to "bottom|end",
        Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL to "bottom|center_horizontal",
        Gravity.BOTTOM or Gravity.START to "bottom|start",
        Gravity.CENTER_VERTICAL or Gravity.START to "center_vertical|start",
        Gravity.CENTER to "center",
    )
    private var gravityIndex = 0

    private var locked = true

    // Hides the loading overlay. Kept as a field so we can cancel it in onDestroy.
    private val hideLoading = Runnable { setLoading(false) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Section 5: cut the avatar to its circle background (see 02_imageview, section 6)
        binding.avatarImage.clipToOutline = true

        setUpStacking()
        setUpForeground()
        setUpPlayground()
    }

    // ---------------------------------------------------------------------------------------
    // Section 1: draw order = child order. bringToFront() moves a child to the END of the
    // FrameLayout's child list, so it's drawn last = on top.
    // ---------------------------------------------------------------------------------------
    private fun setUpStacking() {
        val squares = listOf(binding.squareA, binding.squareB, binding.squareC)
        squares.forEach { square ->
            square.setOnClickListener {
                square.bringToFront()
                updateStackInfo()
            }
        }
        updateStackInfo()
    }

    private fun updateStackInfo() {
        val frame = binding.stackFrame
        // Read the children in their current order: index 0 is drawn first (bottom)
        val order = (0 until frame.childCount).map { (frame.getChildAt(it) as TextView).text }
        binding.stackInfo.text = "child order (bottom -> top): ${order.joinToString(" , ")}"
    }

    // ---------------------------------------------------------------------------------------
    // Section 7: foreground is drawn on top of every child. Swap it from code.
    // ---------------------------------------------------------------------------------------
    private fun setUpForeground() {
        binding.lockableCard.setOnClickListener {
            locked = !locked
            binding.lockableCard.foreground = if (locked) {
                ContextCompat.getDrawable(this, R.drawable.fg_locked)
            } else {
                // The standard touch ripple from the theme (same as ?android:attr/selectableItemBackground in XML)
                val attrs = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
                attrs.getDrawable(0).also { attrs.recycle() }
            }
            updateLockInfo()
        }
        updateLockInfo()
    }

    private fun updateLockInfo() {
        binding.lockInfo.text =
            if (locked) "foreground = fg_locked (dark layer over everything)"
            else "foreground = selectableItemBackground (tap: ripple on top)"
    }

    // ---------------------------------------------------------------------------------------
    // Section 8: playground
    // ---------------------------------------------------------------------------------------
    private fun setUpPlayground() {
        binding.moveButton.setOnClickListener {
            gravityIndex = (gravityIndex + 1) % gravities.size
            moveBadge()
        }
        binding.loadingButton.setOnClickListener {
            setLoading(true)
            // Pretend some work takes 2 seconds, then hide the overlay
            binding.loadingOverlay.postDelayed(hideLoading, 2000)
        }
        moveBadge()
    }

    private fun moveBadge() {
        val (gravity, name) = gravities[gravityIndex]

        // layout_gravity is NOT a property of the badge itself. It's a "layout param": a rule
        // the PARENT (FrameLayout) reads when placing the child. So we change the child's
        // FrameLayout.LayoutParams, then assign them back so the parent lays out again.
        val params = binding.movingBadge.layoutParams as FrameLayout.LayoutParams
        params.gravity = gravity
        binding.movingBadge.layoutParams = params // triggers requestLayout()

        binding.playgroundInfo.text = "layout_gravity = $name"
    }

    private fun setLoading(show: Boolean) {
        // VISIBLE = drawn and takes touches. GONE = not drawn, takes no space, gets no touches.
        binding.loadingOverlay.visibility = if (show) View.VISIBLE else View.GONE
        binding.loadingButton.isEnabled = !show
        binding.loadingButton.text = if (show) "Loading…" else "Show loading"
    }

    override fun onDestroy() {
        // Don't let a pending postDelayed run after the screen is gone
        binding.loadingOverlay.removeCallbacks(hideLoading)
        super.onDestroy()
    }
}
