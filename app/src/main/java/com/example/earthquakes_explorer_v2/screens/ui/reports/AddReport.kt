package com.example.earthquakes_explorer_v2.screens.ui.reports

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.earthquakes_explorer_v2.R
import com.example.earthquakes_explorer_v2.navigation.NavItem
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class EarthquakeReportAdd(
    val title: String,
    val mag: Float,
    val place: String,
    val time: String,
    val tsunami: String,
    val status: String
)

interface ReportServiceAdd {
    @POST("earthquake/myReportedEarthquakes")
    suspend fun postReport(@Body report: EarthquakeReportAdd)
}

object RetrofitInstanceReportsAdd {
    val api: ReportServiceAdd by lazy {
        Retrofit.Builder()
            .baseUrl("https://example.mockapi.io/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReportServiceAdd::class.java)
    }
}

class AddReport : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            AddReportScreen(navController)
        }
    }
}

@Composable
fun AddReportScreen(navController: NavHostController) {
    val title = remember { mutableStateOf("") }
    val magnitude = remember { mutableStateOf("") }
    val place = remember { mutableStateOf("") }
    val date = remember { mutableStateOf("") }
    val tsunami = remember { mutableStateOf("") }
    val status = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = {
                navController.navigate(NavItem.Reports.route)
            }, modifier = Modifier.padding(end = 30.dp)) {
                Image(
                    imageVector = ImageVector.vectorResource(id = R.drawable.arrow_back),
                    contentDescription = "Back"
                )
            }
            Text(
                text = "Report an Earthquake",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        TextField(
            value = title.value,
            onValueChange = { title.value = it },
            label = { Text("Title") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        TextField(
            value = magnitude.value,
            onValueChange = { magnitude.value = it },
            label = { Text("Magnitude") },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        TextField(
            value = place.value,
            onValueChange = { place.value = it },
            label = { Text("Place") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        TextField(
            value = date.value,
            onValueChange = { date.value = it },
            label = { Text("Date") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        TextField(
            value = tsunami.value,
            onValueChange = { tsunami.value = it },
            label = { Text("Tsunami") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
        TextField(
            value = status.value,
            onValueChange = { status.value = it },
            label = { Text("Status") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Button(
            onClick = {
                val report = EarthquakeReportAdd(
                    title = title.value,
                    mag = magnitude.value.toFloatOrNull() ?: 0.0f,
                    place = place.value,
                    time = date.value,
                    tsunami = tsunami.value,
                    status = status.value
                )
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        RetrofitInstanceReportsAdd.api.postReport(report)

                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        navController.navigate(NavItem.Reports.route)
                        title.value = ""
                        magnitude.value = ""
                        place.value = ""
                        date.value = ""
                        tsunami.value = ""
                        status.value = ""

                    }
                }
            },
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            Text(text = "Submit")
        }
    }
}
