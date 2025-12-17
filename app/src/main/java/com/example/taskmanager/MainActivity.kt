package com.example.taskmanager

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.taskmanager.ui.fragments.TaskListFragment

class MainActivity : AppCompatActivity() {

    companion object {
        const val CONTAINER_ID = 123456  // Unique container ID
        const val PREFS_NAME = "settings"
        const val DARK_MODE_KEY = "darkMode"
    }

    lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        // Apply dark mode if enabled
        if (prefs.getBoolean(DARK_MODE_KEY, false)) {
            setTheme(android.R.style.ThemeOverlay_Material_Dark)
        } else {
            setTheme(android.R.style.ThemeOverlay_Material_Light)
        }

        super.onCreate(savedInstanceState)

        // Programmatic container for fragments
        val container = FrameLayout(this).apply { id = CONTAINER_ID }
        setContentView(container)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(CONTAINER_ID, TaskListFragment())
                .commit()
        }
    }
}
