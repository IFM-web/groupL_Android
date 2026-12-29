package com.ifm360.grouplapp.modelclasses.loginby_pin

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("EmployeeDetailsTable")
data class LoginByPINResponseItem(
   @PrimaryKey(autoGenerate = true)
   var id:Int=0 ,
   val Designation: String="",
   val DesignationCode: String="",
   val EmpName: String="",
   val EmpNumber: String="",
   val LocationAutoID: String="",
   val MessageID: String="",
   val MessageString: String="",
   var pin:String="",
   var mobileNumber:String="",
   var CompanyCode:String = "",
   var ClientName:String = "",
   var CompanyDesc:String = "",
   var Isrunnner:String = "",
   var dex_runner_username:String = "",
   var UserSessionID:String = "",
   var EmpImage:String = "",
   var ImageBase64String:String = ""



)