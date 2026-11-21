package com.paras.layouts.demos

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.paras.layouts.views.ViewsActivity

/**
 * The last tab: opens the same lessons built with classic XML Views (ViewsActivity),
 * so you can compare both ways on the same phone.
 */
@Composable
fun ViewsTab() = DemoPage {
    val context = LocalContext.current

    Example(
        "Same layouts, built with XML Views",
        "Everything before this tab is Jetpack Compose. The button opens a second screen made from res/layout/activity_views.xml.",
    ) {
        Column {
            Text(
                "Column  →  LinearLayout vertical\n" +
                    "Row  →  LinearLayout horizontal\n" +
                    "Box  →  FrameLayout\n" +
                    "weight(1f)  →  layout_weight=\"1\"\n" +
                    "AgentCard()  →  ConstraintLayout",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { context.startActivity(Intent(context, ViewsActivity::class.java)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Open the XML Views version")
            }
        }
    }
}
