package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName
/**
 * Represents the response object for a livestock transfer operation.
 *
 * This class contains information about the success or failure of the operation,
 * as well as additional details such as the ID, name, message, error, and operation type.
 *
 * @property success Indicates whether the operation was successful.
 * @property id The ID associated with the response.
 * @property name The name associated with the response.
 * @property message A message providing additional information about the response.
 * @property error An error message in case the operation encounters an error.
 * @property operation The type of operation associated with the response.
 */
class LiveStockTransferResponse(
    @SerializedName("success") var success: Boolean? = null,
    @SerializedName("id") var id: Int? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("error") var error: String? = null,
    @SerializedName("operation") var operation: String? = null,
)