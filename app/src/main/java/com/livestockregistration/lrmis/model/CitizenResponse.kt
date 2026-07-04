package com.livestockregistration.lrmis.model

import com.google.gson.annotations.SerializedName

data class CitizenResponse(
    @SerializedName("identificationNumber", alternate = ["IDNumber"]) val idNumber: String?,
    @SerializedName("firstNames", alternate = ["FirstName"]) val firstName: String,
    @SerializedName("surName", alternate = ["Surname"]) val surname: String,
    @SerializedName("MiddleName") val middleName: String?,
    @SerializedName("dateOfBirth", alternate = ["BirthDate"]) val birthDate: String,
    @SerializedName("DeathDate") val deathDate: String?,
    @SerializedName("placeOfBirth", alternate = ["PlaceOfBirth"]) val placeOfBirth: String?,
    @SerializedName("gender", alternate = ["SexCode"]) val sexCode: String,
    @SerializedName("cellPhone", alternate = ["CellPhoneNumber"]) val cellPhoneNumber: String?,
    @SerializedName("emailID", alternate = ["Email"]) val email: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("status", alternate = ["Status"]) val status: String,
    @SerializedName("serialNo", alternate = ["SerialNumber"]) val serialNumber: String?
)