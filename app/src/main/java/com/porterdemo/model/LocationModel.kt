package com.porterdemo.model

data class LocationModel(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val city: String = "",
    val state: String = ""
)

data class RoutePoint(
    val lat: Double,
    val lng: Double
)