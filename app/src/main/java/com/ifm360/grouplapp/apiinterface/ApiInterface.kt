package com.ifm360.grouplapp.apiinterface

import ShiftSelectionResponse
import com.google.gson.JsonElement
import com.ifm360.groupL.activities.checklists.checklist__model.CheckListModel
import com.ifm360.groupL.activities.checklists.housekeeping_model.ViewPhotoResponse
import com.ifm360.groupL.activities.tasks.taskapi_response.TaskApiResponse
import com.ifm360.grouplapp.ifm.tickets.TicketCategoryResponse
import com.ifm360.grouplapp.ifm.tickets.TicketTypeResponse
import com.ifm360.grouplapp.ifm.visits.CheckListFm
import com.ifm360.grouplapp.menu.attendregular.AttendRegulStatusListResponse
import com.ifm360.grouplapp.menu.material.response.MaterialConsumeResponse
import com.ifm360.grouplapp.menu.material.response.MaterialConsumptionModel
import com.ifm360.grouplapp.menu.material.response.MaterialEnableDateResponse
import com.ifm360.grouplapp.menu.material.response.MaterialListResponse
import com.ifm360.grouplapp.menu.material.response.MaterialNameResponse
import com.ifm360.grouplapp.menu.material.response.MaterialPriceResponse
import com.ifm360.grouplapp.menu.material.response.MaterialUnitResponse
import com.ifm360.grouplapp.menu.musters.AttendanceMusterResponse
import com.ifm360.grouplapp.menu.resgination.ResgnRecordsResponse
import com.ifm360.grouplapp.menu.resgination.ResignationDetailsList
import com.ifm360.grouplapp.modelclasses.LeaveRecordResponseItem
import com.ifm360.grouplapp.modelclasses.attendance_response.AttendanceResponse
import com.ifm360.grouplapp.modelclasses.daily_attendance_model.DailyAttendanceModel
import com.ifm360.grouplapp.modelclasses.document_images_model.DocumentImagesModel
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GeoMappedResponse
import com.ifm360.grouplapp.modelclasses.geomappedsite_model.GetGeoMappedSmartFm
import com.ifm360.grouplapp.modelclasses.header_list_response_model.HeaderResponseModel
import com.ifm360.grouplapp.modelclasses.loginby_pin.LoginByPINResponse
import com.ifm360.grouplapp.modelclasses.postmodel.PostModel
import com.ifm360.grouplapp.modelclasses.shiftwithtime_model.ShiftWithTimeResponse
import com.ifm360.grouplapp.modelclasses.verifymobile.OtpSend
import com.ifm360.grouplapp.modelclasses.verifymobile.VerifyOtpResponse

import com.ifm360.grouplapp.task.DataTypeMaster
import com.ifm360.grouplapp.task.ImageAddingModel
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiInterface {
    @FormUrlEncoded
    @POST("AppVersionForUpdate")
    fun appUpdateCheck(
        @Field("connectionKey") connectionKey: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("ValidateEmployeeByMobile")
    fun validateMobileNumber(
        @Field("connectionKey") connectionKey: String,
        @Field("mobileNumber") mobileNumber: String
    ): Call<VerifyOtpResponse>

    @FormUrlEncoded
    @POST("ValidateEmployeeByEmployeeID")
    fun validateEmployeeId(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpId") EmpId: String
    ): Call<VerifyOtpResponse>

    @FormUrlEncoded
    @POST("PinGenerationByEmpIDFCM")
    fun pinGenerationByEmpId(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("PIN") PIN: String,
        @Field("OSType") OSType: String,
        @Field("FCMId") FCMId: String,
    ): Call<VerifyOtpResponse>

    @FormUrlEncoded
    @POST("LoginByEmpIDFCMIMEI")
    fun loginByemployeeId(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("PIN") PIN: String,
        @Field("OSType") OSType: String,
        @Field("FCMId") FCMId: String,
        @Field("IMEI")IMEI:String
    ): Call<LoginByPINResponse>

    @FormUrlEncoded
    @POST("SendOTP")
    fun registeredMobileNumber(
        @Field("connectionKey") connectionKey: String,
        @Field("mobileNumber") mobileNumber: String
    ): Call<OtpSend>

    @FormUrlEncoded
    @POST("PinGenerationFCM")
    fun pinGeneraton(
        @Field("connectionKey") connectionKey: String,
        @Field("mobileNumber") mobileNumber: String,
        @Field("PIN") PIN: String,
        @Field("OSType") OSType: String,
        @Field("FCMId") FCMId: String,
    ): Call<VerifyOtpResponse>


    @FormUrlEncoded
    @POST("LoginByPinFCMIMEI")
    fun loginByPIN(
        @Field("connectionKey") connectionKey: String,
        @Field("mobileNumber") mobileNumber: String,
        @Field("PIN") PIN: String,
        @Field("OSType") OSType: String,
        @Field("FCMId") FCMId: String,
        @Field("IMEI") IMEI: String
    ): Call<LoginByPINResponse>

    @FormUrlEncoded
    @POST("VerifyOTP")
    fun verifyMobileNumber(
        @Field("connectionKey") connectionKey: String,
        @Field("mobileNumber") mobileNumber: String,
        @Field("OTP") OTP: String
    ): Call<VerifyOtpResponse>


    @FormUrlEncoded
    @POST("GetStandardShifts")
    fun shiftSelectionApi(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
    ): Call<ShiftSelectionResponse>

    @FormUrlEncoded
    @POST("GetEmpMappedSites")
    fun getGeoMappedSites(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("LocationAutoId") LocationAutoID: String,
    ): Call<GeoMappedResponse>

    @FormUrlEncoded
    @POST("GetMaterialEnableDate")
    fun getMaterialEnableDateAndTime(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
    ): Call<List<MaterialEnableDateResponse>>

    @FormUrlEncoded
    @POST("GetEmpProfile")
    fun getEmpProfile(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("LocationAutoId") LocationAutoID: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("InsertEmployeeImage")
    fun updateProfileImage(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoId") LocationAutoID: String,
        @Field("EmpID") EmpID: String,
        @Field("EmpBase64") EmpBase64: String

    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetGeoMappedSitesSmartFM")
    fun getGeoMappedSitesName(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoId") LocationAutoID: String,
        @Field("Latitude") Latitude: String,
        @Field("Longitude") Longitude: String,
    ): Call<GetGeoMappedSmartFm>

    @FormUrlEncoded
    @POST("GetGeoMappedSitesSmartFM")
    fun getGeoMappedSitesFm(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoId") LocationAutoID: String,
        @Field("Latitude") Latitude: String,
        @Field("Longitude") Longitude: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetVisitTypeSmartFM")
    fun getVisitTypeFm(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("asmtID") asmtID: String,
    ): Call<JsonElement>


    @FormUrlEncoded
    @POST("GetEmployeeAttendanceDaily")
    fun getAttendancDaily(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtId") AsmtId: String,
        @Field("shift") shift: String,
        @Field("EmployeeNumber") EmployeeNumber: String
    ): Call<DailyAttendanceModel>

    @FormUrlEncoded
    @POST("InsertEmployeeAttendance")
    fun insertAttendance(
        @Field("connectionKey") connectionKey: String,
        @Field("IMEI") IMEI: String,
        @Field("userId") userId: String,
        @Field("AsmtID") AsmtID: String,
        @Field("employeeNumber") employeeNumber: String,
        @Field("InOutStatus") InOutStatus: String,
        @Field("DutyDateTime") DutyDateTime: String,
        @Field("latitude") latitude: String,
        @Field("longitude") longitude: String,
        @Field("altitude") altitude: String,
        @Field("employeeImageBase64") employeeImageBase64: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("ClientCode") ClientCode: String,
        @Field("ShiftCode") ShiftCode: String,
        @Field("LocationName") LocationName: String,
        @Field("Post") Post: String,
    ): Call<AttendanceResponse>


    @FormUrlEncoded
    @POST("GetEmployeeAttendanceDailyWithShift")
    fun getAttendancDailyWithShift(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtId") AsmtId: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("EmployeeNumber") EmployeeNumber: String
    ): Call<ShiftWithTimeResponse>

    @FormUrlEncoded
    @POST("GetEmployeeAttendanceDailyInternal")
    fun getEmployeeAttendanceDailyInternal(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeNumber") EmployeeNumber: String
    ): Call<ShiftWithTimeResponse>

    @FormUrlEncoded
    @POST("GetClientTourCode")
    fun getTourTasks(
        @Field("connectionKey") connectionKey: String,
        @Field("clientCode") clientCode: String,
    ): Call<TaskApiResponse>

    @FormUrlEncoded
    @POST("InsertClientChecklistImageUpdated")
    fun insertCheckListImageHouseKeeping(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("ChecklistImageBase64") ChecklistImageBase64: String,
        @Field("AsmtID") AsmtID: String?,
        @Field("EmpID") EmpID: String,
    ): Call<ImageAddingModel>


    @FormUrlEncoded
    @POST("InsertClientChecklistImageBefore")
    fun insertCheckListImageBefore(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("ChecklistImageBase64") ChecklistImageBase64: String,
        @Field("AsmtID") AsmtID: String?,
        @Field("EmpID") EmpID: String,
    ): Call<ImageAddingModel>

    @FormUrlEncoded
    @POST("InsertClientChecklistImageAfter")
    fun insertCheckListImageAfter(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("ChecklistImageAfterBase64") ChecklistImageAfterBase64: String,
        @Field("AsmtID") AsmtID: String?,
        @Field("EmpID") EmpID: String,
    ): Call<ImageAddingModel>

    @FormUrlEncoded
    @POST("UpdateChecklistStatus")
    fun updateChecklistStatustoCompletedHouseKeeping(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("EmpCode") EmpCode: String,
        @Field("Remarks") Remarks: String,
        @Field("AsmtID") AsmtID: String?,
        @Field("LocationAutoID") LocationAutoID: String?,
    ): Call<ImageAddingModel>

    @FormUrlEncoded
    @POST("UpdateChecklistStatusUpdated")
    fun updateChecklistStatustoCompletedHouseKeepingEx(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("EmpCode") EmpCode: String,
        @Field("Remarks") Remarks: String,
        @Field("AsmtID") AsmtID: String?,
        @Field("LocationAutoID") LocationAutoID: String?,
    ): Call<ImageAddingModel>

    @FormUrlEncoded
    @POST("GetClientChecklistImage")
    fun getChecklistImageUpdatedHouseKeeping(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("EmpID") EmpID: String,

        ): Call<ViewPhotoResponse>

    @FormUrlEncoded
    @POST(" GetClientChecklistImageBefore")
    fun getChecklistImageUpdatedBefore(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("EmpID") EmpID: String,

        ): Call<ViewPhotoResponse>

    @FormUrlEncoded
    @POST("GetClientChecklistImageAfter")
    fun getChecklistImageUpdatedAfter(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("EmpID") EmpID: String,

        ): Call<ViewPhotoResponse>

    @FormUrlEncoded
    @POST("GetChecklistName")
    fun getChecklistName(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("EmpID") EmpID: String
    ): Call<CheckListModel>

    @FormUrlEncoded
    @POST("GetDataTypeMaster")
    fun getDataTypeMasterApi(
        @Field("connectionKey") connectionKey: String
    ): Call<DataTypeMaster>


    @FormUrlEncoded
    @POST("GetChecklistHeader")
    fun getChecklistHeader(
        @Field("connectionKey") connectionKey: String,
        @Field("clientCode") clientCode: String,
    ): Call<HeaderResponseModel>

    @FormUrlEncoded
    @POST("GetEmployeeDocs")
    fun getEmployeeDocs(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("DocType") DocType: String
    ): Call<DocumentImagesModel>


    @FormUrlEncoded
    @POST("InsertRegisterEntry")
    fun insertRegisterEntry(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("EmployeeName") EmployeeName: String,
        @Field("VisitorImageBase64") VisitorImageBase64: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("ClientCode") ClientCode: String,
        @Field("VisitorName") VisitorName: String,
        @Field("Purpose") Purpose: String,
        @Field("Mobile") Mobile: String,
    ): Call<VerifyOtpResponse>

    /*@FormUrlEncoded
    @POST("InsertClientChecklistImage")
    fun insertCheckListImageHouseKeeping(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("TourAutoId") TourAutoId: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistAutoID") ChecklistAutoID: String,
        @Field("ChecklistImageBase64") ChecklistImageBase64: String,
        @Field("EmpID") EmpID: String,
    ): Call<ImageAddingModel>*/


    @FormUrlEncoded
    @POST("GetSitesPost")
    fun getSitesPost(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtId") AsmtId: String,
    ): Call<PostModel>


    @FormUrlEncoded
    @POST("GetGeoMappedSitesBasisOfPost")
    fun getGeoMappedSitesBasisOfPost(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Latitude") Latitude: String,
        @Field("Longitude") Longitude: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("PostAutoID") PostAutoID: String,
    ): Call<VerifyOtpResponse>

    @FormUrlEncoded
    @POST("InsertEmpLocationHalfHourly")
    fun insertEmpLocationHalfHourly(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Latitude") Latitude: String,
        @Field("Longitude") Longitude: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("PostAutoID") PostAutoID: String,
        @Field("EmpNo") EmpNo: String,
        @Field("GeoLocation") GeoLocation: String,
    ): Call<JsonElement>


    @FormUrlEncoded
    @POST("InsertOutOfRangeEmpDetails")
    fun insertOutOfRangeEmpDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Latitude") Latitude: String,
        @Field("Longitude") Longitude: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("PostAutoID") PostAutoID: String,
        @Field("EmpNo") EmpNo: String,
        @Field("GeoLocation") GeoLocation: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("ApplyForLeave")
    fun applyForLeave(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("LeaveType") LeaveType: String,
        @Field("LeaveReason") LeaveReason: String,
        @Field("FromDateTime") FromDateTime: String,
        @Field("ToDateTime") ToDateTime: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("ApplyMultipleLeaves")
    fun applyForMultipleLeave(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("LeaveRecord")
    fun getLeaveRecord(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Year") Year: String,
        @Field("Month") Month: String,
    ): Call<List<LeaveRecordResponseItem>>

    @FormUrlEncoded
    @POST("AttendanceMuster")
    fun getAttendanceMuster(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("Year") Year: String,
        @Field("Month") Month: String,
    ): Call<List<AttendanceMusterResponse>>

    @FormUrlEncoded
    @POST("GetVisitChecklistSmartFM")
    fun getVisitCheckListFm(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("VisitType") VisitType: String,
        @Field("asmtID") asmtID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("LeaveApplicationStatus")
    fun getLeaveStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Year") Year: String,
        @Field("Month") Month: String,
    ): Call<List<LeaveRecordResponseItem>>

    @FormUrlEncoded
    @POST("AttendanceRegularization")
    fun applyForAttRegul(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("ClientSiteName") ClientSiteName: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("EmployeeName") EmployeeName: String,
        @Field("Designation") Designation: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Date") Date: String,
        @Field("FromTime") FromTime: String,
        @Field("ToTime") ToTime: String,
        @Field("Remarks") Remarks: String,
        @Field("ShiftCode") ShiftCode: String,
        @Field("ShiftDetails") ShiftDetails: String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("OutDuty")
    fun applyForOutDuty(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("ClientSiteName") ClientSiteName: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("EmployeeName") EmployeeName: String,
        @Field("Designation") Designation: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("Date") Date: String,
        @Field("FromTime") FromTime: String,
        @Field("ToTime") ToTime: String,
        @Field("Remarks") Remarks: String,
        @Field("ShiftCode") ShiftCode: String,
        @Field("ShiftDetails") ShiftDetails: String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertVisitChecklistSmartFMJson")
    fun insertVisitCkl(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
        /* @Field("ClientCode") ClientCode: String,
         @Field("Designation") Designation: String,
         @Field("VisitType") VisitType: String,
         @Field("VisitAutoID") VisitAutoID: String,
         @Field("Remarks") Remarks: String,
         @Field("empID") empID: String,
         @Field("empName")empName:String,
         @Field("asmtID") asmtID: String,*/
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertVisitChecklistImageSmartFM")
    fun insertVisitImage(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("VisitType") VisitType: String,
        @Field("VisitAutoID") VisitAutoID: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("VisitChecklistImageBase64") VisitChecklistImageBase64: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetVisitChecklistImageSmartFM")
    fun getVisitImage(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("VisitType") VisitType: String,
        @Field("VisitAutoID") VisitAutoID: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetVisitChecklistImageStatus")
    fun getVisitImageStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("VisitType") VisitType: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("InsertVisitChecklistMOMSmartFM")
    fun insertVisitMoM(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("VisitType") VisitType: String,
        @Field("Remarks") Remarks: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertVisitChecklistClientDetailsSmartFM")
    fun insertCkListClientDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("Designation") Designation: String,
        @Field("VisitType") VisitType: String,
        @Field("VisitAutoID") VisitAutoID: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("ClientName") ClientName: String,
        @Field("ClientPhone") ClientPhone: String,
        @Field("ClientEmail") ClientEmail: String,
        @Field("ClientDesignation") ClientDesignation: String,
        @Field("ClientRating") ClientRating: String,
        @Field("ClientRemarks") ClientRemarks: String,
        @Field("ClientSignImageBase64") ClientSignImageBase64: String,
        @Field("EmpSignImageBase64") EmpSignImageBase64: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertScheduledWorkEmpDetailsSmartFM")
    fun insertSwClientDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistID") ChecklistID: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("EmpRemarks") EmpRemarks: String,
        @Field("EmpSignImageBase64") EmpSignImageBase64: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("ViewTodayScheduledWork")
    fun viewTodayScheduleWork(
        @Field("connectionKey") connectionKey: String,
        @Field("empID") empID: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetScheduledWorkChecklistSmartFM")
    fun getSwCheckList(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("ChecklistID") ChecklistID: String,
        //  @Field("asmtID") asmtID: String,
    ): Call<List<CheckListFm>>

    @FormUrlEncoded
    @POST("InsertScheduledWorkChecklistSmartFMJson")
    fun insertSwCkl(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
        /*  @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
          @Field("ChecklistID") ChecklistID: String,
          @Field("Remarks") Remarks: String,
          @Field("empID") empID: String,
          @Field("empName")empName:String,
          @Field("asmtID") asmtID: String,*/
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertScheduledWorkChecklistImageSmartFM")
    fun insertSwClImage(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistID") ChecklistID: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("ChecklistImageBase64") ChecklistImageBase64: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String

    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetScheduledWorkChecklistImageSmartFM")
    fun getSwClImage(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("ChecklistHeaderAutoID") ChecklistHeaderAutoID: String,
        @Field("ChecklistID") ChecklistID: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetTicketType")
    fun getTicketType(
        @Field("connectionKey") connectionKey: String,
    ): Call<List<TicketTypeResponse>>

    @FormUrlEncoded
    @POST("GetTicketCategory")
    fun getTicketCategory(
        @Field("connectionKey") connectionKey: String,
        @Field("TicketType") TicketType: String
    ): Call<List<TicketCategoryResponse>>

    @FormUrlEncoded
    @POST("GenerateTicket")
    fun generateTicket(
        @Field("connectionKey") connectionKey: String,
        @Field("TicketType") TicketType: String,
        @Field("TicketCategory") TicketCategory: String,
        @Field("Description") Description: String,
        @Field("Priority") Priority: String,
        // @Field("SignBase64")SignBase64:String,
        @Field("ClientCode") ClientCode: String,
        @Field("asmtID") asmtID: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("CompanyCode") CompanyCode: String,
        @Field("empID") empID: String,
        @Field("empName") empName: String,
        @Field("ClientReprentativeName") ClientReprentativeName: String,
        @Field("ClientReprentativeMobile") ClientReprentativeMobile: String,
        @Field("ClientReprentativeEmail") ClientReprentativeEmail: String,
        @Field("TicketImage1Base64") TicketImage1Base64: String,
        @Field("TicketImage2Base64") TicketImage2Base64: String,
        @Field("TicketImage3Base64") TicketImage3Base64: String,


        ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertTicketImage")
    fun insertTicketImage(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetAssignedTicketList")
    fun getAssignedTicketList(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpNo") EmpNo: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetTicketDetails")
    fun getTicketDetail(
        @Field("connectionKey") connectionKey: String,
        @Field("TicketNo") TicketNo: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("CloseTicket")
    fun closeTicket(
        @Field("connectionKey") connectionKey: String,
        @Field("TicketNo") TicketNo: String,
        @Field("Observations") Observations: String,
        @Field("Requirements") Requirements: String,
        @Field("ClientSignBase64") ClientSignBase64: String,
        @Field("SignBase64") SignBase64: String,
        @Field("ClosurePhoto") ClosurePhoto: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("MoveForQuotation")
    fun closeMoveForQuotation(
        @Field("connectionKey") connectionKey: String,
        @Field("TicketNo") TicketNo: String,
        @Field("Observations") Observations: String,
        @Field("Requirements") Requirements: String,
        @Field("ClientSignBase64") ClientSignBase64: String,
        @Field("SignBase64") SignBase64: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("LeaveCancellationRequest")
    fun leaveCancellation(
        @Field("connectionKey") connectionKey: String,
        @Field("LeaveAutoID") LeaveAutoID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetEmpLeaveBalance")
    suspend fun getLeaveBalance(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoId") LocationAutoId: String,
    ): JsonElement

    @FormUrlEncoded
    @POST("AttendanceRegularizationStatus")
    fun getAttRegulStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("Year") Year: String,
        @Field("Month") Month: String,
    ): Call<List<AttendRegulStatusListResponse>>

    @FormUrlEncoded
    @POST("OutDutyStatus")
    fun getOutDutyStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("EmployeeID") EmployeeID: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("Year") Year: String,
        @Field("Month") Month: String,
    ): Call<List<AttendRegulStatusListResponse>>

    @Headers("Content-Type:application/json")
    @POST("createRunnerTrip")
    fun getRunnerTrip(
        @Header("token") token: String,
        @Body params: Map<String, String>): Call<JsonElement>



    @Headers("Content-Type:application/json")
    @POST("addRunnerTripExpense")
    fun runnerTripExpense(
        @Header("token") token: String,
        @Body params: Map<String, String>): Call<JsonElement>



    @Headers("Content-Type:application/json")
    @POST("stopRunnerTrip")
    fun stopRunnerTrip(
        @Header("token") token: String,
        @Body params: Map<String, String>): Call<JsonElement>

    @Headers("Content-Type:application/json")
    @POST("addRunnerInSession")
    fun runnerInSession(
        // @Header("token")token:String,
        @Body params: Map<String, String>): Call<JsonElement>

    @Headers("Content-Type:application/json")
    @POST("logoutRunner")
    fun logoutRunner(
        @Header("token") token: String): Call<JsonElement>

    @Headers("Content-Type:application/json")
    @POST("updateRunnerTripLocation")
    fun updateTripLoc(
        @Header("token") token: String,
        @Body params: Map<String, String>): Call<JsonElement>

    @Headers("Content-Type:application/json")
    @POST("AuthToken/Generation")
    fun getAuthWebToken(
        @Body params: Map<String, String>): Call<JsonElement>

    @Headers("Content-Type:application/json")
    @POST("GetSalarySlip/EmpWise")
    fun getSalarySlip(
        @Body params: Map<String, String>): Call<JsonElement>

    @Headers("Content-Type:application/json")
    @POST("Letter/View")
    fun getAppointmentLetterSlip(
        @Body params: Map<String, String>): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetAppointmentApproval")
    fun getAppointmentStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("LocationAutoId") LocationAutoID: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("InsertAppointmentApproval")
    fun approveAppointmentLetter(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("LocationAutoId") LocationAutoID: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetEmpUniformDetails")
    fun getEmpUniformDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmpID: String,
        @Field("LocationAutoId") LocationAutoID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("UpdateEmpUniformStatus")
    fun updateEmpUniformStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("EmpID") EmpID: String,
        @Field("EmpBase64") EmpBase64: String,
        @Field("ItemName") ItemName: String,
        @Field("Quantity") Quantity:String
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertRnMChecklistJson")
    fun insertRnMChecklistJson(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertEmployeeFace")
    fun insertEmployeeFace(
        @Field("connectionKey") connectionKey: String,
        @Field("UserID") UserID: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("FaceArray") faceArray: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetEmployeeFaceArray")
    fun getEmployeeFaceArray(
        @Field("connectionKey") connectionKey: String,
        @Field("UserID") UserID: String,
        @Field("LocationAutoID") LocationAutoID: String,
    ): Call<ResponseBody>

    @FormUrlEncoded
    @POST("GetMaterialName")
    fun getMaterialName(
        @Field("connectionKey") connectionKey: String,
    ): Call<List<MaterialNameResponse>>

    @FormUrlEncoded
    @POST("GetMaterialNameAndUnitAndPrice")
    fun getMaterialList(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
    ): Call<List<MaterialListResponse>>

    @FormUrlEncoded
    @POST("GetSubmittedMaterialDetails")
    fun getMaterialConsumedList(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("Year") Year: String,
        @Field("Month") Month: String,

        ): Call<List<MaterialConsumeResponse>>

    @FormUrlEncoded
    @POST("GetMaterialPrice")
    fun getMaterialPrice(
        @Field("connectionKey") connectionKey: String,
        @Field("MaterialID") MaterialID: String,
    ): Call<List<MaterialPriceResponse>>

    @FormUrlEncoded
    @POST("GetMaterialUnit")
    fun getMaterialUnit(
        @Field("connectionKey") connectionKey: String,
    ): Call<List<MaterialUnitResponse>>

    @FormUrlEncoded
    @POST("GetMaterialBudget")
    fun getMaterialBudget(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("SiteID") SiteID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertMaterialRequisition")
    fun insertMaterialRequisition(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertMaterialConsumption")
    fun insertMaterialConsumption(
        @Field("connectionKey") connectionKey: String,
        @Field("Json") Json: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetResignationReason")
    fun getResignationReason(
        @Field("connectionKey") connectionKey: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("ApplyResignation")
    fun applyResignation(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("EmpID") EmpID: String,
        @Field("EmpSign64") EmpSign64: String,
        @Field("Reason") Reason:String,
        @Field("PropsedLastDate") PropsedLastDate:String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("ApplyResignationUpdated")
    fun applyForResignation(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoID") LocationAutoID: String,
        @Field("EmpName") EmpName: String,
        @Field("EmpID") EmpID: String,
        @Field("Designation") Designation:String,
        @Field("ResignationDate") ResignationDate: String,
        @Field("PropsedLastDate") PropsedLastDate: String,
        @Field("ClientName") ClientName:String,
        @Field("CompanyName") CompanyName:String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetResignationStatus")
    fun getResignationStatus(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmployeeID: String,
        @Field("LocationAutoId") LocationAutoId: String,
    ): Call<List<ResgnRecordsResponse>>

    @FormUrlEncoded
    @POST("GetResignationDetailsIncharge")
    fun getResignationDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmployeeID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetAppliedResignationDetails")
    fun getAppliedResignationDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("EmpID") EmployeeID: String,
        @Field("LocationAutoId") LocationAutoId: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("AcceptResignation")
    fun acceptResignation(
        @Field("connectionKey") connectionKey: String,
        @Field("ResignationID") ResignationID: String,
        @Field("LastDate") LastDate: String,
        @Field("Remarks") Remarks: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("RejectResignation")
    fun rejectResignation(
        @Field("connectionKey") connectionKey: String,
        @Field("ResignationID") ResignationID: String,
        @Field("Remarks") Remarks: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetShortageReportDashboard")
    fun getShortageReportDashboard(
        @Field("connectionKey") connectionKey: String,
        @Field("Date") Date: String,
        @Field("empID") empID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetShortageReportDetails")
    fun getShortageReportDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("Date") Date: String,
        @Field("empID") empID: String,
        @Field("Status") Status: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetResignationLetterDetails")
    fun getResignationLetterDetails(
        @Field("connectionKey") connectionKey: String,
        @Field("ID") ID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetResignationApproval")
    fun getResignationApproval(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("EmpID") EmpID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("InsertResignationApproval")
    fun insertResignationApproval(
        @Field("connectionKey") connectionKey: String,
        @Field("LocationAutoId") LocationAutoId: String,
        @Field("EmpID") EmpID: String,
    ): Call<JsonElement>

    @FormUrlEncoded
    @POST("GetTourDetails")
    suspend fun getTourLists(
        @Field("connectionKey") connectionKey: String,
        @Field("CompanyCode") CompanyCode: String,
        @Field("ShiftCode") ShiftCode: String,
    ): JsonElement

    @FormUrlEncoded
    @POST("InsertGTSDetails")
    suspend fun insertTour(
        @Field("connectionKey") connectionKey: String,
        @Field("ClientCode") ClientCode: String,
        @Field("AsmtID") AsmtID: String,
        @Field("CompanyCode") CompanyCode: String,
        @Field("LocationAutoid") LocationAutoid: String,
        @Field("ShiftCode") ShiftCode: String,
        @Field("EmpID") EmpID: String,
        @Field("Routename") Routename: String,
        @Field("RouteDesc") RouteDesc: String,
        @Field("SelfieBase64") SelfieBase64: String,
        @Field("LocationPhotoBase64") LocationPhotoBase64: String,
        @Field("remarks") remarks: String,
        ): JsonElement

}

