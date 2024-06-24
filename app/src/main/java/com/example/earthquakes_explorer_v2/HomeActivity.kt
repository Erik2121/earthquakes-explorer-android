package com.example.earthquakes_explorer_v2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class HomeActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var logOutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        setContent {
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
                            Intent(this@HomeActivity, Account::class.java).also {
                                startActivity(it)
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
                        Intent(this@HomeActivity, LogIn::class.java).also {
                            startActivity(it)
                        }
                    }
                    ) {
                        Text(text = "Log out", color = Color.White)
                    }
                }
                FilterSection()
            }
        }
    }

    @Preview
    @Composable
    fun FilterSection() {
        Column() {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = {}) {
                    Text(text = "Past Hour", color = Color.White)
                }
                TextButton(onClick = {}) {
                    Text(text = "Past Day", color = Color.White)
                }
                TextButton(onClick = {}) {
                    Text(text = "Past Week", color = Color.White)
                }
                TextButton(onClick = {}) {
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
                    Row() {
                        TextButton(onClick = {}) {
                            Text(text = "All", color = Color.White)
                        }
                        TextButton(onClick = {}) {
                            Text(text = "1.0+", color = Color.White)
                        }
                        TextButton(onClick = {}) {
                            Text(text = "2.5+", color = Color.White)
                        }
                        TextButton(onClick = {}) {
                            Text(text = "4.5+", color = Color.White)
                        }

                    }
                }


            }
        }
    }

}
