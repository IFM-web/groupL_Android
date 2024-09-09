package com.ifm360.grouplapp.runner.dashBoard

data class RunningTripResponse(
    var status: String,
    var message: String,
    var `data`: List<Data>
)
{
    data class Data(
        var tripId: Int,
        var userId: Int,
        var tripTypeId: Int,
        var assignedBy: String,
        var totalFare: String,
        var tripStatus: Int,
        var startDate: String,
        var endDate: String,
        var createdDate: String,
        var startTripComment: String,
        var endTripComment: String,
        var startPoint: String,
        var endPoint: String,
        var expense: List<Expense>,
        var distanceTravelled: String,
        var startKilometer: String,
        var endKilometer: String,
        var startMeterImage: String,
        var endMeterImage: String,
        var vehicleTypeId: Int
    ) {
        data class Expense(
            var runner_trip_detail_id: Int,
            var vehicle_type_id: Int,
            var start_point: String,
            var destination: String,
            var fare: String,
            var image: String,
            var remark: String,
            var vehicleName:String
        )
    }
}


/*
{
    data class Data(
        var tripId: Int,
        var userId: Int,
        var tripTypeId: Int,
        var assignedBy: String,
        var totalFare: String,
        var distanceTravelled: String,
        var tripStatus: Int,
        var startDate: String,
        var endDate: String,
        var startKilometer: String,
        var endKilometer: String,
        var startMeterImage: Any,
        var endMeterImage: Any,
        var createdDate: String,
        var vehicleTypeId: Int,
        var startPoint: String,
        var destination: String,
        var fare: Any,
        var image: Any,
        var remark: String
    )
}*/
