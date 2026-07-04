package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName

data class VersionResponse(
    @SerializedName("versionNow")
    val versionNow: String?,
    
    @SerializedName("versionCode")
    val versionCode: Int?
)
