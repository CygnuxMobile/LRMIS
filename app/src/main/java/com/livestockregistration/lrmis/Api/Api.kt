package com.livestockregistration.lrmis.Api

import com.livestockregistration.lrmis.model.Api_model.Area
import com.livestockregistration.lrmis.model.Api_model.Category
import com.livestockregistration.lrmis.model.Api_model.Cattle
import com.livestockregistration.lrmis.model.Api_model.ChangePasswordRequestModel
import com.livestockregistration.lrmis.model.Api_model.ChangePasswordResponse_Model
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.Api_model.Color
import com.livestockregistration.lrmis.model.Api_model.District
import com.livestockregistration.lrmis.model.Api_model.GetLoginRequestModel
import com.livestockregistration.lrmis.model.Api_model.Marking
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.Api_model.LiveStock
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary
import com.livestockregistration.lrmis.model.Api_model.LiveStockTransferResponse
import com.livestockregistration.lrmis.model.Api_model.LiveStockUpdateResponse
import com.livestockregistration.lrmis.model.Api_model.GetTransaction
import com.livestockregistration.lrmis.model.Api_model.IdVerifyResponse
import com.livestockregistration.lrmis.model.Api_model.Login
import com.livestockregistration.lrmis.model.Api_model.MarkingSummary
import com.livestockregistration.lrmis.model.Api_model.MarkingUpdateResponse
import com.livestockregistration.lrmis.model.Api_model.User
import com.livestockregistration.lrmis.model.Api_model.VersionResponse
import com.livestockregistration.lrmis.model.Api_model.VerifyUserRequestModel
import com.livestockregistration.lrmis.model.Api_model.VerifyUserResponse
import com.livestockregistration.lrmis.model.Api_model.Ward
import com.livestockregistration.lrmis.model.BabeisiNoVerificationResponse
import com.livestockregistration.lrmis.model.CitizenResponse
import com.livestockregistration.lrmis.model.FileUploadResponse
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.LivestockTransactionModel
import com.livestockregistration.lrmis.model.MarkingUpdate
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*
/**
 * Retrofit API interface for making network requests to the server.
 */
interface Api {

    /**
     * Authenticates a user and returns login information.
     *
     * @param body The request body containing login details.
     * @return A [Response] containing [Login] information.
     */
    @Headers("accept: text/plain", "Content-Type: application/json")
    @POST("/api/User/login")
    suspend fun getLogin(@Body body: GetLoginRequestModel): Response<Login>

    /**
     * Changes the user's password.
     *
     * @param authorization The authorization header containing the access token.
     * @param request The request body containing the new password.
     * @return A [Call] containing [ChangePasswordResponse_Model].
     */
    @POST("api/User/ChangePassword")
    @Headers("accept: */*", "Content-Type: application/json")
    fun changePassword(
        @Header("Authorization") authorization: String,
        @Body request: ChangePasswordRequestModel,
    ): Call<ChangePasswordResponse_Model>

    /**
     * Retrieves a list of users.
     *
     * @param authToken The authorization token.
     * @param date The synchronization date in DDMMMYYYY format.
     * @return A [Call] containing a list of [User].
     */
    @GET("/api/SyncOffline/UserList")
    fun getUserList1(
        @Header("Authorization") authToken: String,
        @Query("SyncDateDDMMMYYYY") date: String,
    ): Call<List<User>>

/*    @GET("/api/SyncOffline/UserList")
    fun getUserList(
        @Header("Authorization") authToken: String,
        @Query("SyncDateDDMMMYYYY") date: String,
    ): Call<List<User>>*/

    /**
     * Retrieves a list of cattle.
     *
     * @param Token The authorization token.
     * @param date The synchronization date in DDMMMYYYY format.
     * @return A [Call] containing a list of [Cattle].
     */
    @GET("/api/SyncOffline/CattleList")
    fun getCattleList(
        @Header("Authorization") Token: String,
        @Query("SyncDateDDMMMYYYY") date: String,
    ): Call<List<Cattle>>

    /**
     * Retrieves a list of chiefs.
     *
     * @param AreaCSV The area CSV.
     * @param date The synchronization date in DDMMMYYYY format.
     * @param Token The authorization token.
     * @return A [Call] containing a list of [Chief].
     */
    @GET("/api/SyncOffline/ChiefList")
    fun getChiefList(
        @Query("AreaCSV") AreaCSV: String,
        @Query("SyncDateDDMMMYYYY") date: String,
        @Header("Authorization") Token: String,
    ): Call<List<Chief>>

    /**
     * Retrieves a list of districts.
     *
     * @param UserName The username.
     * @param authToken The authorization token.
     * @return A [Call] containing a list of [District].
     */
    @GET("/api/Masters/DistrictList")
    fun getDistrictList(
        @Query("UserName") UserName: String,
        @Header("Authorization") authToken: String,
    ): Call<List<District>>

    /**
     * Retrieves a list of areas.
     *
     * @param UserName The username.
     * @param authToken The authorization token.
     * @return A [Call] containing a list of [Area].
     */
    @GET("api/Masters/AreaList")
    fun getAreaList(
        @Query("UserName") UserName: String,
        @Header("Authorization") authToken: String,
    ): Call<List<Area>>

    /**
     * Retrieves a list of wards.
     *
     * @param userName The username.
     * @param authorizationHeader The authorization header.
     * @return A [Call] containing a list of [Ward].
     */
    @GET("api/Masters/WardList")
    fun getWardList(
        @Query("UserName") userName: String,
        @Header("Authorization") authorizationHeader: String
    ): Call<List<Ward>>

    /**
     * Retrieves a list of LSOs.
     *
     * @param authorization The authorization token.
     * @param AreaCSV The area CSV.
     * @param areaId The area ID.
     * @param syncDate The synchronization date in DDMMMYYYY format.
     * @param chiefNumber The chief number.
     * @param categoryId The category ID.
     * @param lrmisNumber The LRMIS number.
     * @return A [Call] containing a list of [LSO].
     */
    @GET("/api/SyncOffline/LSOList")
    fun getLSOList(
        @Header("Authorization") authorization: String,
        @Query("AreaCSV") AreaCSV: String,
        @Query("AreaId") areaId: Int,
        @Query("SyncDateDDMMMYYYY") syncDate: String,
        @Query("ChiefNumber") chiefNumber: String,
        @Query("CategoryID") categoryId: String,
        @Query("LRMISNumber") lrmisNumber: String,
    ): Call<List<LSO>>

    /**
     * Retrieves a list of livestock.
     *
     * @param AreaCSV The area CSV.
     * @param syncDate The synchronization date in DDMMMYYYY format.
     * @param authorization The authorization token.
     * @return A [Call] containing a list of [LiveStock].
     */
    @GET("/api/LiveStock/Index")
    fun getLiveStock(
        @Query("AreaCSV") AreaCSV: String,
        @Query("SyncDateDDMMMYYYY") syncDate: String,
        @Query("LRMISNumberIdu") LRMISNumberIdu: String,
        @Header("Authorization") authorization: String,
    ): Call<List<LiveStock>>

    /**
     * Updates the information of livestock.
     *
     * @param authorization The authorization token.
     * @param request The request body containing the livestock update details.
     * @return A [Call] containing [List]<[LiveStockUpdateResponse]>.
     */
    @POST("api/LiveStock/update")
    fun updateLiveStock(
        @Header("Authorization") authorization: String,
        @Body request: LSOUpdate,
    ): Call<List<LiveStockUpdateResponse>>

    /**
     * Retrieves a list of user categories.
     *
     * @param authorization The authorization token.
     * @return A [Call] containing a list of [Category].
     */
    @GET("api/Masters/UserCategory")
    fun getUserCategory(@Header("Authorization") authorization: String): Call<List<Category>>

    /**
     * Retrieves a list of colors.
     *
     * @param authorization The authorization token.
     * @return A [Call] containing a list of [Color].
     */
    @GET("api/Masters/ColourList")
    fun getColourList(@Header("Authorization") authorization: String): Call<List<Color>>

    /**
     * Retrieves a summary of livestock.
     *
     * @param areaCSV The area CSV.
     * @param authorization The authorization token.
     * @param syncDate The synchronization date in DDMMMYYYY format.
     * @param LRMISNumberIdu The LRMIS number identifier.
     * @return A [Call] containing a list of [LiveStockSummary].
     */
    @GET("api/LiveStock/Summary")
    fun getLiveStockSummary(
        @Query("AreaCSV") areaCSV: String,
        @Header("Authorization") authorization: String,
        @Query("SyncDateDDMMMYYYY") syncDate: String,
        @Query("LRMISNumberIdu") LRMISNumberIdu: String,
    ): Call<List<LiveStockSummary>>
    /**
     * Retrieves a summary of marking.
     *
     * @param areaCSV The area CSV.
     * @param authorization The authorization token.
     * @param syncDate The synchronization date in DDMMMYYYY format.
     * @param LRMISNumberIdu The LRMIS number identifier.
     * @return A [Call] containing a list of [MarkingSummary].
     */
    @GET("api/livestock/GetMarkingSummary")
    fun getMarkingSummary(
        @Query("AreaCSV") areaCSV: String,
        @Query("LRMISNumberIdu") LRMISNumberIdu: String,
        @Query("CategoryID") categoryID: Int,
        @Query("SyncDateDDMMMYYYY") syncDate: String,
        @Header("Authorization") authorization: String
    ): Call<List<MarkingSummary>>

    /**
     * Updates the livestock transaction.
     *
     * @param authorization The authorization token.
     * @param request The request body containing the livestock transaction details.
     * @return A [Call] containing [List]<[LiveStockTransferResponse]>.
     */
    @POST("api/LiveStock/Transaction")
    fun updateLiveStockTransaction(
        @Header("Authorization") authorization: String,
        @Body request: LivestockTransactionModel,
    ): Call<List<LiveStockTransferResponse>>

    /**
     * Retrieves a list of transactions.
     *
     * @param lrmisNumberIdu The LRMIS number IDU.
     * @param categoryId The category ID.
     * @param authorization The authorization token.
     * @return A [Call] containing a list of [GetTransaction].
     */
    @GET("api/LiveStock/GetTransactions")
    fun getTransactions(
        @Query("LRMISNumberIdu") lrmisNumberIdu: String,
        @Query("CategoryID") categoryId: Int,
        @Header("Authorization") authorization: String,
    ): Call<List<GetTransaction>>

    /**
     * Retrieves a list of marking transactions.
     *
     * @param areaCSV The area CSV.
     * @param syncDate The synchronization date in DDMMMYYYY format.
     * @param authorization The authorization token.
     * @return A [Call] containing a list of [Marking].
     */
    @GET("api/LiveStock/GetMarkingTransactions")
    fun getMarkingTransactions(
        @Query("AreaCSV") areaCSV: String,
        @Query("SyncDateDDMMMYYYY") syncDate: String,
        @Query("LRMISNumberIdu") LRMISNumberIdu: String,
        @Header("Authorization") authorization: String,
        @Query("CategoryID") CategoryID: Int,
    ): Call<List<Marking>>

    /**
     * Updates the marking transaction.
     *
     * @param authorization The authorization token.
     * @param request The request body containing the marking transaction details.
     * @return A [Call] containing [List]<[MarkingUpdateResponse]>.
     */
    @POST("api/LiveStock/MarkingTransaction")
     fun markingTransactionUpdate(
        @Header("Authorization") authorization: String,
        @Body request: MarkingUpdate,
    ):Call<List<MarkingUpdateResponse>>

     /**
     * Uploads a file to the server.
     *
     * @param authorization The authorization header containing the access token.
     * @param image Flag indicating whether the file is an image.
     * @param doc Flag indicating whether the file is a document.
     * @param spreadsheet Flag indicating whether the file is a spreadsheet.
     * @param video Flag indicating whether the file is a video.
     * @param audio Flag indicating whether the file is an audio file.
     * @param path The path where the file should be stored on the server.
     * @param sizeLimitInMB The size limit of the file in megabytes.
     * @param file The file to be uploaded.
     * @return A [Call] containing [FileUploadResponse].
     */
    @Multipart
    @POST("api/File/Upload")
    fun uploadFile(
        @Header("Authorization") authorization: String,
        @Query("image") image: Boolean,
        @Query("doc") doc: Boolean,
        @Query("spreadsheet") spreadsheet: Boolean,
        @Query("video") video: Boolean,
        @Query("audio") audio: Boolean,
        @Query("path") path: String,
        @Query("sizeLimitInMB") sizeLimitInMB: Int,
        @Part file: MultipartBody.Part
    ): Call<FileUploadResponse>

    /**
     * Verifies a Babeisi number.
     *
     * @param authorization The authorization header containing the access token.
     * @param verificationNo The Babeisi number to be verified.
     * @return A [Call] containing [BabeisiNoVerificationResponse].
     */
    @GET("api/LiveStock/VerifyBabeisiNo")
    fun verifyBabeisiNo(
        @Header("Authorization") authorization: String,
        @Query("verificationNo") verificationNo: String
    ): Call<BabeisiNoVerificationResponse>
    @GET("api/user/VerifyIDNumber")
    fun verifyIDNumber(
        @Header("Authorization") authorization: String,
        @Query("idNumber") idNumber: String
    ): Call<IdVerifyResponse>

    @GET("api/User/GetIDUPersonalDetails")
    fun getCitizen(
        @Query("idNumber") idNumber: String,
        @Header("Authorization") authorization: String
    ): Call<List<CitizenResponse>>

    @POST("api/user/VerifyIndirectUser")
    fun verifyUser(
        @Query("user") user: String,
        @Header("Authorization") token: String,
        @Body body: VerifyUserRequestModel
    ):  Call<VerifyUserResponse>

    @GET("/api/app/version")
    fun getAppVersion(): Call<List<VersionResponse>>
}
