package com.ifm360.grouplapp.ifm.tickets

data class AssignTicketResponse(
    val ClientName: String,
    val SiteName: String,
    val TicketNo: String,
    val TicketType:String,
    val TicketCategory:String,
    val AssignmentDate:String
)
