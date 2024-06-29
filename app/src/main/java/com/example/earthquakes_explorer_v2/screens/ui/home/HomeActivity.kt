package com.example.earthquakes_explorer_v2.screens.ui.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.example.earthquakes_explorer_v2.screens.ui.logIn_signUp.LogIn
import com.example.earthquakes_explorer_v2.R
import com.example.earthquakes_explorer_v2.navigation.BottomNavigationBar
import com.example.earthquakes_explorer_v2.navigation.NavigationHost
import com.example.earthquakes_explorer_v2.screens.ui.account.Account
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url

data class EarthquakeResponse(
    val type: String,
    val metadata: Metadata,
    val features: List<Feature>
)

data class Metadata(
    val generated: Long,
    val url: String,
    val title: String,
    val status: Int,
    val api: String,
    val count: Int
)

data class Feature(
    val type: String,
    val properties: Properties,
    val geometry: Geometry,
    val id: String
)

data class Properties(
    val mag: Double,
    val place: String,
    val time: Long,
    val updated: Long,
    val tz: Any?,
    val url: String,
    val detail: String,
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
    val nst: Any?,
    val dmin: Any?,
    val rms: Double,
    val gap: Any?,
    val magType: String,
    val type: String,
    val title: String
)

data class Geometry(
    val type: String,
    val coordinates: List<Double>
)

data class EarthquakeCardProps(
    val color: Color,
    val title: String,
    val mag: Double,
    val detailsPageUrl: String
)

interface EarthquakeService {
    @GET
    suspend fun getEarthquakes(@Url url: String): EarthquakeResponse
}

object RetrofitInstance {
    val api: EarthquakeService by lazy {
        Retrofit.Builder()
            .baseUrl("https://earthquake.usgs.gov/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EarthquakeService::class.java)
    }
}

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen()
        }
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) },
        containerColor = Color.DarkGray
    ) { innerPadding ->
        NavigationHost(navController, Modifier.padding(innerPadding))
    }
}

@Composable
fun HomeScreen(auth: FirebaseAuth) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier
                .height(56.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    Intent(context, Account::class.java).also {
                        context.startActivity(it)
                    }
                },
            ) {
                Image(
                    painter = painterResource(id = R.drawable.account_icon),
                    contentDescription = "Account icon"
                )
            }
            Text(text = "Home", color = Color.White)
            TextButton(onClick = {
                auth.signOut()
                Intent(context, LogIn::class.java).also {
                    context.startActivity(it)
                }
            }) {
                Text(text = "Log out", color = Color.White)
            }
        }
        FilterSection()
    }
}

@Composable
fun FilterSection() {
    var selectMagnitude by remember { mutableStateOf<String?>(null) }
    var selectPeriod by remember { mutableStateOf<String?>(null) }
    var earthquakeResponse by remember { mutableStateOf<EarthquakeResponse?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { selectPeriod = "hour" }) {
                Text(text = "Past Hour", color = Color.White)
            }
            TextButton(onClick = { selectPeriod = "day" }) {
                Text(text = "Past Day", color = Color.White)
            }
            TextButton(onClick = { selectPeriod = "week" }) {
                Text(text = "Past Week", color = Color.White)
            }
            TextButton(onClick = { selectPeriod = "month" }) {
                Text(text = "Past Month", color = Color.White)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Magnitude",
                    color = Color(0xFF004ba8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Row {
                    TextButton(onClick = { selectMagnitude = "all" }) {
                        Text(text = "All", color = Color.White)
                    }
                    TextButton(onClick = { selectMagnitude = "1.0" }) {
                        Text(text = "1.0+", color = Color.White)
                    }
                    TextButton(onClick = { selectMagnitude = "2.5" }) {
                        Text(text = "2.5+", color = Color.White)
                    }
                    TextButton(onClick = { selectMagnitude = "4.5" }) {
                        Text(text = "4.5+", color = Color.White)
                    }
                }
            }
        }

        LaunchedEffect(selectMagnitude, selectPeriod) {
            if (selectMagnitude != null && selectPeriod != null) {
                val url =
                    "earthquakes/feed/v1.0/summary/${selectMagnitude}_${selectPeriod}.geojson"
                coroutineScope.launch {
                    isLoading = true
                    try {
                        earthquakeResponse = RetrofitInstance.api.getEarthquakes(url)
                        Log.d("API Response", "Earthquakes: $earthquakeResponse")
                    } catch (e: Exception) {
                        Log.e("API Error", "Failed to fetch earthquakes", e)
                    } finally {
                        isLoading = false
                        selectPeriod = null
                        selectMagnitude = null
                    }
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            earthquakeResponse?.let { response ->
                Column(
                    modifier = Modifier
                        .height(450.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    response.features.forEach { feature ->
                        val props = feature.properties
                        EarthquakeCard(
                            EarthquakeCardProps(
                                color = when {
                                    props.mag < 2.5 -> Color(0xFF00FF00)
                                    props.mag < 4.5 && props.mag > 2.5 -> Color(0xFFFFA500)
                                    else -> Color(0xFFFF0000)
                                },
                                title = props.title,
                                mag = props.mag,
                                detailsPageUrl = props.detail
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EarthquakeCard(props: EarthquakeCardProps) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .padding(5.dp)
            .fillMaxWidth()
            .height(90.dp)
            .background(Color(0xFF99CCFF), shape = RoundedCornerShape(10.dp))
            .padding(10.dp)

    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(props.color, shape = RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = props.mag.toFloat().toString(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(2.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = props.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(20.dp)
                        .background(props.color, shape = RoundedCornerShape(5.dp))
                        .clickable {
                            navigateToDetails(context, props.detailsPageUrl)
                            Log.d("daaa", "as")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "View Details",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

fun navigateToDetails(context: Context, detailsPageUrl: String) {
    val intent = Intent(context, DetailsActivity::class.java).apply {
        putExtra("detailsUrl", detailsPageUrl)
    }
    context.startActivity(intent)
}
