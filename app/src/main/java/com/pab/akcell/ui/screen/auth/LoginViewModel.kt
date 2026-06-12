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

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val userDao = db.userDao()

    var loginResult by mutableStateOf<UserEntity?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun login(username: String, password: String) {
        viewModelScope.launch {
            errorMessage = null
            if (username.isBlank() || password.isBlank()) {
                errorMessage = "Username dan Password tidak boleh kosong"
                return@launch
            }
            
            isLoading = true
            // Memberikan sedikit delay agar transisi UI terasa lebih smooth
            delay(800)
            
            val user = userDao.login(username, password)
            if (user != null) {
                loginResult = user
            } else {
                errorMessage = "Username atau Password salah"
            }
            isLoading = false
        }
    }

    fun clearError() {
        errorMessage = null
    }
}
