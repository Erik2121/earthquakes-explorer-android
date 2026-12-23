package com.example.earthquakes_explorer_v2.screens.ui.reports

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class EarthquakeReport(
    val title: String,
    val mag: Float,
    val place: String,
    val time: String,
    val tsunami: String,
    val status: String,
    val id: String,
)

private const val REPORTS_KEY = "reports"

private val sampleReports = listOf(
    EarthquakeReport(
        "Light shaking at night", 3.1f, "Vrancea, Romania", "08/06/2024", "No risk", "Felt by a few people", "1"
    ),
    EarthquakeReport(
        "Short, strong shake", 4.6f, "Crete, Greece", "11/06/2024", "No risk", "Felt indoors", "2"
    ),
    EarthquakeReport(
        "Barely noticeable", 1.8f, "Oradea, Romania", "14/06/2024", "No risk", "Not confirmed", "3"
    ),
)

// Mock backend: reports are saved on the device, starting from the samples above
object ReportsStore {
    private val gson = Gson()

    private fun preferences(context: Context) =
        context.getSharedPreferences("EarthquakePrefs", Context.MODE_PRIVATE)

    fun getReports(context: Context): List<EarthquakeReport> {
        val json = preferences(context).getString(REPORTS_KEY, null) ?: return sampleReports
        val type = object : TypeToken<List<EarthquakeReport>>() {}.type
        return gson.fromJson<List<EarthquakeReport>?>(json, type) ?: sampleReports
    }

    fun addReport(context: Context, report: EarthquakeReport) {
        val reports = getReports(context) + report
        preferences(context).edit().putString(REPORTS_KEY, gson.toJson(reports)).apply()
    }
}
