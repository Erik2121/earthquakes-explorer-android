package com.example.earthquakes_explorer_v2

import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text


class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val detailsUrl = intent.getStringExtra("detailsUrl") ?: return
        setContent {
            Text(text = "Details URL: $detailsUrl")

        }
    }
}

