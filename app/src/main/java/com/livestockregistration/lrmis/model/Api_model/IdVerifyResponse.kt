package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName

data class IdVerifyResponse(
    @SerializedName("idNumber") val idNumber: String,
    @SerializedName("adult") val isAdult: Boolean,
    @SerializedName("verified") val isVerified: Boolean,
)
