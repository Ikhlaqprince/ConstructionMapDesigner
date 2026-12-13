package com.constructionmapdesigner.app.activities

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.constructionmapdesigner.app.drawing.DrawingCanvas

class DrawingActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TYPE = "drawing_type"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val type = intent.getStringExtra(EXTRA_TYPE) ?: "BUILDING"
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val heading = TextView(this).apply {
            text = if (type == "SITE") "New Construction Site Layout" else "New Building Plan"
            textSize = 19f
            setPadding(18, 18, 18, 18)
        }
        root.addView(heading)
        root.addView(DrawingCanvas(this), LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }
}
