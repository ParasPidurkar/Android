package com.paras.layouts.views

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.paras.layouts.R
import com.paras.layouts.databinding.ActivityViewsBinding

/**
 * The XML Views version of the layout lessons.
 *
 * With Views, the work is split in two:
 *   res/layout/activity_views.xml  = WHAT is on screen (the view tree)
 *   this file                      = what it DOES (click handlers, changing text ...)
 *
 * Compare with MainActivity: there, setContent { } builds the UI in Kotlin and there is no XML.
 */
class ViewsActivity : ComponentActivity() {

    // ViewBinding: a class generated from activity_views.xml, with one field per view that has an id.
    // activity_views.xml -> ActivityViewsBinding, @+id/lock_in_button -> binding.lockInButton
    private lateinit var binding: ActivityViewsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // "Inflate" = read the XML and create real View objects from it.
        binding = ActivityViewsBinding.inflate(layoutInflater)
        setContentView(binding.root) // binding.root is the ScrollView at the top of the XML

        // The OLD way to get a view: findViewById with the id from the XML.
        // You must give the right type yourself, and a wrong id only fails when the app runs.
        val kdText = findViewById<TextView>(R.id.card_kd)
        kdText.text = "K/D %.2f".format(24f / 12f)

        // The ViewBinding way: typed, null-safe, checked when you build. Prefer this.
        binding.lockInButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            binding.resultText.text =
                if (name.isEmpty()) "Type a name first" else "Locked in: $name"
        }
        // Note: unlike Compose, nothing here "recomposes". Changing what's on screen means
        // calling a setter (text = ..., visibility = ...) on the View object yourself.
    }
}
