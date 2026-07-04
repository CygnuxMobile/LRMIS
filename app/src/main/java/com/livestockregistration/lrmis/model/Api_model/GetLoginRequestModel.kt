package com.livestockregistration.lrmis.model.Api_model
import java.io.Serializable
/**
 * Data class representing the login request model.
 *
 * @property userName The username provided for login.
 * @property password The password provided for login.
 */
data class GetLoginRequestModel (
    var userName: String? = null,
    var password: String? = null

    ) : Serializable {
    }