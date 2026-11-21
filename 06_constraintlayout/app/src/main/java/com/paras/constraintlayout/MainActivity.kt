package com.paras.constraintlayout

import android.os.Bundle
import android.transition.TransitionManager
import android.view.View
import android.widget.SeekBar
import androidx.activity.ComponentActivity
import androidx.constraintlayout.widget.ConstraintSet
import com.paras.constraintlayout.databinding.ActivityMainBinding

/**
 * res/layout/activity_main.xml = WHAT is on screen (sections 1-9 are pure XML)
 * this file                    = the playground in section 10, plus the avatar clipping
 */
class MainActivity : ComponentActivity() {

    // ViewBinding: generated from activity_main.xml, one typed field per view with an id.
    // (02_imageview/MainActivity.kt explains this line in depth.)
    private lateinit var binding: ActivityMainBinding

    private val chainStyles = listOf(
        ConstraintSet.CHAIN_SPREAD to "spread",
        ConstraintSet.CHAIN_SPREAD_INSIDE to "spread_inside",
        ConstraintSet.CHAIN_PACKED to "packed",
    )
    private var chainIndex = 0
    private var bias = 0.5f
    private var stacked = false   // false = horizontal chain, true = vertical chain
    private var groupHidden = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Section 9: cut the avatar to its circle background (see 02_imageview, section 6)
        binding.cardAvatar.clipToOutline = true

        setUpPlayground()
    }

    private fun setUpPlayground() {
        binding.chainStyleButton.setOnClickListener {
            chainIndex = (chainIndex + 1) % chainStyles.size
            applyConstraints(animate = true)
        }

        binding.verticalButton.setOnClickListener {
            stacked = !stacked
            binding.verticalButton.text = if (stacked) "Row" else "Stack"
            applyConstraints(animate = true)
        }

        binding.groupButton.setOnClickListener {
            groupHidden = !groupHidden
            TransitionManager.beginDelayedTransition(binding.playground)
            // One line hides BOTH B and C: the Group passes its visibility on to every view in
            // constraint_referenced_ids. GONE views shrink to a point, and the chain re-flows.
            binding.groupBc.visibility = if (groupHidden) View.GONE else View.VISIBLE
            binding.groupButton.text = if (groupHidden) "Show B + C" else "Hide B + C"
            updateInfo()
        }

        binding.biasSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                bias = progress / 100f
                applyConstraints(animate = false) // no animation: it follows your finger
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })

        applyConstraints(animate = false)
    }

    /**
     * ConstraintSet in 4 steps:
     *   1. clone()   copy the constraints the layout has right now
     *   2. edit      change the copy (nothing on screen moves yet)
     *   3. (optional) TransitionManager.beginDelayedTransition(): "animate the next layout change"
     *   4. applyTo() write the copy back to the layout, all at once
     *
     * Here we rebuild the A-B-C chain from scratch each time, as a row or as a column.
     */
    private fun applyConstraints(animate: Boolean) {
        val layout = binding.playground
        val ids = intArrayOf(R.id.chain_a, R.id.chain_b, R.id.chain_c)
        val style = chainStyles[chainIndex].first
        val parent = ConstraintSet.PARENT_ID

        val set = ConstraintSet()
        set.clone(layout)                                            // 1

        ids.forEach { id ->                                          // 2
            // Drop the old position rules, keep the size
            set.clear(id, ConstraintSet.START)
            set.clear(id, ConstraintSet.END)
            set.clear(id, ConstraintSet.LEFT)
            set.clear(id, ConstraintSet.RIGHT)
            set.clear(id, ConstraintSet.TOP)
            set.clear(id, ConstraintSet.BOTTOM)
        }

        if (stacked) {
            // A over B over C, from parent top to parent bottom. Each is centred left-to-right.
            set.createVerticalChain(parent, ConstraintSet.TOP, parent, ConstraintSet.BOTTOM, ids, null, style)
            ids.forEach { set.centerHorizontally(it, parent) }
            set.setVerticalBias(R.id.chain_a, bias) // bias lives on the chain HEAD
        } else {
            // A, B, C side by side, from parent start to parent end. Each is centred top-to-bottom.
            set.createHorizontalChainRtl(parent, ConstraintSet.START, parent, ConstraintSet.END, ids, null, style)
            ids.forEach { set.centerVertically(it, parent) }
            set.setHorizontalBias(R.id.chain_a, bias)
        }

        if (animate) TransitionManager.beginDelayedTransition(layout) // 3
        set.applyTo(layout)                                           // 4

        updateInfo()
    }

    private fun updateInfo() {
        binding.playgroundInfo.text = buildString {
            appendLine("direction  = ${if (stacked) "vertical chain" else "horizontal chain"}")
            appendLine("chainStyle = ${chainStyles[chainIndex].second}")
            appendLine("bias       = %.2f".format(bias))
            append("group B+C  = ${if (groupHidden) "GONE" else "VISIBLE"}")
        }
    }
}
