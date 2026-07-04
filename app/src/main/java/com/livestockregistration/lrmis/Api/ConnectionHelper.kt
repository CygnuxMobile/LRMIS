package com.livestockregistration.lrmis.Api

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.Room_DB.AppDatabase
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
import com.livestockregistration.lrmis.model.Api_model.GetTransaction
import com.livestockregistration.lrmis.model.Api_model.IdVerifyResponse
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.Api_model.LiveStock
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary
import com.livestockregistration.lrmis.model.Api_model.LiveStockTransferResponse
import com.livestockregistration.lrmis.model.Api_model.LiveStockUpdateResponse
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class ConnectionHelper(private val context: Context) {

    var retrofit = RetrofitClient.getInstance()
    var apiInterface = retrofit.create(Api::class.java)
    var database = AppDatabase.getDatabase(context)

    suspend fun getLogin_response_Api(userName: String, password: String): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val getLoginRequestModel = GetLoginRequestModel()
                getLoginRequestModel.userName = userName
                getLoginRequestModel.password = password

                val response = apiInterface.getLogin(getLoginRequestModel)
                if (response.isSuccessful) {
                    val token = response.body()?.token.toString()
                    SharedPref.write(SharedPref.Token, token)
                    Log.e("TAG", "Token: shared" + SharedPref.read(SharedPref.Token, ""))
                    Result.success(token)
                } else {
                    Result.failure(Exception("Request was not successful"))
                }
            } catch (ex: Exception) {
                Result.failure(ex)
            }
        }
    }

    fun getUserListApi(syncDate: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getUserList1(authToken, syncDate)
                .enqueue(object : retrofit2.Callback<List<User>> {
                    override fun onResponse(
                        call: Call<List<User>>,
                        response: Response<List<User>>,
                    ) {
                        if (response.isSuccessful) {
                            val userResponse = response.body()
                            if (userResponse != null && userResponse.isNotEmpty()) {
                                Log.e("TAG", "UserListApi: " + response.toString())
                                Log.e("TAG", "UserList_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    userList = userResponse
                                })
                            } else {
                                callback.onFailure("Empty response")
                                // Handle empty response
                            }
                        } else {
                            Log.e("TAG", "onResponse: UserList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<User>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: UserList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getCattleListApi(syncDate: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getCattleList(authToken, syncDate)
                .enqueue(object : retrofit2.Callback<List<Cattle>> {
                    override fun onResponse(
                        call: Call<List<Cattle>>,
                        response: Response<List<Cattle>>,
                    ) {
                        if (response.isSuccessful) {
                            val cattleResponse = response.body()
                            if (cattleResponse != null && cattleResponse.isNotEmpty()) {
                                Log.e("TAG", "CattleListApi: " + response.toString())
                                Log.e("TAG", "CattleList_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    cattleList = cattleResponse
                                })
                            } else {
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: CattleList_Response fail Error")
                            callback.onFailure(response.code().toString())
                        }
                    }

                    override fun onFailure(
                        call: Call<List<Cattle>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: CattleList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getDistrictListApi(userName: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getDistrictList(userName, authToken)
                .enqueue(object : retrofit2.Callback<List<District>> {
                    override fun onResponse(
                        call: Call<List<District>>,
                        response: Response<List<District>>,
                    ) {
                        if (response.isSuccessful) {
                            val districtResponse = response.body()
                            if (districtResponse != null && districtResponse.isNotEmpty()) {
                                Log.e("TAG", "getDistrictListApi: " + response.toString())
                                Log.e("TAG", "Districtist_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    districtList = districtResponse
                                })

                            } else {
                                // Handle empty response
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: DistrictList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<District>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: DistrictList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getAreaListApi(userName: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getAreaList(userName, authToken)
                .enqueue(object : retrofit2.Callback<List<Area>> {
                    override fun onResponse(
                        call: Call<List<Area>>,
                        response: Response<List<Area>>,
                    ) {
                        if (response.isSuccessful) {
                            val areaResponse = response.body()
                            if (areaResponse != null && areaResponse.isNotEmpty()) {
                                Log.e("TAG", "getAreaListApi: " + response.toString())
                                Log.e("TAG", "Areaist_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    areaList = areaResponse
                                })

                            } else {
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: AreaList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<Area>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: AreaList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getWardListApi(userName: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getWardList(userName, authToken)
                .enqueue(object : retrofit2.Callback<List<Ward>> {
                    override fun onResponse(
                        call: Call<List<Ward>>,
                        response: Response<List<Ward>>,
                    ) {
                        if (response.isSuccessful) {
                            val wardResponse = response.body()
                            if (!wardResponse.isNullOrEmpty()) {
                                Log.e("TAG", "getWardListApi: " + response.toString())
                                Log.e("TAG", "Ward_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    wardList = wardResponse
                                })

                            } else {
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: WardList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<Ward>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: WardList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getVerifyBabeisiNoApi(verificationNo: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.verifyBabeisiNo(authToken, verificationNo)
                .enqueue(object : retrofit2.Callback<BabeisiNoVerificationResponse> {
                    override fun onResponse(
                        call: Call<BabeisiNoVerificationResponse>,
                        response: Response<BabeisiNoVerificationResponse>,
                    ) {
                        if (response.isSuccessful) {
                            val verifyResponse = response.body()
                            Log.e("TAG", "Verify_Response: " + response.body().toString())
                            callback.onSuccess(Response_Model().apply {
                                babeisiNoVerificationResponse = verifyResponse
                            })
                        } else {
                            Log.e("TAG", "onResponse: Babeisi_Verify_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<BabeisiNoVerificationResponse>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: Babeisi_Verify_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getVerifyIdNumberApi(idNumber: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.verifyIDNumber(authToken, idNumber)
                .enqueue(object : retrofit2.Callback<IdVerifyResponse> {
                    override fun onResponse(
                        call: Call<IdVerifyResponse>,
                        response: Response<IdVerifyResponse>,
                    ) {
                        if (response.isSuccessful) {
                            val idNoVerifyResponse = response.body()
                            Log.e("TAG", "Id Number Verify Response: " + response.body().toString())
                            callback.onSuccess(Response_Model().apply {
                                idVerifyResponse = idNoVerifyResponse
                            })
                        } else {
                            Log.e("TAG", "onResponse: Id No Verify Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<IdVerifyResponse>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: Babeisi_Verify_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }

    fun getVerifyUserApi(
        userName: String,
        verifyUserRequestModel: VerifyUserRequestModel,
        callback: ApiCallInterface
    ) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.verifyUser(userName, authToken, verifyUserRequestModel)
                .enqueue(object : retrofit2.Callback<VerifyUserResponse> {
                    override fun onResponse(
                        call: Call<VerifyUserResponse>,
                        response: Response<VerifyUserResponse>,
                    ) {
                        if (response.isSuccessful) {
                            val userVerifyResponse = response.body()
                            Log.e("TAG", "User Verify Response: " + response.body().toString())
                            callback.onSuccess(Response_Model().apply {
                                verifyUserResponse = userVerifyResponse
                            })
                        } else {
                            Log.e("TAG", "onResponse: User Verify Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<VerifyUserResponse>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: verify User Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            Log.e("TAG", "getVerifyUserApi: Catch"+e )
        }
    }

    fun getCitizenApi(idNumber: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "")

            apiInterface.getCitizen(idNumber, authToken)
                .enqueue(object : retrofit2.Callback<List<CitizenResponse>> {
                    override fun onResponse(
                        call: Call<List<CitizenResponse>>,
                        response: Response<List<CitizenResponse>>,
                    ) {
                        if (response.isSuccessful) {
                            val citizenResponseObj = response.body()
                            Log.e("TAG", "Id Number Verify Response: " + response.body().toString())
                            callback.onSuccess(Response_Model().apply {
                                citizenResponse = citizenResponseObj
                            })
                        } else {
                            Log.e("TAG", "onResponse: Id No Verify Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<CitizenResponse>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: Babeisi_Verify_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {

        }
    }


    fun getChiefListApi(AreaCSV: String, syncDate: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getChiefList(AreaCSV, syncDate, authToken)
                .enqueue(object : retrofit2.Callback<List<Chief>> {
                    override fun onResponse(
                        call: Call<List<Chief>>,
                        response: Response<List<Chief>>,
                    ) {
                        if (response.isSuccessful) {
                            val chiefResponse = response.body()
                            if (chiefResponse != null && chiefResponse.isNotEmpty()) {
                                Log.e("TAG", "getChiefListApi: " + response.toString())
                                Log.e("TAG", "Chief_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    chiefList = chiefResponse
                                })
                            } else {
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: ChiefList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure(response.code().toString())
                        }
                    }

                    override fun onFailure(
                        call: Call<List<Chief>>, t: Throwable,
                    ) {
                        callback.onFailure("API request failed: ${t.message}")
                        Log.e("TAG", "onResponse: ChiefList_Response Fail" + t.message)
                    }
                })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }

    fun changePasswordApi(
        userName: String,
        oldPassword: String,
        newPassword: String,
        callback: (Result<String>) -> Unit,
    ) {
        try {
            val getChangePassRequestModel = ChangePasswordRequestModel()
            getChangePassRequestModel.userName = userName
            getChangePassRequestModel.oldPassword = oldPassword
            getChangePassRequestModel.newPassword = newPassword

            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.changePassword(authToken, getChangePassRequestModel)
                .enqueue(object : retrofit2.Callback<ChangePasswordResponse_Model> {
                    override fun onResponse(
                        call: Call<ChangePasswordResponse_Model>,
                        response: Response<ChangePasswordResponse_Model>,
                    ) {
                        if (response.isSuccessful) {
                            val changePassResponse = response.body()
                            if (changePassResponse != null) {
                                Log.e("TAG", "changePasswordApi: " + response.toString())
                                Log.e(
                                    "TAG", "ChangePassword_Response: " + response.body().toString()
                                )
                            } else {
                                // Handle empty response
                            }

                            val token = response.body()?.success.toString()
                            callback(Result.success(token)) // Return success result with token
                        } else {
                            Log.e("TAG", "onResponse: ChangePassword_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback(Result.failure(Exception(response.body()?.error.toString())))
                        }
                    }

                    override fun onFailure(
                        call: Call<ChangePasswordResponse_Model>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: ChangePassword_Response Fail" + t.message)
                        callback(Result.failure(t))
                    }
                })
        } catch (ex: Exception) {
            callback(Result.failure(ex))
        }
    }

    fun getLSOListtApi(
        AreaCSV: String,
        areaId: Int,
        syncDate: String,
        chiefNumber: String,
        categoryId: String,
        lrmisNumber: String,
        callback: ApiCallInterface,
    ) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getLSOList(
                authToken,
                AreaCSV,
                areaId,
                syncDate,
                chiefNumber,
                categoryId,
                lrmisNumber
            )
                .enqueue(object : retrofit2.Callback<List<LSO>> {
                    override fun onResponse(
                        call: Call<List<LSO>>,
                        response: Response<List<LSO>>,
                    ) {
                        if (response.isSuccessful) {
                            val lsoListResponse = response.body()
                            if (lsoListResponse != null && lsoListResponse.isNotEmpty()) {
                                Log.e("TAG", "getLSOListtApi: " + response.toString())
                                Log.e("TAG", "LSO_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    lsoList = lsoListResponse
                                })
                            } else {
                                callback.onFailure("Empty response")
                                // Handle empty response
                            }
                        } else {
                            Log.e("TAG", "onResponse: LSOList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<LSO>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: LSOList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })

        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }


    fun getLiveStockApi(AreaCSV: String, syncDate: String,lrmisNumberIdu: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");
            GlobalScope.launch(Dispatchers.IO) {

                apiInterface.getLiveStock(AreaCSV, syncDate,lrmisNumberIdu, authToken)
                    .enqueue(object : Callback<List<LiveStock>> {
                        override fun onResponse(
                            call: Call<List<LiveStock>>,
                            response: Response<List<LiveStock>>,
                        ) {
                            if (response.isSuccessful) {
                                val liveStockResponse = response.body()
                                if (liveStockResponse != null && liveStockResponse.isNotEmpty()) {
                                    Log.d("TAG", "$$$#getLiveStockApi: " + response.toString())
                                    Log.d(
                                        "TAG",
                                        "$$$#LiveStock_Response: " + Gson().toJson(response.body())
                                    )
                                    callback.onSuccess(Response_Model().apply {
                                        liveStockList = liveStockResponse
                                    })
                                } else {
                                    callback.onFailure("Empty response")
                                    // Handle empty response
                                }
                            } else {
                                val errorBody = response.errorBody()?.string()
                                callback.onFailure("API response error: $errorBody")
                                Log.d(
                                    "TAG", "$$$#onResponse: LiveStock_Response fail Error$errorBody"
                                )
                            }
                        }

                        override fun onFailure(
                            call: Call<List<LiveStock>>, t: Throwable,
                        ) {
                            Log.e("TAG", "$$$#onResponse: LiveStock_Response Fail" + t.message)
                            callback.onFailure("API request failed: ${t.message}")
                        }
                    })
            }
        } catch (Ex: Exception) {
            Log.e("TAG", "$$$#getLiveStockApi: Catch$Ex")
            callback.onFailure("API request failed: ${Ex.message}")
        }
    }

    fun getTransactionApi(lrmisNumberIdu: String, categoryId: Int, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "")

            GlobalScope.launch(Dispatchers.IO) {

                apiInterface.getTransactions(lrmisNumberIdu, categoryId, authToken)
                    .enqueue(object : Callback<List<GetTransaction>> {
                        override fun onResponse(
                            call: Call<List<GetTransaction>>,
                            response: Response<List<GetTransaction>>,
                        ) {
                            if (response.isSuccessful) {
                                val transactionResponse = response.body()
                                if (transactionResponse != null && transactionResponse.isNotEmpty()) {
                                    Log.d("TAG", "$$$#getTransactionApi: " + response.toString())
                                    Log.d(
                                        "TAG",
                                        "$$$#Transaction_Response: " + response.body().toString()
                                    )
                                    callback.onSuccess(Response_Model().apply {
                                        transactionList = transactionResponse
                                    })
                                } else {
                                    callback.onFailure("Empty response")
                                    // Handle empty response
                                }
                            } else {
                                val errorBody = response.errorBody()?.string()
                                callback.onFailure("API response error: $errorBody")
                                Log.d(
                                    "TAG",
                                    "$$$#onResponse: Transaction_Response fail Error$errorBody"
                                )
                            }
                        }

                        override fun onFailure(
                            call: Call<List<GetTransaction>>, t: Throwable,
                        ) {
                            Log.e("TAG", "$$$#onResponse: Transaction_Response Fail" + t.message)
                            callback.onFailure("API request failed: ${t.message}")
                        }
                    })
            }
        } catch (Ex: Exception) {
            Log.e("TAG", "$$$#getTransactionApi: Catch$Ex")
            callback.onFailure("API request failed: ${Ex.message}")
        }
    }

    fun getMarkingApi(AreaCSV: String, syncDate: String, lrmisNumberIdu: String, categoryId: Int, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "")

            GlobalScope.launch(Dispatchers.IO) {

                apiInterface.getMarkingTransactions(AreaCSV, syncDate, lrmisNumberIdu, authToken, categoryId)
                    .enqueue(object : Callback<List<Marking>> {
                        override fun onResponse(
                            call: Call<List<Marking>>,
                            response: Response<List<Marking>>,
                        ) {
                            if (response.isSuccessful) {
                                val transactionResponse = response.body()
                                if (!transactionResponse.isNullOrEmpty()) {
                                    Log.d("TAG", "$$$#getMarkingApi: " + response.toString())
                                    Log.d(
                                        "TAG",
                                        "$$$#Transaction_Response: " + response.body().toString()
                                    )
                                    callback.onSuccess(Response_Model().apply {
                                        markingList = transactionResponse
                                    })
                                } else {
                                    callback.onFailure("Empty response")
                                    // Handle empty response
                                }
                            } else {
                                val errorBody = response.errorBody()?.string()
                                callback.onFailure("API response error: $errorBody")
                                Log.d(
                                    "TAG",
                                    "$$$#onResponse: Transaction_Response fail Error$errorBody"
                                )
                            }
                        }

                        override fun onFailure(
                            call: Call<List<Marking>>, t: Throwable,
                        ) {
                            Log.e("TAG", "$$$#onResponse: Transaction_Response Fail" + t.message)
                            callback.onFailure("API request failed: ${t.message}")
                        }
                    })
            }
        } catch (Ex: Exception) {
            Log.e("TAG", "$$$#getMarkingApi: Catch$Ex")
            callback.onFailure("API request failed: ${Ex.message}")
        }
    }

    fun getLiveStockSummaryApi(AreaCSV: String, syncDate: String, lrmisNumberIdu: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");
            GlobalScope.launch(Dispatchers.IO) {

                apiInterface.getLiveStockSummary(AreaCSV, authToken, syncDate, lrmisNumberIdu)
                    .enqueue(object : Callback<List<LiveStockSummary>> {
                        override fun onResponse(
                            call: Call<List<LiveStockSummary>>,
                            response: Response<List<LiveStockSummary>>,
                        ) {
                            if (response.isSuccessful) {
                                val liveStockSummaryResponse = response.body()
                                if (liveStockSummaryResponse != null && liveStockSummaryResponse.isNotEmpty()) {
                                    Log.d("TAG", "#LiveStock Summary Api: $response")
                                    Log.d(
                                        "TAG",
                                        "#LiveStock Summary Response: " + response.body().toString()
                                    )
                                    callback.onSuccess(Response_Model().apply {
                                        liveStockSummaryList = liveStockSummaryResponse
                                    })
                                } else {
                                    callback.onFailure("Empty response")
                                }
                            } else {
                                val errorBody = response.errorBody()?.string()
                                callback.onFailure("API response error: $errorBody")
                                Log.d(
                                    "TAG", "#LiveStock Summary Response fail Error$errorBody"
                                )
                            }
                        }

                        override fun onFailure(
                            call: Call<List<LiveStockSummary>>, t: Throwable,
                        ) {
                            Log.e("TAG", "#LiveStock Summary Response Fail" + t.message)
                            callback.onFailure("API request failed: ${t.message}")
                        }
                    })
            }
        } catch (Ex: Exception) {
            Log.e("TAG", "#Livestock summary Catch : $Ex")
            callback.onFailure("API request failed: ${Ex.message}")
        }
    }

    fun getMarkingSummaryApi(AreaCSV: String, lrmisNumberIdu: String, categoryId: Int, syncDate: String, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");
            GlobalScope.launch(Dispatchers.IO) {

                apiInterface.getMarkingSummary(AreaCSV, lrmisNumberIdu, categoryId, syncDate, authToken)
                    .enqueue(object : Callback<List<MarkingSummary>> {
                        override fun onResponse(
                            call: Call<List<MarkingSummary>>,
                            response: Response<List<MarkingSummary>>,
                        ) {
                            if (response.isSuccessful) {
                                val markingSummaryResponse = response.body()
                                if (markingSummaryResponse != null && markingSummaryResponse.isNotEmpty()) {
                                    Log.d(
                                        "TAG",
                                        "#Marking Summary Response: " + response.body().toString()
                                    )
                                    callback.onSuccess(Response_Model().apply {
                                        markingSummaryList = markingSummaryResponse
                                    })
                                } else {
                                    callback.onFailure("Empty response")
                                }
                            } else {
                                val errorBody = response.errorBody()?.string()
                                callback.onFailure("API response error: $errorBody")
                                Log.d(
                                    "TAG", "#Marking Summary Response fail Error$errorBody"
                                )
                            }
                        }

                        override fun onFailure(
                            call: Call<List<MarkingSummary>>, t: Throwable,
                        ) {
                            Log.e("TAG", "#Marking Summary Response Fail" + t.message)
                            callback.onFailure("API request failed: ${t.message}")
                        }
                    })
            }
        } catch (Ex: Exception) {
            Log.e("TAG", "#Marking summary Catch : $Ex")
            callback.onFailure("API request failed: ${Ex.message}")
        }
    }

    fun liveStockUpdateApi(lsoUpdateList: LSOUpdate, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            Log.d("Update", "Stock Upload req : " + Gson().toJson(lsoUpdateList))

            apiInterface.updateLiveStock(authToken, lsoUpdateList)
                .enqueue(object : retrofit2.Callback<List<LiveStockUpdateResponse>> {
                    override fun onResponse(
                        call: Call<List<LiveStockUpdateResponse>>,
                        response: Response<List<LiveStockUpdateResponse>>,
                    ) {
                        if (response.isSuccessful) {
                            val lsoUpdateResponse = response.body()
                            if (lsoUpdateResponse != null) {

                                Log.e(
                                    "TAG",
                                    "Stock Upload Sucess: String" + response.body().toString()
                                )
                                callback.onSuccess(Response_Model().apply {
                                    lsoUpdate = lsoUpdateResponse
                                })
                            } else {
                                Log.e("TAG", "Stock Upload Sucess: Null")
                                // Handle empty response
                                callback.onFailure("Empty response")
                            }

                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e(
                                "TAG", "Stock Upload Unsucess" + errorBody
                            )
                            callback.onFailure(response.code().toString())
                        }
                    }

                    override fun onFailure(
                        call: Call<List<LiveStockUpdateResponse>>, t: Throwable,
                    ) {
                        Log.e("TAG", "Stock Upload Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }

    fun liveStockTransactionUpdateApi(
        lsoUpdateList: LivestockTransactionModel,
        callback: ApiCallInterface,
    ) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            Log.d("Update", "Live Stock Transfer req : " + Gson().toJson((lsoUpdateList)))

            apiInterface.updateLiveStockTransaction(authToken, lsoUpdateList)
                .enqueue(object : retrofit2.Callback<List<LiveStockTransferResponse>> {
                    override fun onResponse(
                        call: Call<List<LiveStockTransferResponse>>,
                        response: Response<List<LiveStockTransferResponse>>,
                    ) {
                        if (response.isSuccessful) {
                            val lsoTransferResponse = response.body()
                            if (lsoTransferResponse != null) {

                                Log.e(
                                    "TAG",
                                    "Live Stock Transfer Success: String" + response.body()
                                        .toString()
                                )
                                callback.onSuccess(Response_Model().apply {
                                    livestockTransfer = lsoTransferResponse
                                })
                            } else {
                                Log.e("TAG", "Live Stock Transfer Success: Null")
                                // Handle empty response
                                callback.onFailure("Empty response")
                            }

                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e(
                                "TAG", "Live Stock Transfer  Unsuccessful ==> $errorBody"
                            )
                            callback.onFailure(response.code().toString())
                        }
                    }

                    override fun onFailure(
                        call: Call<List<LiveStockTransferResponse>>, t: Throwable,
                    ) {
                        Log.e("TAG", "Live Stock Transfer Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }


    fun markingTransactionUpdateApi(markingUpdateList: MarkingUpdate, callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            Log.d("Update", "Marking Update req : " + Gson().toJson((markingUpdateList)))

            apiInterface.markingTransactionUpdate(authToken, markingUpdateList)
                .enqueue(object : retrofit2.Callback<List<MarkingUpdateResponse>> {
                    override fun onResponse(
                        call: Call<List<MarkingUpdateResponse>>,
                        response: Response<List<MarkingUpdateResponse>>,
                    ) {
                        if (response.isSuccessful) {
                            var markingUpdateResponse = response.body()
                            if (markingUpdateResponse != null) {

                                Log.e(
                                    "TAG",
                                    "Marking Update Success: String" + response.body().toString()
                                )
                                callback.onSuccess(Response_Model().apply {
                                    markingUpdateResponse = markingUpdateResponse
                                })
                            } else {
                                Log.e("TAG", "Marking Update Success: Null")
                                // Handle empty response
                                callback.onFailure("Empty response")
                            }

                        } else {
                            val errorBody = response.errorBody()?.string()
                            Log.e(
                                "TAG", "Marking Update Unsuccessful ==> $errorBody"
                            )
                            callback.onFailure(response.code().toString())
                        }
                    }

                    override fun onFailure(
                        call: Call<List<MarkingUpdateResponse>>, t: Throwable,
                    ) {
                        Log.e("TAG", "Marking Update Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }

    fun getCategoryListApi(callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getUserCategory(authToken)
                .enqueue(object : retrofit2.Callback<List<Category>> {
                    override fun onResponse(
                        call: Call<List<Category>>,
                        response: Response<List<Category>>,
                    ) {
                        if (response.isSuccessful) {
                            val categoryResponse = response.body()
                            if (categoryResponse != null && categoryResponse.isNotEmpty()) {
                                Log.e("TAG", "getCategoryListApi: " + response.toString())
                                Log.e("TAG", "Categorytist_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    categoryList = categoryResponse
                                })

                            } else {
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: CategoryList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<Category>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: CategoryList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }

    fun getAppVersionApi(callback: ApiCallInterface) {
        try {
            apiInterface.getAppVersion().enqueue(object : Callback<List<VersionResponse>> {
                override fun onResponse(
                    call: Call<List<VersionResponse>>,
                    response: Response<List<VersionResponse>>
                ) {
                    if (response.isSuccessful) {
                        val versionResponse = response.body()
                        if (!versionResponse.isNullOrEmpty()) {
                            callback.onSuccess(Response_Model().apply {
                                appVersion = versionResponse
                            })
                        } else {
                            callback.onFailure("Empty response")
                        }
                    } else {
                        callback.onFailure("API response error: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<List<VersionResponse>>, t: Throwable) {
                    callback.onFailure("API request failed: ${t.message}")
                }
            })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }

    fun getColorListApi(callback: ApiCallInterface) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");

            apiInterface.getColourList(authToken)
                .enqueue(object : retrofit2.Callback<List<Color>> {
                    override fun onResponse(
                        call: Call<List<Color>>,
                        response: Response<List<Color>>,
                    ) {
                        if (response.isSuccessful) {
                            val colorResponse = response.body()
                            if (colorResponse != null && colorResponse.isNotEmpty()) {
                                Log.e("TAG", "getColorListApi: " + response.toString())
                                Log.e("TAG", "Colortist_Response: " + response.body().toString())
                                callback.onSuccess(Response_Model().apply {
                                    colorList = colorResponse
                                })

                            } else {
                                callback.onFailure("Empty response")
                            }
                        } else {
                            Log.e("TAG", "onResponse: ColorList_Response fail Error")
                            val errorBody = response.errorBody()?.string()
                            callback.onFailure("API response error: $errorBody")
                        }
                    }

                    override fun onFailure(
                        call: Call<List<Color>>, t: Throwable,
                    ) {
                        Log.e("TAG", "onResponse: ColorList_Response Fail" + t.message)
                        callback.onFailure("API request failed: ${t.message}")
                    }
                })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }


    fun fileUploadApi(
        filePath: File,
        image: Boolean,
        doc: Boolean,
        spreadsheet: Boolean,
        video: Boolean,
        audio: Boolean,
        path: String,
        callback: ApiCallInterface,
    ) {
        try {
            val retrofit = RetrofitClient.getInstance()
            val apiInterface = retrofit.create(Api::class.java)
            val authToken = "Bearer " + SharedPref.read(SharedPref.Token, "");
            val sizeLimitInMB = 5

            val requestFile = filePath.asRequestBody("multipart/form-data".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("File", filePath.name, requestFile)

            apiInterface.uploadFile(
                authToken,
                image,
                doc,
                spreadsheet,
                video,
                audio,
                path,
                sizeLimitInMB,
                body
            ).enqueue(object : retrofit2.Callback<FileUploadResponse> {
                override fun onResponse(
                    call: Call<FileUploadResponse>,
                    response: Response<FileUploadResponse>,
                ) {
                    if (response.isSuccessful) {
                        var fileUploadResponse = response.body()
                        if (fileUploadResponse != null) {

                            Log.e(
                                "TAG",
                                "File Upload Success: String" + response.body().toString()
                            )
                            callback.onSuccess(Response_Model().apply {
                                uploadFileResponse = fileUploadResponse
                            })
                        } else {
                            Log.e("TAG", "File Upload Success: Null")
                            // Handle empty response
                            callback.onFailure("Empty response")
                        }

                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e(
                            "TAG", "File Upload Unsuccessful ==> $errorBody"
                        )
                        callback.onFailure(response.code().toString())
                    }
                }

                override fun onFailure(
                    call: Call<FileUploadResponse>, t: Throwable,
                ) {
                    Log.e("TAG", "File Upload Fail" + t.message)
                    callback.onFailure("API request failed: ${t.message}")
                }
            })
        } catch (e: Exception) {
            callback.onFailure("API request failed: ${e.message}")
        }
    }

}