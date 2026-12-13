package com.constructionmapdesigner.app.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.constructionmapdesigner.app.R
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<MaterialButton>(R.id.btnBuildingPlan).setOnClickListener {
            openDrawing("BUILDING")
        }
        findViewById<MaterialButton>(R.id.btnSiteLayout).setOnClickListener {
            openDrawing("SITE")
        }
        findViewById<MaterialButton>(R.id.btnMyProjects).setOnClickListener {
            Toast.makeText(this, "Projects screen will be added in a later phase.", Toast.LENGTH_SHORT).show()
        }
        findViewById<MaterialButton>(R.id.btnSettings).setOnClickListener {
            Toast.makeText(this, "Settings will be added in a later phase.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openDrawing(type: String) {
        startActivity(Intent(this, DrawingActivity::class.java)
            .putExtra(DrawingActivity.EXTRA_TYPE, type))
    }
}
