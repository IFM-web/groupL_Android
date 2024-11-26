package com.ifm360.grouplapp.ifm.tickets

import androidx.lifecycle.ViewModel

class TicketViewModel: ViewModel() {
    var ticketType: String = ""
    var ticketCategory: String = ""
    var clientCode: String = ""
    var asmtId: String = ""
    var locationID: String = ""
    var companyCode: String = ""
    var priority: String = ""
}