package com.lalampah.display.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

data class ApiResponse<T>(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T?
)

data class BusDetailDto(
    @SerializedName("id") val id: Long,
    @SerializedName("plate_number") val plateNumber: String,
    @SerializedName("operator_name") val operatorName: String,
    @SerializedName("driver_name") val driverName: String?,
    @SerializedName("driver_id") val driverId: Long?,
    @SerializedName("capacity") val capacity: Int,
    @SerializedName("current_passengers") val currentPassengers: Int,
    @SerializedName("status") val status: String,
    @SerializedName("current_lat") val currentLat: Double,
    @SerializedName("current_lng") val currentLng: Double,
    @SerializedName("route") val route: RouteDetailDto?,
    @SerializedName("tickets") val recentTickets: List<RecentTicketDto>?
)

data class RouteDetailDto(
    @SerializedName("id") val id: Long,
    @SerializedName("code") val code: String,
    @SerializedName("name") val name: String,
    @SerializedName("origin") val origin: String,
    @SerializedName("destination") val destination: String,
    @SerializedName("fare") val fare: Long,
    @SerializedName("color_hex") val colorHex: String?,
    @SerializedName("stops") val stops: List<BusStopDto>?
)

data class BusStopDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("sequence_order") val sequenceOrder: Int,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("has_shelter") val hasShelter: Boolean = true
)

data class RecentTicketDto(
    @SerializedName("id") val id: Long,
    @SerializedName("ticket_code") val ticketCode: String,
    @SerializedName("user_id") val userId: Long?,
    @SerializedName("fare") val fare: Long,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("user") val user: TicketUserDto?
)

data class TicketUserDto(
    @SerializedName("id") val id: Long?,
    @SerializedName("name") val name: String?,
    @SerializedName("username") val username: String?,
    @SerializedName("nip") val nip: String?,
    @SerializedName("role") val role: String?
)

data class OnboardSyncRequest(
    @SerializedName("driver_id") val driverId: Long? = null,
    @SerializedName("driver_name") val driverName: String? = null,
    @SerializedName("driver_nip") val driverNip: String? = null,
    @SerializedName("current_passengers") val currentPassengers: Int? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("status") val status: String? = null
)

data class PayBusBarcodeRequest(
    @SerializedName("barcode_payload") val barcodePayload: String,
    @SerializedName("payment_method") val paymentMethod: String = "QRIS Dinamis"
)

interface DisplayApiService {

    @GET("buses")
    suspend fun getAllBuses(): Response<ApiResponse<List<BusDetailDto>>>

    @GET("buses/{id}")
    suspend fun getBusDetail(
        @Path("id") busId: Long
    ): Response<ApiResponse<BusDetailDto>>

    @GET("routes")
    suspend fun getAllRoutes(): Response<ApiResponse<List<RouteDetailDto>>>

    @GET("routes/{code}")
    suspend fun getRouteDetail(
        @Path("code") code: String
    ): Response<ApiResponse<RouteDetailDto>>

    @POST("buses/{id}/onboard-sync")
    suspend fun syncOnboardData(
        @Path("id") busId: Long,
        @Body request: OnboardSyncRequest
    ): Response<ApiResponse<Any>>

    @POST("tickets/pay-bus-barcode")
    suspend fun payBusBarcode(
        @Body request: PayBusBarcodeRequest
    ): Response<ApiResponse<Any>>
}
