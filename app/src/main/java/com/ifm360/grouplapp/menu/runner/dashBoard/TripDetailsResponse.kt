package com.ifm360.grouplapp.runner.dashBoard

data class TripDetailsResponse(
    val status: String,
    val message: String,
    val `data`: List<Data>
) {
    data class Data(
        val tripId: Int,
        val userId: Int,
        val tripTypeId: Int,
        val assignedBy: String,
        val totalFare: String,
        val tripStatus: Int,
        val startDate: String,
        val endDate: String,
        val startTripComment: String,
        val endTripComment: String,
        val startMeterImage:String,
        val distanceTravelled: String,
        val endMeterImage:String,
        val startPoint: String,
        val endPoint: String,
        val expense: List<Expense>

    ) {
        data class Expense(
            val runnerTripDetailId: Int,
            val vehicleTypeId: Int,
            val startPoint: String,
            val destination: String,
            val fare: String,
            val image: String,
            val remark: String,
            val vehicleName: String
        )
    }
}