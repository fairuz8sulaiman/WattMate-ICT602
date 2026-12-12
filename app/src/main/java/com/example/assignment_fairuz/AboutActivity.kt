package com.example.assignment_fairuz

import android.os.Bundle
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class AboutActivity : AppCompatActivity() {
    private val githubUrl = "https://github.com/fairuz8sulaiman/WattMate-ICT602"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_about)
        supportActionBar?.hide()
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.aboutRoot)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        findViewById<Button>(R.id.btnAboutBack).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
        }
        findViewById<Button>(R.id.btnAboutHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
        }
        findViewById<Button>(R.id.btnAboutCurrent).setOnClickListener { }
        val url = findViewById<TextView>(R.id.tvGithubUrl)
        url.text = if (githubUrl.isBlank()) "GitHub project link will be added soon." else githubUrl
        val openProject = {
            if (githubUrl.isBlank()) {
                Toast.makeText(this, "GitHub project has not been published yet.", Toast.LENGTH_SHORT).show()
            } else {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl)))
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(this, "No browser available.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        findViewById<Button>(R.id.btnGithub).setOnClickListener { openProject() }
        url.setOnClickListener { openProject() }
    }
}
