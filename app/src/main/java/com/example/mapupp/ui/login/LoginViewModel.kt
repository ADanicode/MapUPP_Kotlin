package com.example.mapupp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapupp.data.model.AlumnoDTO
import com.example.mapupp.data.model.LoginRequest
import com.example.mapupp.data.network.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<LoginState>(LoginState.Idle)
    val uiState: StateFlow<LoginState> = _uiState

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://mapupp.onrender.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(ApiService::class.java)

    fun login(matricula: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = LoginState.Loading
            try {
                val response = apiService.login(LoginRequest(matricula, pass))
                if (response.isSuccessful) {
                    _uiState.value = LoginState.Success(response.body()!!.usuario)
                } else {
                    _uiState.value = LoginState.Error("Credenciales incorrectas")
                }
            } catch (e: Exception) {
                _uiState.value = LoginState.Error(e.message ?: "Error de conexión")
            }
        }
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val alumno: AlumnoDTO) : LoginState()
    data class Error(val msg: String) : LoginState()
}