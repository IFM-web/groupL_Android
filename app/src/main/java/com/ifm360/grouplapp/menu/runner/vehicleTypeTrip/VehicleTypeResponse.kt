package com.ifm360.grouplapp.runner.vehicleTypeTrip

data class VehicleTypeResponse(
    var status: String,
    var message: String,
    var `data`: List<Data>
) {
    data class Data(
        var vehicleTypeId: Int,
        var vehicleName: String,
        var vehicleType: Int,
        var description: String
    )
}