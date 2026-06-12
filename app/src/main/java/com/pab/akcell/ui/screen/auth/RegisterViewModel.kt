package com.pab.akcell.ui.screen.auth

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pab.akcell.data.local.database.AppDatabase
import com.pab.akcell.data.local.entity.UserEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()

    var isSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            errorMessage = null
            
            if (username.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                errorMessage = "Semua field harus diisi"
                return@launch
            }

            if (password != confirmPassword) {
                errorMessage = "Konfirmasi password tidak cocok"
                return@launch
            }

            isLoading = true
            // Simulate network delay for better UX feel with the loading indicator
            delay(1000)

            if (userDao.getUserByUsername(username) != null) {
                errorMessage = "Username sudah digunakan"
                isLoading = false
                return@launch
            }

            if (userDao.getUserByEmail(email) != null) {
                errorMessage = "Email sudah digunakan"
                isLoading = false
                return@launch
            }

            val user = UserEntity(
                username = username,
                email = email,
                password = password,
                role = "pelanggan",
                balance = 0,
                pin = null
            )

            userDao.insert(user)
            isLoading = false
            isSuccess = true
        }
    }

    fun clearError() {
        errorMessage = null
    }
}
