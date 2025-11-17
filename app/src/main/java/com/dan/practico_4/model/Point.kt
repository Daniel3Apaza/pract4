package com.dan.practico_4.model

import com.google.gson.annotations.SerializedName

data class Point(
    val id: Int,
    @SerializedName("route_id") val routeId: Int,
    @SerializedName("latitude") val lat: Double,
    @SerializedName("longitude") val lng: Double
)

