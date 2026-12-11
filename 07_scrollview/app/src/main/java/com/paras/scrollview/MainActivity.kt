package com.paras.scrollview

import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import com.paras.scrollview.databinding.ActivityMainBinding

/**
 * res/layout/activity_main.xml = WHAT is on screen (the scroll containers)
 * this file                    = fills the lists with rows, and the section 5 playground
 */
class MainActivity : ComponentActivity() {

    // ViewBinding: generated from activity_main.xml, one typed field per view with an id.
    // (02_imageview/MainActivity.kt explains this line in depth.)
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Typing 20+ identical rows in XML would bury the lesson, so the rows are added here.
        // Note: this is fine for a few dozen rows. For long lists use RecyclerView (see README).
        addRows(binding.clippedList, 6)
        addRows(binding.verticalList, 20)
        addRows(binding.playgroundList, 30)

        setUpPlayground()
    }

    private fun addRows(list: LinearLayout, count: Int) {
        for (i in 1..count) {
            val row = TextView(this).apply {
                text = "Row $i"
                setTextColor(ContextCompat.getColor(context, R.color.sand))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                setBackgroundResource(R.drawable.bg_row)
                val pad = dp(12)
                setPadding(pad, pad, pad, pad)
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.bottomMargin = dp(4)
            list.addView(row, params)
        }
    }

    private fun setUpPlayground() {
        val scroll = binding.playgroundScroll

        // Called every time the scroll position changes, by finger OR by code.
        // scrollY = how many pixels of content are hidden above the top edge.
        scroll.setOnScrollChangeListener(
            NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->
                // Show "Top" only once the user has scrolled a bit
                binding.backToTop.visibility = if (scrollY > dp(120)) View.VISIBLE else View.GONE
                updateInfo()
            },
        )

        binding.backToTop.setOnClickListener {
            scroll.smoothScrollTo(0, 0) // smooth = animated
        }

        binding.toBottomButton.setOnClickListener {
            // fullScroll(FOCUS_DOWN) = scroll all the way to the end
            scroll.fullScroll(View.FOCUS_DOWN)
        }

        binding.toRowButton.setOnClickListener {
            // A child's "top" is its position inside the scroll content, so scrolling to it
            // puts that row at the top of the visible window.
            val row15 = binding.playgroundList.getChildAt(14)
            scroll.smoothScrollTo(0, row15.top)
        }

        binding.jumpButton.setOnClickListener {
            // scrollTo = jump instantly, no animation. Jumps to the middle of the content.
            val maxScroll = binding.playgroundList.height - scroll.height + scroll.paddingTop + scroll.paddingBottom
            scroll.scrollTo(0, maxScroll / 2)
        }

        // The list's height is only known after the first layout, so wait for it
        scroll.post { updateInfo() }
    }

    private fun updateInfo() {
        val scroll = binding.playgroundScroll
        val content = binding.playgroundList.height
        val window = scroll.height - scroll.paddingTop - scroll.paddingBottom
        val max = (content - window).coerceAtLeast(0)
        binding.playgroundInfo.text = buildString {
            appendLine("scrollY        = ${scroll.scrollY}px  (0 = top)")
            appendLine("max scroll     = ${max}px")
            appendLine("content height = ${content}px, window = ${window}px")
            append("can scroll up: ${scroll.canScrollVertically(-1)}, down: ${scroll.canScrollVertically(1)}")
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
