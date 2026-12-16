package com.lalampah.display.data.model

import androidx.annotation.RawRes
import com.lalampah.display.R

enum class HalteZone(
    val title: String,
    val badgeLabel: String,
    val description: String
) {
    HERITAGE(
        title = "Zona Heritage Sejarah",
        badgeLabel = "HERITAGE",
        description = "Kawasan Cagar Budaya & Perjuangan"
    ),
    BUDAYA(
        title = "Zona Seni & Budaya",
        badgeLabel = "SENI & BUDAYA",
        description = "Sentra Tradisi & Musik Parahyangan"
    ),
    EDUKASI_PINGGIRAN(
        title = "Zona Kampus & Gerbang Kota",
        badgeLabel = "EDUKASI & HUB",
        description = "Kawasan Akademik & Terminal Hub"
    ),
    PERDAGANGAN(
        title = "Zona Sentra Niaga",
        badgeLabel = "SENTRA NIAGA",
        description = "Pusat Perbelanjaan & Niaga Rakyat"
    )
}

data class HalteStop(
    val id: Long,
    val name: String,
    val sequenceOrder: Int,
    val latitude: Double,
    val longitude: Double,
    val hasShelter: Boolean = true,
    val zone: HalteZone = HalteZone.HERITAGE,
    val anthemTitle: String = "Anthem Halo-Halo Bandung",
    @RawRes val chimeResId: Int = R.raw.chime_halo_halo_bandung
)

data class RouteInfo(
    val id: Long,
    val code: String,
    val name: String,
    val origin: String,
    val destination: String,
    val fare: Long,
    val colorHex: String,
    val stops: List<HalteStop>
)

data class DriverProfile(
    val id: Long,
    val nip: String,
    val name: String,
    val phone: String,
    val pin: String,
    val defaultShift: String,
    val avatarInitials: String
)

data class BusInfo(
    val id: Long,
    val plateNumber: String,
    val operatorName: String,
    val driverName: String,
    val driverId: Long = 1L,
    val currentShift: String = "Shift 1 (Pagi)",
    val capacity: Int,
    val currentPassengers: Int,
    val status: String,
    val currentLat: Double,
    val currentLng: Double,
    val route: RouteInfo
) {
    val occupancyPercent: Int
        get() = if (capacity > 0) ((currentPassengers.toDouble() / capacity.toDouble()) * 100).toInt() else 0

    val paymentQrPayload: String
        get() = "LALAMPAH-BUS:$id:$plateNumber:${route.code}:${route.origin}:${route.destination}:${route.fare}"
}

data class PaymentNotificationEvent(
    val ticketCode: String,
    val passengerName: String,
    val fare: Long,
    val paymentMethod: String,
    val timestamp: String,
    val newPassengerCount: Int
)

data class OnboardTransaction(
    val id: String,
    val ticketCode: String,
    val passengerName: String,
    val userIdentifier: String? = null,
    val isGuest: Boolean = false,
    val paymentMethod: String,
    val fare: Long = 5000L,
    val timestamp: String,
    val halteName: String = "Halte Alun-Alun Bandung",
    val status: String = "LUNAS"
)

