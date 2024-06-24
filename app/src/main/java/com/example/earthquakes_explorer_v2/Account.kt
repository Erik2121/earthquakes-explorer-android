package com.example.earthquakes_explorer_v2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.EmailAuthProvider

import com.google.firebase.auth.FirebaseAuth

class Account : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var logOutButton: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AccountContent()
        }
    }

    @Composable
    fun AccountContent() {
        val viewModel: AccountViewModel = viewModel()
        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser
        var currentPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        fun changePassword(email: String?, currentPassword: String, newPassword: String) {
            if (user != null && email != null) {
                val credential = EmailAuthProvider.getCredential(email, currentPassword)

                user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
                    if (reauthTask.isSuccessful) {
                        user.updatePassword(newPassword).addOnCompleteListener { updateTask ->
                            if (updateTask.isSuccessful) {
                                showToast("Password updated successfully")
                                Intent(this@Account, HomeActivity::class.java).also {
                                    startActivity(it)
                                }

                            } else {
                                showToast("Error updating password")
                            }
                        }
                    } else {
                        showToast("Error reauthenticating")
                    }
                }
            } else {
                showToast("No user is signed in")
            }
        }

        fun validatePassword(newPassword: String, confirmNewPassword: String): Boolean {
            return when {
                newPassword != confirmNewPassword -> {
                    showToast("New password and confirmed password do not match")
                    false
                }

                newPassword.length < 6 -> {
                    showToast("Password should have at least 6 characters")
                    false
                }

                else -> true
            }
        }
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
                            Intent(this@Account, HomeActivity::class.java).also {
                                startActivity(it)
                            }
                        },
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = "Back Button"
                        )
                    }
                    Text(text = "Account", color = Color.White)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Hi ")
                    Text(
                        auth.currentUser?.email ?: "",
                        color = Color(0xFF004BA8),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,

                        )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Change password", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    PasswordField("Current password", currentPassword) { currentPassword = it }
                    PasswordField("New password", newPassword) { newPassword = it }
                    PasswordField("Confirm password", confirmPassword) { confirmPassword = it }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            if (validatePassword(newPassword, confirmPassword)) {
                                changePassword(user?.email, currentPassword, newPassword)
                            }
                        }
                    ) {
                        TextButton(
                            onClick = {
                                if (validatePassword(newPassword, confirmPassword)) {
                                    changePassword(user?.email, currentPassword, newPassword)
                                }
                            },
                        ) {
                            Text(
                                color = Color(0xFF004BA8),
                                text = "Change password"
                            )
                        }
                    }
                }


            }

        }
    }

    @Composable
    fun PasswordField(placeholder: String, value: String, onValueChange: (String) -> Unit) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(placeholder) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions.Default.copy(autoCorrect = false),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
        )
    }

    fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
