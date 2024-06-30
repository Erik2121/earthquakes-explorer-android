package com.example.earthquakes_explorer_v2.screens.ui.home

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.earthquakes_explorer_v2.R
import com.google.gson.GsonBuilder
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.io.IOException
import java.util.Date

// Data Models
data class EarthquakeDetailResponse(
    val type: String,
    val properties: EarthquakeProperties,
    val geometry: Geometry_,
    val id: String
)

data class EarthquakeProperties(
    val mag: Double,
    val place: String,
    val time: Long,
    val updated: Long,
    val tz: Any?,
    val url: String,
    val felt: Any?,
    val cdi: Any?,
    val mmi: Any?,
    val alert: Any?,
    val status: String,
    val tsunami: Int,
    val sig: Int,
    val net: String,
    val code: String,
    val ids: String,
    val sources: String,
    val types: String,
    val nst: Int?,
    val dmin: Double?,
    val rms: Double,
    val gap: Int?,
    val magType: String,
    val type: String,
    val title: String,
    val products: Products
)

data class Products(
    val `focal-mechanism`: List<FocalMechanism>?,
    val `nearby-cities`: List<NearbyCity>?,
    val origin: List<Origin>?,
    val `phase-data`: List<PhaseData>?,
    val `scitech-link`: List<ScitechLink>?
)

data class FocalMechanism(
    val indexid: String,
    val indexTime: Long,
    val id: String,
    val type: String,
    val code: String,
    val source: String,
    val updateTime: Long,
    val status: String,
    val properties: Map<String, String>,
    val preferredWeight: Int,
    val contents: Map<String, ContentDetail>
)

data class NearbyCity(
    val indexid: String,
    val indexTime: Long,
    val id: String,
    val type: String,
    val code: String,
    val source: String,
    val updateTime: Long,
    val status: String,
    val properties: Map<String, String>,
    val preferredWeight: Int,
    val contents: Map<String, ContentDetail>
)

data class Origin(
    val indexid: String,
    val indexTime: Long,
    val id: String,
    val type: String,
    val code: String,
    val source: String,
    val updateTime: Long,
    val status: String,
    val properties: Map<String, String>,
    val preferredWeight: Int,
    val contents: Map<String, ContentDetail>
)

data class PhaseData(
    val indexid: String,
    val indexTime: Long,
    val id: String,
    val type: String,
    val code: String,
    val source: String,
    val updateTime: Long,
    val status: String,
    val properties: Map<String, String>,
    val preferredWeight: Int,
    val contents: Map<String, ContentDetail>
)

data class ScitechLink(
    val indexid: String,
    val indexTime: Long,
    val id: String,
    val type: String,
    val code: String,
    val source: String,
    val updateTime: Long,
    val status: String,
    val properties: Map<String, String>,
    val preferredWeight: Int,
    val contents: Map<String, ContentDetail>
)

data class ContentDetail(
    val contentType: String,
    val lastModified: Long,
    val length: Int,
    val url: String
)

data class Geometry_(
    val type: String,
    val coordinates: List<Double>
)

interface EarthquakeDetailService {
    @GET
    suspend fun getEarthquakeDetails(@Url url: String): EarthquakeDetailResponse
}

object EarthquakeDetailRetrofitInstance {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {//logging all newtwork traffic
        setLevel(HttpLoggingInterceptor.Level.BODY)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val gson = GsonBuilder()
        .setLenient()
        .create()

    val api: EarthquakeDetailService by lazy {
        Retrofit.Builder()
            .baseUrl("https://earthquake.usgs.gov/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(client)
            .build()
            .create(EarthquakeDetailService::class.java)
    }
}

class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val detailsUrl = intent.getStringExtra("detailsUrl") ?: return
        setContent {
            DetailsScreen(detailsUrl)
        }
    }
}

@Composable
fun DetailsScreen(detailsUrl: String) {
    val context = LocalContext.current //folosim ca sa putem deschide o noua activitate
    var earthquakeDetailsResponse by remember { mutableStateOf<EarthquakeDetailResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(60.dp)
        ) {
            OutlinedButton(onClick = {
                context.startActivity(Intent(context, HomeActivity::class.java))
            }) {
                Image(
                    painter = painterResource(id = R.drawable.arrow_back),
                    contentDescription = "Back Button"
                )
            }
            Text(text = "Earthquake Details", color = Color.White, fontWeight = FontWeight.Bold)
        }

        LaunchedEffect(detailsUrl) {
            Log.d("DetailsActivity", "Fetching details for: $detailsUrl")
            coroutineScope.launch {
                try {
                    val response =
                        EarthquakeDetailRetrofitInstance.api.getEarthquakeDetails(detailsUrl)
                    earthquakeDetailsResponse = response
                    Log.d("DetailsActivity", "Response: $earthquakeDetailsResponse")
                } catch (e: IOException) {
                    Log.e("DetailsActivity", "IOException: ${e.message}")
                } catch (e: Exception) {
                    Log.e("DetailsActivity", "Exception: ${e.message}")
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
            earthquakeDetailsResponse?.let { response ->
                DetailsCard("Title", response.properties.title)
                DetailsCard("Magnitude", response.properties.mag.toString())
                DetailsCard("Time", Date(response.properties.time).toString())
                DetailsCard("Status", response.properties.status)
                DetailsCard("Tsunami", response.properties.tsunami.toString())
                DetailsCard("Type", response.properties.type)
            }
        }
    }
}

@Composable
fun DetailsCard(title: String, value: String) {
    Column {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, color = Color(0xFF004BA8))
            Text(text = value, color = Color.White)
        }
        Divider(color = Color.White)
    }
}