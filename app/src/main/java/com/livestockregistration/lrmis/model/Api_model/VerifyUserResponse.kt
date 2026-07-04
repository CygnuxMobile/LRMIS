package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName

class VerifyUserResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("idNumber") val idNumber: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("surName") val surName: String,
    @SerializedName("doB") val doB: String,
    @SerializedName("gender") val gender: String,
    @SerializedName("exists") val exists: Boolean,
    @SerializedName("error") val error: String
)