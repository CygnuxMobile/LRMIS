package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName
/**
 * Represents the response for a livestock update operation.
 *
 * @property success Indicates whether the update operation was successful.
 * @property id The identifier for the livestock.
 * @property name The name of the livestock.
 * @property message A descriptive message related to the update operation.
 * @property error An error message in case the update operation encounters an error.
 * @property operation The type of livestock update operation performed.
 */
data class LiveStockUpdateResponse (
    @SerializedName("success"   ) var success   : Boolean? = null,
    @SerializedName("id"        ) var id        : Int?     = null,
    @SerializedName("name"      ) var name      : String?  = null,
    @SerializedName("message"   ) var message   : String?  = null,
    @SerializedName("error"     ) var error     : String?  = null,
    @SerializedName("operation" ) var operation : String?  = null
)