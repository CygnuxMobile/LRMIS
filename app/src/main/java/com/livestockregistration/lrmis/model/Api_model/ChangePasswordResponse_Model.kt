package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.SerializedName
/**
 * Represents the response model for changing password.
 *
 * This class is used to deserialize the response from a password change operation.
 *
 * @property success Indicates whether the password change operation was successful.
 * @property id The ID associated with the user after a successful password change.
 * @property name The name associated with the user after a successful password change.
 * @property message A message providing additional information about the password change operation.
 * @property error An error message in case the password change operation fails.
 * @property operation The type of operation associated with the response (if needed).
 */
class ChangePasswordResponse_Model {
    /**
     * Indicates whether the password change operation was successful.
     */
    @SerializedName("success")
    var success: Boolean? = null
    /**
     * The ID associated with the user after a successful password change.
     */
    @SerializedName("id")
    var id: Int? = null
    /**
     * The name associated with the user after a successful password change.
     */
    @SerializedName("name")
    var name: String? = null
    /**
     * A message providing additional information about the password change operation.
     */
    @SerializedName("message")
    var message: String? = null
    /**
     * An error message in case the password change operation fails.
     */
    @SerializedName("error")
    var error: String? = null
    /**
     * The type of operation associated with the response (if needed).
     */
    @SerializedName("operation")
    var operation: String? = null


}