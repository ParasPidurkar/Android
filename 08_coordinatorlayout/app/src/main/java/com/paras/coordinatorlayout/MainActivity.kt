package com.paras.coordinatorlayout

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.snackbar.Snackbar
import com.paras.coordinatorlayout.databinding.ActivityMainBinding
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * res/layout/activity_main.xml = WHAT is on screen (the CoordinatorLayout and its 5 children)
 * this file                    = reading/changing the behaviors from code
 *
 * AppCompatActivity instead of ComponentActivity: Material Components are built on AppCompat.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding: generated from activity_main.xml, one typed field per view with an id.
    // (02_imageview/MainActivity.kt explains this line in depth.)
    private lateinit var binding: ActivityMainBinding

    // The BottomSheetBehavior object attached to the sheet by app:layout_behavior in the XML
    private lateinit var sheetBehavior: BottomSheetBehavior<View>

    /** Scroll flag combinations card 3 cycles through: flags, XML spelling, what it feels like. */
    private data class FlagMode(val flags: Int, val xml: String, val explain: String)

    private val flagModes = listOf(
        FlagMode(
            AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL or
                AppBarLayout.LayoutParams.SCROLL_FLAG_EXIT_UNTIL_COLLAPSED,
            "scroll|exitUntilCollapsed",
            "Collapses to the toolbar and stops there. Expands only when you scroll back to the very top.",
        ),
        FlagMode(
            AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL or
                AppBarLayout.LayoutParams.SCROLL_FLAG_EXIT_UNTIL_COLLAPSED or
                AppBarLayout.LayoutParams.SCROLL_FLAG_SNAP,
            "scroll|exitUntilCollapsed|snap",
            "Same, but if you let go half-way it snaps to fully open or fully collapsed. Never stuck in between.",
        ),
        FlagMode(
            AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL or
                AppBarLayout.LayoutParams.SCROLL_FLAG_ENTER_ALWAYS or
                AppBarLayout.LayoutParams.SCROLL_FLAG_ENTER_ALWAYS_COLLAPSED,
            "scroll|enterAlways|enterAlwaysCollapsed",
            "The header leaves completely. As soon as you scroll UP anywhere, the toolbar comes back; the full image only returns at the top.",
        ),
        FlagMode(
            AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL,
            "scroll",
            "The whole header scrolls away like normal content, and only comes back at the very top.",
        ),
        FlagMode(
            0,
            "(no flags)",
            "The header never moves. Only the content under it scrolls.",
        ),
    )
    private var flagIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setUpCollapseListener()
        setUpScrollFlags()
        setUpSnackbar()
        setUpBottomSheet()
    }

    // -------------------------------------------------------------------------------------
    // Card 2: how far has the header collapsed?
    // verticalOffset goes from 0 (fully open) to -totalScrollRange (fully collapsed).
    // -------------------------------------------------------------------------------------
    private fun setUpCollapseListener() {
        binding.appBar.addOnOffsetChangedListener { appBar, verticalOffset ->
            val range = appBar.totalScrollRange
            val percent = if (range == 0) 0 else (abs(verticalOffset) * 100f / range).roundToInt()
            binding.toolbar.subtitle = "collapsed $percent%"
        }
    }

    // -------------------------------------------------------------------------------------
    // Card 3: scroll flags are LayoutParams of the CollapsingToolbarLayout, read by its
    // parent, the AppBarLayout (same idea as layout_gravity in 03 and layout_weight in 04).
    // -------------------------------------------------------------------------------------
    private fun setUpScrollFlags() {
        binding.flagsButton.setOnClickListener {
            flagIndex = (flagIndex + 1) % flagModes.size
            val params = binding.collapsingToolbar.layoutParams as AppBarLayout.LayoutParams
            params.scrollFlags = flagModes[flagIndex].flags
            binding.collapsingToolbar.layoutParams = params

            // Open the header again so every mode starts from the same place
            binding.appBar.setExpanded(true, true)
            showFlags()
        }
        showFlags()
    }

    private fun showFlags() {
        val mode = flagModes[flagIndex]
        binding.flagsInfo.text = "app:layout_scrollFlags=\"${mode.xml}\""
        binding.flagsExplain.text = mode.explain
    }

    // -------------------------------------------------------------------------------------
    // Card 5: Snackbar. Passing the CoordinatorLayout as the view is what lets the FAB's
    // Behavior see it and move out of the way.
    // -------------------------------------------------------------------------------------
    private fun setUpSnackbar() {
        val show = {
            Snackbar.make(binding.coordinator, "Loadout saved", Snackbar.LENGTH_LONG)
                .setAction("Undo") { /* nothing to undo in a demo */ }
                .show()
        }
        binding.snackbarButton.setOnClickListener { show() }
        binding.fabAdd.setOnClickListener { show() }
        binding.fabStar.setOnClickListener {
            Snackbar.make(binding.coordinator, "Added to favourites", Snackbar.LENGTH_SHORT).show()
        }
    }

    // -------------------------------------------------------------------------------------
    // Card 6: get the Behavior object from the view, then drive it by changing its state.
    // -------------------------------------------------------------------------------------
    private fun setUpBottomSheet() {
        sheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)
        sheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        binding.sheetPeekButton.setOnClickListener {
            sheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED // "collapsed" = peek height
        }
        binding.sheetExpandButton.setOnClickListener {
            sheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
        binding.sheetHideButton.setOnClickListener {
            sheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        // Called when the user drags it too, not only when we change the state
        sheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) = showSheetState(newState)
            override fun onSlide(bottomSheet: View, slideOffset: Float) = Unit
        })
        showSheetState(sheetBehavior.state)
    }

    private fun showSheetState(state: Int) {
        val name = when (state) {
            BottomSheetBehavior.STATE_HIDDEN -> "HIDDEN"
            BottomSheetBehavior.STATE_COLLAPSED -> "COLLAPSED (peek)"
            BottomSheetBehavior.STATE_EXPANDED -> "EXPANDED"
            BottomSheetBehavior.STATE_DRAGGING -> "DRAGGING"
            BottomSheetBehavior.STATE_SETTLING -> "SETTLING"
            BottomSheetBehavior.STATE_HALF_EXPANDED -> "HALF_EXPANDED"
            else -> state.toString()
        }
        binding.sheetState.text = "state = $name"
    }
}
