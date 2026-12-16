package com.lalampah.display.utils

import kotlin.math.*

object GeoUtils {
    private const val EARTH_RADIUS_METERS = 6371000.0

    /**
     * Calculates geodesic distance in meters using Haversine formula
     */
    fun calculateDistanceMeters(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)

        val a = sin(dLat / 2).pow(2.0) +
                cos(rLat1) * cos(rLat2) * sin(dLng / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_METERS * c
    }

    /**
     * Estimates remaining travel time in minutes based on distance and average transit speed (25 km/h)
     */
    fun estimateMinutes(distanceMeters: Double, averageSpeedKmh: Double = 25.0): Int {
        val speedMps = (averageSpeedKmh * 1000.0) / 3600.0
        val seconds = distanceMeters / max(speedMps, 1.0)
        return ceil(seconds / 60.0).toInt().coerceAtLeast(1)
    }
}
