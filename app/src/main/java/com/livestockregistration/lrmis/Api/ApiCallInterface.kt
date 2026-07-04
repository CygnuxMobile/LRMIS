package com.livestockregistration.lrmis.Api
/**
 * An interface for handling API calls.
 */
interface ApiCallInterface {

    /**
     * Called when the API call is successful.
     *
     * @param response The successful response from the API.
     */
    fun onSuccess(response: Response_Model)

    /**
     * Called when the API call fails.
     *
     * @param error The error message describing the failure.
     */
    fun onFailure(error: String)
}