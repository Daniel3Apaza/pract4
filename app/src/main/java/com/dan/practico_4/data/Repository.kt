package com.dan.practico_4.data

import com.dan.practico_4.model.CreatePointBody
import com.dan.practico_4.model.CreateRouteBody
import com.dan.practico_4.model.Point
import com.dan.practico_4.model.Route

class Repository(
    private val api: ApiService = RetrofitClient.api
) {
    suspend fun addPoint(routeId: Int, lat: Double, lng: Double): List<Point> {
        val body = CreatePointBody(
            routeId = routeId,
            latitude = lat,
            longitude = lng
        )
        api.createPoint(body)
        return getPoints(routeId)
    }

    suspend fun deletePoint(pointId: Int) {
        api.deletePoint(pointId)
    }

    suspend fun getPoints(routeId: Int): List<Point> {
        val all = api.getAllPoints()
        return all.filter { it.routeId == routeId }
    }

    //RUTA
    suspend fun getRoutes(username: String): List<Route> {
        val u = username.trim()
        if (u.isEmpty()) return emptyList()

        val server = api.getRoutesByUser(u)
        return server.filter { it.username.equals(u, ignoreCase = true) }
    }

    suspend fun createRoute(name: String, username: String): Route {
        return api.createRoute(CreateRouteBody(name.trim(), username.trim()))
    }

    suspend fun deleteRoute(id: Int) {
        api.deleteRoute(id)
    }

    suspend fun renameRoute(id: Int, name: String, username: String) {
        api.renameRoute(id, CreateRouteBody(name.trim(), username.trim()))
    }

}
