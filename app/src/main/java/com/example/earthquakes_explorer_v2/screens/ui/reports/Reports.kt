package com.example.earthquakes_explorer_v2.screens.ui.reports

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.earthquakes_explorer_v2.R
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.lang.reflect.Type

data class EarthquakeReport(
    val title: String,
    val mag: Float = 0.0f,
    val place: String,
    val time: String,
    val tsunami: String,
    val status: String,
    val id: String,
)

class EarthquakeReportDeserializer : JsonDeserializer<EarthquakeReport> {
    override fun deserialize(
        json: com.google.gson.JsonElement?,
        typeOfT: Type?,
        context: com.google.gson.JsonDeserializationContext?
    ): EarthquakeReport {
        val jsonObject =
            json?.asJsonObject ?: throw com.google.gson.JsonParseException("Invalid JSON")

        val title = jsonObject.get("title")?.asString ?: ""
        val mag = jsonObject.get("mag")?.asString?.toFloatOrNull() ?: 0.0f
        val place = jsonObject.get("place")?.asString ?: ""
        val time = jsonObject.get("time")?.asString ?: ""
        val tsunami = jsonObject.get("tsunami")?.asString ?: ""
        val status = jsonObject.get("status")?.asString ?: ""
        val id = jsonObject.get("id")?.asString ?: ""

        return EarthquakeReport(title, mag, place, time, tsunami, status, id)
    }
}

object RetrofitInstanceReports {
    val api: ReportService by lazy {
        val gson = GsonBuilder()
            .registerTypeAdapter(EarthquakeReport::class.java, EarthquakeReportDeserializer())
            .create()

        Retrofit.Builder()
            .baseUrl("https://example.mockapi.io/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ReportService::class.java)
    }
}

interface ReportService {
    @GET
    suspend fun getReports(@Url url: String): List<EarthquakeReport>
}

@Composable
fun Reports() {
    val context = LocalContext.current
    val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("EarthquakePrefs", Context.MODE_PRIVATE)
    val gson = Gson()

    var reportsResponse by remember { mutableStateOf<List<EarthquakeReport>?>(null) }
    var filteredReports by remember { mutableStateOf<List<EarthquakeReport>?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Reported Earthquakes", color = Color.White, fontSize = 20.sp)
            OutlinedButton(onClick = {
                Intent(context, AddReport::class.java).also {
                    context.startActivity(it)
                }
            }) {
                Image(
                    imageVector = ImageVector.vectorResource(id = R.drawable.plus),
                    contentDescription = "Add"
                )
            }
        }

        TextField(
            value = searchQuery,
            onValueChange = { query ->
                searchQuery = query
                filteredReports = reportsResponse?.filter {
                    it.place.contains(query, ignoreCase = true)
                }
            },
            label = { Text("Search by place") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        LaunchedEffect(Unit) {
            coroutineScope.launch {
                try {
                    isLoading = true
                    reportsResponse =
                        RetrofitInstanceReports.api.getReports("earthquake/myReportedEarthquakes")
                    filteredReports = reportsResponse

                    // Save reports to local storage
                    sharedPreferences.edit().putString("reports", gson.toJson(reportsResponse))
                        .apply()
                    Log.d("Reports", reportsResponse.toString())
                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.d("Reports", e.toString())
                    // Load reports from local storage
                    val reportsJson = sharedPreferences.getString("reports", null)
                    if (reportsJson != null) {
                        val type = object : TypeToken<List<EarthquakeReport>>() {}.type
                        reportsResponse = gson.fromJson(reportsJson, type)
                        filteredReports = reportsResponse
                    }
                } finally {
                    isLoading = false
                }
            }
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            filteredReports?.let { reports ->
                LazyColumn(
                    modifier = Modifier.height(550.dp)
                ) {
                    items(reports) { report ->
                        EarthquakeCard(report)
                    }
                }
            }
        }
    }
}

@Composable
fun EarthquakeCard(report: EarthquakeReport) {
    Row(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .background(getColorBasedOnMagnitude(report.mag), shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = report.place, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = "Magnitude: ${report.mag}", fontSize = 16.sp)
            Text(text = "Time: ${report.time}", fontSize = 14.sp)
            Text(text = "Tsunami: ${report.tsunami}", fontSize = 14.sp)
            Text(text = "Status: ${report.status}", fontSize = 14.sp)
        }
    }
}

fun getColorBasedOnMagnitude(mag: Float): Color {
    return when {
        mag < 2.5 -> Color.Green
        mag < 4.5 -> Color.Yellow
        else -> Color.Red
    }
}
