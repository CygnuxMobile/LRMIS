package com.livestockregistration.lrmis.model.Api_model

import java.io.Serializable
/**
 * Data class representing a request to change the user password.
 *
 * @property userName The username of the user.
 * @property oldPassword The old password of the user.
 * @property newPassword The new password that the user wants to set.
 */
data class ChangePasswordRequestModel(

    var userName: String? = null,
    var oldPassword: String? = null,
    var newPassword: String? = null,

    ) : Serializable {
}