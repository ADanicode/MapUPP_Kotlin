package com.example.mapupp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.mapupp.ui.login.*
import com.example.mapupp.ui.map.*
import com.example.mapupp.data.model.AlumnoDTO

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var loggedAlumno by remember { mutableStateOf<AlumnoDTO?>(null) }

            if (loggedAlumno == null) {
                LoginScreen(
                    viewModel = LoginViewModel(),
                    onLoginSuccess = { alumno -> loggedAlumno = alumno }
                )
            } else {
                MapScreen(
                    alumno = loggedAlumno!!,
                    viewModel = MapViewModel()
                )
            }
        }
    }
}