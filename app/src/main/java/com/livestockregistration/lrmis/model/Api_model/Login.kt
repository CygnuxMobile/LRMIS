package com.livestockregistration.lrmis.model.Api_model

import com.google.gson.annotations.Expose
/**
 * Model class representing login information.
 *
 * @property token The authentication token associated with the login.
 * @property username The username used for login.
 * @property direcctUserId The direct user ID associated with the login.
 * @property name The name associated with the login.
 * @property firstAlphabet The first alphabet associated with the login.
 *
 */
class Login {

    @Expose
    var token: String? = null


    @Expose
    var username: String? = null


    @Expose
    var direcctUserId: String? = null


    @Expose
    var name: String? = null


    @Expose
    var firstAlphabet: String? = null

    constructor(
        token: String?,
        username: String?,
        direcctUserId: String?,
        name: String?,
        firstAlphabet: String?,
    ) {
        this.token = token
        this.username = username
        this.direcctUserId = direcctUserId
        this.name = name
        this.firstAlphabet = firstAlphabet
    }

}