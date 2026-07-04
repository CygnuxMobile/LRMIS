package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName

data class MenuAccessForMob(
    @SerializedName("moduleId") var moduleId: Int? = null,
    @SerializedName("moduleName") var moduleName: String? = null,
    @SerializedName("subModuleId") var subModuleId: Int? = null,
    @SerializedName("subModuleName") var subModuleName: String? = null,)