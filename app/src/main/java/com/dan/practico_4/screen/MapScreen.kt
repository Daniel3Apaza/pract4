package com.dan.practico_4.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.dan.practico_4.R
import com.dan.practico_4.model.Point
import com.dan.practico_4.model.Route
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size

@Composable
fun MapScreen(
    route: Route,
    points: List<Point>,
    onRefreshPoints: (Int) -> Unit,
    onAddPoint: (Route, Double, Double) -> Unit,
    onDeletePoint: (Route, Int) -> Unit,
    myLocationEnabled: Boolean
) {
    val initialPosition =
        if (points.isNotEmpty()) {
        LatLng(points.first().lat, points.first().lng)
    } else {
        LatLng(-17.366, -66.158)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialPosition, 15f)
    }

    var selectedPointId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(route.id) {
        onRefreshPoints(route.id)
    }

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val center = cameraPositionState.position.target
                        onAddPoint(route, center.latitude, center.longitude)
                        selectedPointId = null
                    }
                ) {
                    Text("Marcar posición central")
                }

                if (selectedPointId != null) {
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        onClick = {
                            selectedPointId?.let { onDeletePoint(route, it) }
                            selectedPointId = null
                        }
                    ) {
                        Text("Eliminar punto")
                    }
                }
            }

        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = myLocationEnabled)//mi ubi
            ) {

                points.forEach { point ->
                    Marker(
                        state = MarkerState(position = LatLng(point.lat, point.lng)),
                        title = "Punto",
                        snippet = "${point.lat}, ${point.lng}",
                        anchor = androidx.compose.ui.geometry.Offset(0.5f, 1.0f),
                        onClick = {
                            selectedPointId = point.id
                            true
                        }
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.custommarker),
                contentDescription = "Marcador central",
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-24).dp)   // súbelo
                    .size(40.dp)
            )


            Text(
                text = route.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
        }
    }
}
