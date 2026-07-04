package com.livestockregistration.lrmis.model
/**
 * Represents the response of the Babeisi number verification.
 *
 * @property verificationNo The verification number associated with the response.
 * @property verified Indicates whether the verification was successful or not.
 */
data class BabeisiNoVerificationResponse (
    val verificationNo: String,
    val verified: Boolean
)