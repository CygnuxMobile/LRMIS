package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName

data class VerifyUserRequestModel(
    @SerializedName("dateOfBirth") val dateOfBirth: String,
    @SerializedName("idNumber") val idNumber: String,
    @SerializedName("name") val name: String,
    @SerializedName("surname") val surname: String,
    @SerializedName("gender") val gender: String
)
