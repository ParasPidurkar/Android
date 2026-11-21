package com.paras.relativelayout

import android.os.Bundle
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.activity.ComponentActivity
import com.paras.relativelayout.databinding.ActivityMainBinding

/**
 * res/layout/activity_main.xml = WHAT is on screen (sections 1-6 are pure XML)
 * this file                    = the playground in section 7, plus the avatar clipping
 */
class MainActivity : ComponentActivity() {

    // ViewBinding: generated from activity_main.xml, one typed field per view with an id.
    // (02_imageview/MainActivity.kt explains this line in depth.)
    private lateinit var binding: ActivityMainBinding

    /**
     * One set of rules for MOVER.
     * Each pair is (rule, anchorId). anchorId = null means a parent rule like ALIGN_PARENT_TOP
     * (in XML those take "true" instead of an id).
     */
    private data class RuleSet(val name: String, val rules: List<Pair<Int, Int?>>)

    private val ruleSets by lazy {
        val anchor = R.id.anchor
        listOf(
            RuleSet(
                "layout_above=anchor + layout_alignStart=anchor",
                listOf(RelativeLayout.ABOVE to anchor, RelativeLayout.ALIGN_START to anchor),
            ),
            RuleSet(
                "layout_toEndOf=anchor + layout_alignTop=anchor",
                listOf(RelativeLayout.END_OF to anchor, RelativeLayout.ALIGN_TOP to anchor),
            ),
            RuleSet(
                "layout_below=anchor + layout_alignEnd=anchor",
                listOf(RelativeLayout.BELOW to anchor, RelativeLayout.ALIGN_END to anchor),
            ),
            RuleSet(
                "layout_toStartOf=anchor + layout_alignBottom=anchor",
                listOf(RelativeLayout.START_OF to anchor, RelativeLayout.ALIGN_BOTTOM to anchor),
            ),
            RuleSet(
                "layout_below=anchor only (no horizontal rule -> goes to the start edge)",
                listOf(RelativeLayout.BELOW to anchor),
            ),
            RuleSet(
                "layout_alignParentBottom + layout_alignParentEnd",
                listOf(RelativeLayout.ALIGN_PARENT_BOTTOM to null, RelativeLayout.ALIGN_PARENT_END to null),
            ),
            RuleSet(
                "no rules (top-left corner)",
                emptyList(),
            ),
        )
    }
    private var ruleIndex = 0

    // Where ANCHOR can sit. Moving it shows that MOVER's rules follow it.
    private val anchorSpots = listOf(
        "centerInParent" to listOf(RelativeLayout.CENTER_IN_PARENT),
        "alignParentEnd + centerVertical" to listOf(RelativeLayout.ALIGN_PARENT_END, RelativeLayout.CENTER_VERTICAL),
        "alignParentStart + alignParentBottom" to listOf(RelativeLayout.ALIGN_PARENT_START, RelativeLayout.ALIGN_PARENT_BOTTOM),
        "alignParentTop + centerHorizontal" to listOf(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.CENTER_HORIZONTAL),
    )
    private var anchorIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Section 6: cut the avatar to its circle background (see 02_imageview, section 6)
        binding.rowAvatar.clipToOutline = true

        binding.nextRuleButton.setOnClickListener {
            ruleIndex = (ruleIndex + 1) % ruleSets.size
            applyMoverRules()
        }
        binding.moveAnchorButton.setOnClickListener {
            anchorIndex = (anchorIndex + 1) % anchorSpots.size
            applyAnchorRules()
        }

        applyAnchorRules()
        applyMoverRules()
    }

    /**
     * Rules like layout_below are stored in the child's RelativeLayout.LayoutParams: instructions
     * the PARENT reads when it positions the child (same idea as layout_gravity / layout_weight
     * in 03 and 04).
     *
     * Starting from FRESH LayoutParams is the simplest way to clear the old rules. The other way is
     * params.removeRule(RelativeLayout.BELOW) for each rule you want gone.
     */
    private fun applyMoverRules() {
        val set = ruleSets[ruleIndex]
        val params = RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        set.rules.forEach { (rule, anchorId) ->
            if (anchorId == null) {
                params.addRule(rule)            // XML: android:layout_alignParentBottom="true"
            } else {
                params.addRule(rule, anchorId)  // XML: android:layout_below="@id/anchor"
            }
        }
        binding.mover.layoutParams = params // assigning it makes the parent lay out again
        updateInfo()
    }

    private fun applyAnchorRules() {
        val params = RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        anchorSpots[anchorIndex].second.forEach { params.addRule(it) }
        binding.anchor.layoutParams = params
        updateInfo()
    }

    private fun updateInfo() {
        binding.playgroundInfo.text = buildString {
            appendLine("ANCHOR: ${anchorSpots[anchorIndex].first}")
            append("MOVER : ${ruleSets[ruleIndex].name}")
        }
    }
}
