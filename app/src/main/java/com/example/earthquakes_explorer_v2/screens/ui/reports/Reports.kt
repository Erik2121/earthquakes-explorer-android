package com.example.earthquakes_explorer_v2.screens.ui.reports

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.navigation.NavController
import com.example.earthquakes_explorer_v2.R

@Composable
fun Reports(navController: NavController) {
    val context = LocalContext.current
    val reports = remember { ReportsStore.getReports(context) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredReports = reports.filter { it.place.contains(searchQuery, ignoreCase = true) }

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
                navController.navigate("addReport")
            }) {
                Image(
                    imageVector = ImageVector.vectorResource(id = R.drawable.plus),
                    contentDescription = "Add"
                )
            }
        }

        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search by place") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.height(550.dp)
        ) {
            items(filteredReports) { report ->
                EarthquakeCard(report)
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
