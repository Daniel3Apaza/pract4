package com.dan.practico_4.model

import com.google.gson.annotations.SerializedName

data class CreatePointBody(
    @SerializedName("route_id") val routeId: Int,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)


