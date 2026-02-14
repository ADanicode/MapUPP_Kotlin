package com.example.mapupp.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapupp.data.model.HorarioDTO
import com.example.mapupp.data.network.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MapViewModel : ViewModel() {
    private val _horarios = MutableStateFlow<List<HorarioDTO>>(emptyList())
    val horarios: StateFlow<List<HorarioDTO>> = _horarios

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://mapupp.onrender.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(ApiService::class.java)

    fun fetchHorarios(grupo: String) {
        viewModelScope.launch {
            try {
                val lista = apiService.getHorarios(grupo)
                _horarios.value = lista
            } catch (e: Exception) {
                _horarios.value = emptyList()
            }
        }
    }
}