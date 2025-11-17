package com.dan.practico_4.data

import com.dan.practico_4.model.CreatePointBody
import com.dan.practico_4.model.CreateRouteBody
import com.dan.practico_4.model.Point
import com.dan.practico_4.model.Route
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // RUTAS
    @GET("api/routes/{username}")
    suspend fun getRoutesByUser(
        @Path("username") username: String
    ): List<Route>

    @POST("api/routes")
    suspend fun createRoute(
        @Body body: CreateRouteBody
    ): Route


    @DELETE("api/routes/{id}")
    suspend fun deleteRoute(
        @Path("id") id: Int
    )

    @PUT("api/routes/{id}")
    suspend fun renameRoute(
        @Path("id") id: Int,
        @Body body: CreateRouteBody
    ): Route

    // PUNTOS
    @GET("api/locations")
    suspend fun getAllPoints(): List<Point>

    @POST("api/locations")
    suspend fun createPoint(
        @Body body: CreatePointBody
    )

    @DELETE("api/locations/{id}")
    suspend fun deletePoint(
        @Path("id") pointId: Int
    )
}
