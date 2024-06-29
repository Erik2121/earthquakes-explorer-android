package com.example.earthquakes_explorer_v2.screens.ui.account

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AccountViewModel : ViewModel() {
    val currentPassword = MutableLiveData("")
    val newPassword = MutableLiveData("")
    val confirmPassword = MutableLiveData("")
}