package com.chethan.vidyarthibus.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BusRoute(
    val id: String = "",
    val routeNumber: String = "",
    val destination: String = "",
    val crowdStatus: Int = 0, // 0: Empty, 1: Seated, 2: Full
    val lastUpdated: Long = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)
