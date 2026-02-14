package com.example.mapupp.ui.map

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mapupp.data.model.AlumnoDTO
import com.example.mapupp.data.model.HorarioDTO
import com.example.mapupp.ui.theme.UPPGold
import com.example.mapupp.ui.theme.UPPPurple
import com.mapbox.bindgen.Value
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapInitOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.plugin.animation.flyTo
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.*
import java.text.Normalizer
import java.util.*

@Composable
fun MapScreen(alumno: AlumnoDTO, viewModel: MapViewModel) {
    val horariosRaw by viewModel.horarios.collectAsState()
    var showOnlyToday by remember { mutableStateOf(false) }
    var selectedLocationClasses by remember { mutableStateOf<List<HorarioDTO>?>(null) }
    var showProfile by remember { mutableStateOf(false) }
    var annotationManager by remember { mutableStateOf<CircleAnnotationManager?>(null) }

    val myStyle = "mapbox://styles/admc-dev/cml43322t001d01s26xh93o70?v=${System.currentTimeMillis()}"

    fun String.normalize(): String = Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase().trim()

    val currentDay = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Lunes"
            Calendar.TUESDAY -> "Martes"
            Calendar.WEDNESDAY -> "Miercoles"
            Calendar.THURSDAY -> "Jueves"
            Calendar.FRIDAY -> "Viernes"
            Calendar.SATURDAY -> "Sabado"
            else -> "Domingo"
        }
    }

    val filteredHorarios = remember(horariosRaw, showOnlyToday) {
        if (showOnlyToday) horariosRaw.filter { it.dia.normalize() == currentDay.normalize() }
        else horariosRaw
    }

    val currentDataForClick by rememberUpdatedState(filteredHorarios)

    LaunchedEffect(alumno.grupo) { viewModel.fetchHorarios(alumno.grupo) }

    LaunchedEffect(filteredHorarios, annotationManager) {
        annotationManager?.let { manager ->
            manager.deleteAll()
            filteredHorarios.groupBy { it.coordinates }.forEach { (coords, clases) ->
                if (coords.size == 2) {
                    val isToday = clases.any { it.dia.normalize() == currentDay.normalize() }
                    val options = CircleAnnotationOptions()
                        .withPoint(Point.fromLngLat(coords[1], coords[0]))
                        .withCircleRadius(18.0)
                        .withCircleColor(if (isToday) "#D48328" else "#51247A")
                        .withCircleStrokeWidth(3.0)
                        .withCircleStrokeColor("#FFFFFF")
                        .withData(com.google.gson.JsonObject().apply {
                            addProperty("lat", coords[0])
                            addProperty("lng", coords[1])
                        })
                    manager.create(options)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx, MapInitOptions(context = ctx, styleUri = myStyle)).apply {
                    mapboxMap.loadStyle(myStyle) { style ->
                        val manager = annotations.createCircleAnnotationManager()
                        manager.addClickListener(OnCircleAnnotationClickListener { annotation ->
                            val data = annotation.getData()?.asJsonObject
                            val lat = data?.get("lat")?.asDouble ?: 0.0
                            val lng = data?.get("lng")?.asDouble ?: 0.0
                            selectedLocationClasses = currentDataForClick.filter {
                                it.coordinates[0] == lat && it.coordinates[1] == lng
                            }
                            true
                        })
                        annotationManager = manager
                        style.setStyleImportConfigProperty("basemap", "lightPreset", Value("night"))
                        style.setStyleImportConfigProperty("basemap", "showRain", Value(true))
                    }
                }
            },
            update = { view ->
                if (filteredHorarios.isNotEmpty() && selectedLocationClasses == null) {
                    val target = Point.fromLngLat(filteredHorarios[0].coordinates[1], filteredHorarios[0].coordinates[0])
                    view.mapboxMap.setCamera(CameraOptions.Builder().center(target).zoom(17.5).build())
                }
            }
        )

        Column(modifier = Modifier.align(Alignment.TopEnd).padding(16.dp), horizontalAlignment = Alignment.End) {
            IconButton(onClick = { showProfile = true }, modifier = Modifier.size(56.dp).background(UPPPurple, RoundedCornerShape(28.dp))) {
                Icon(Icons.Default.AccountCircle, null, tint = Color.White)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (showOnlyToday) "Hoy: $currentDay" else "Horario Completo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UPPPurple)
                    Switch(checked = showOnlyToday, onCheckedChange = { showOnlyToday = it; selectedLocationClasses = null },
                        colors = SwitchDefaults.colors(checkedThumbColor = UPPGold, checkedTrackColor = UPPPurple))
                }
            }
        }

        AnimatedVisibility(visible = selectedLocationClasses != null, enter = slideInVertically(initialOffsetY = { it }) + fadeIn(), exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(), modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
            selectedLocationClasses?.let { lista ->
                Card(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(15.dp)) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("📍 Aula: ${lista.firstOrNull()?.aula ?: ""}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = UPPPurple)
                            Icon(Icons.Default.Close, null, modifier = Modifier.clickable { selectedLocationClasses = null })
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        LazyColumn {
                            items(lista) { clase ->
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(clase.materia, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                                    Text("⏰ ${clase.horario} - ${clase.dia}", fontSize = 15.sp, color = Color.Gray)
                                }
                                if (lista.last() != clase) HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                            }
                        }
                    }
                }
            }
        }

        if (showProfile) {
            AlertDialog(onDismissRequest = { showProfile = false }, confirmButton = { TextButton(onClick = { showProfile = false }) { Text("Cerrar") } },
                title = { Text(alumno.name, fontWeight = FontWeight.Bold) }, text = { Text("Matrícula: ${alumno.matricula}\nGrupo: ${alumno.grupo}") })
        }
    }
}