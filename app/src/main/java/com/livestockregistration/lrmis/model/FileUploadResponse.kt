package com.livestockregistration.lrmis.model

import com.google.gson.annotations.SerializedName
/**
 * Data class representing the response after uploading a file.
 *
 * @property success Indicates whether the file upload was successful.
 * @property fileName The name of the uploaded file.
 * @property error Error message in case of a failed file upload.
 */
data class FileUploadResponse(
    @SerializedName("success"  ) var success  : Boolean? = null,
    @SerializedName("fileName" ) var fileName : String?  = null,
    @SerializedName("error"    ) var error    : String?  = null
)
