package com.dan.practico_4.vm

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dan.practico_4.data.Repository
import com.dan.practico_4.model.Point
import com.dan.practico_4.model.Route
import kotlinx.coroutines.launch

class RoutesViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("prefs", 0)
    private val repo = Repository()

    var routes by mutableStateOf<List<Route>>(emptyList())
        private set

    var points by mutableStateOf<List<Point>>(emptyList())
        private set

    var loading by mutableStateOf(false)
        private set

    var selectedRouteId by mutableStateOf<Int?>(null)
        private set

    private fun currentUser(): String {
        val user = prefs.getString("username", "") ?: ""
        return user
    }

    fun selectRoute(id: Int) {
        selectedRouteId = id
    }

    fun loadRoutes(username: String = currentUser()) = viewModelScope.launch {
        loading = true
        try {
            routes = repo.getRoutes(username)
        } catch (e: Exception) {
            e.printStackTrace()
            routes = emptyList()
        } finally {
            loading = false
        }
    }

    fun createRoute(name: String, username: String = currentUser()) = viewModelScope.launch {
        try {
            val created = repo.createRoute(name, username)
            routes = routes + created
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            loadRoutes(username)
        }
    }

    fun renameRoute(id: Int, name: String, username: String = currentUser()) =
        viewModelScope.launch {
            try {
                repo.renameRoute(id, name, username)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                loadRoutes(username)
            }
        }

    fun deleteRoute(id: Int, username: String = currentUser()) = viewModelScope.launch {
        try {
            repo.deleteRoute(id)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (selectedRouteId == id) selectedRouteId = null
            loadRoutes(username)
        }
    }

    fun loadPoints(routeId: Int) = viewModelScope.launch {
        try {
            points = repo.getPoints(routeId)
        } catch (e: Exception) {
            e.printStackTrace()
            points = emptyList()
        }
    }

    fun addPointAndSave(route: Route, lat: Double, lng: Double) = viewModelScope.launch {
        try {
            points = repo.addPoint(route.id, lat, lng)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deletePointAndSave(route: Route, pointId: Int) = viewModelScope.launch {
        try {
            repo.deletePoint(pointId)
            points = repo.getPoints(route.id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
