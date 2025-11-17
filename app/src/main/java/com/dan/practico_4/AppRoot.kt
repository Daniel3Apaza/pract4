package com.dan.practico_4

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.dan.practico_4.model.Route
import com.dan.practico_4.screen.MapScreen
import com.dan.practico_4.screen.RoutesScreen
import com.dan.practico_4.screen.SplashScreen
import com.dan.practico_4.vm.RoutesViewModel
import androidx.core.content.edit

private enum class Screen { Splash, Routes, Map }

@Composable
fun AppRoot(
    vm: RoutesViewModel,
    hasLocationPermission: Boolean
) {
    val context = LocalContext.current
    var screen by remember { mutableStateOf(Screen.Splash) }
    var username by remember { mutableStateOf("") }
    var selectedRoute by remember { mutableStateOf<Route?>(null) }

    when (screen) {
        Screen.Splash -> SplashScreen(
            onEnter = { u ->
                username = u.trim()

                // Guarda el usuario
                context.getSharedPreferences("prefs", Context.MODE_PRIVATE).edit {
                    putString("username", username)
                }
                vm.loadRoutes(username)

                screen = Screen.Routes
            }
        )

        Screen.Routes -> RoutesScreen(
            username = username,
            routes = vm.routes,
            loading = vm.loading,
            selectedRouteId = vm.selectedRouteId,
            onSelectRoute = vm::selectRoute,
            onRefresh = vm::loadRoutes,
            onCreateRoute = vm::createRoute,
            onOpen = { r ->
                selectedRoute = r
                screen = Screen.Map
            },
            renameRoute = vm::renameRoute,
            deleteRoute = vm::deleteRoute
        )

        Screen.Map -> {
            val route = selectedRoute ?: run {
                screen = Screen.Routes
                return
            }
            MapScreen(
                route = route,
                points = vm.points,
                onRefreshPoints = vm::loadPoints,
                onAddPoint = { r, lat, lng -> vm.addPointAndSave(r, lat, lng) },
                onDeletePoint = { r, pointId -> vm.deletePointAndSave(r, pointId) },
                myLocationEnabled = hasLocationPermission
            )
        }
    }
}
