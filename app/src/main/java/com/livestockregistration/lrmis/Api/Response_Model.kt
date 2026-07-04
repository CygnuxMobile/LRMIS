package com.livestockregistration.lrmis.Api

import com.livestockregistration.lrmis.model.Api_model.*
import com.livestockregistration.lrmis.model.BabeisiNoVerificationResponse
import com.livestockregistration.lrmis.model.CitizenResponse
import com.livestockregistration.lrmis.model.FileUploadResponse

/**
 * Model class for handling various responses in the application.
 */
class Response_Model {
    var cattleList: List<Cattle>? = null
    var chiefList: List<Chief>? = null
    var districtList: List<District>? = null
    var areaList: List<Area>? = null
    var wardList: List<Ward>? = null
    var babeisiNoVerificationResponse: BabeisiNoVerificationResponse? = null
    var idVerifyResponse: IdVerifyResponse? = null
    var verifyUserResponse: VerifyUserResponse? = null
    var citizenResponse: List<CitizenResponse>? = null
    var lsoList: List<LSO>? = null
    var liveStockList: List<LiveStock>? = null
    var transactionList: List<GetTransaction>? = null
    var markingList: List<Marking>? = null
    var liveStockSummaryList: List<LiveStockSummary>? = null
    var markingSummaryList: List<MarkingSummary>? = null
    var userList: List<User>? = null
    var lsoUpdate: List<LiveStockUpdateResponse>? = null
    var livestockTransfer: List<LiveStockTransferResponse>? = null
    var markingUpdateResponse: List<MarkingUpdateResponse>? = null
    var uploadFileResponse: FileUploadResponse? = null
    var categoryList: List<Category>? = null
    var colorList: List<Color>? = null
    var appVersion: List<VersionResponse>? = null


    /**
     * Get the list of Live Stock Update responses.
     *
     * @return List of LiveStockUpdateResponse.
     */
    fun getLSOUpdate(): List<LiveStockUpdateResponse> {
        return lsoUpdate!!
    }

    /**
     * Get the list of Live Stock Transfer responses.
     *
     * @return List of LiveStockTransferResponse.
     */
    @JvmName("getLivestockTransferList")
    fun getLivestockTransfer(): List<LiveStockTransferResponse> {
        return livestockTransfer!!
    }

    /**
     * Get the list of Marking Update responses.
     *
     * @return List of MarkingUpdateResponse.
     */
    @JvmName("getMarkingUpdateResponseList")
    fun getMarkingUpdateResponse(): List<MarkingUpdateResponse> {
        return markingUpdateResponse!!
    }

    /**
     * Get the File Upload response.
     *
     * @return FileUploadResponse.
     */
     @JvmName("getFileUploadResponseList")
    fun getFileUploadResponse(): FileUploadResponse {
        return uploadFileResponse!!
    }

    /**
     * Get the list of transactions.
     *
     * @return List of GetTransaction.
     */
    fun getTransferList(): List<GetTransaction> {
        return transactionList!!
    }

    /**
     * Get the list of explicit markings.
     *
     * @return List of Marking.
     */
    @JvmName("getExplicitMarkingList")
    fun getMarkingList(): List<Marking> {
        return markingList!!
    }

    /**
     * Get the list of cattle kinds.
     *
     * @return List of Int representing cattle kinds.
     */
    fun getCattleKindList(): List<Int?> {
        return cattleList?.map { it.animalKindID }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of Chief IDs.
     *
     * @return List of Int representing Chief IDs.
     */
    fun getChiefListRes(): List<Int> {
        return chiefList?.mapNotNull { it.chiefId }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of Live Stock IDs.
     *
     * @return List of Int representing Live Stock IDs.
     */
    fun getLiveStock(): List<Int?> {
        return liveStockList?.map { it.serialNo }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of category codes.
     *
     * @return List of Int representing category codes.
     */
    fun geCategory(): List<Int?> {
        return categoryList?.map { it.code }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of color IDs.
     *
     * @return List of Int representing color IDs.
     */
    fun getColor(): List<Int?> {
        return colorList?.map { it.id }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of District IDs.
     *
     * @return List of Int representing District IDs.
     */
    @JvmName("getDistrictListResponse")
    fun getDistrictList(): List<Int?> {
        return districtList?.map { it.id }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of Area IDs.
     *
     * @return List of Int representing Area IDs.
     */
    @JvmName("getAreaListInt")
    fun getAreaList(): List<Int?> {
        return areaList?.map { it.id }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of Ward IDs.
     *
     * @return List of Int representing Ward IDs.
     */
    @JvmName("getWardListInt")
    fun getWardList(): List<Int?> {
        return wardList?.map { it.id }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of LSO IDs.
     *
     * @return List of Int representing LSO IDs.
     */
    @JvmName("getLsoListResponse")
    fun getLsoList(): List<Int?> {
        return lsoList?.map { it.lsoId }?.distinct() ?: emptyList()
    }

    /**
     * Get the list of User IDs.
     *
     * @return List of String representing User IDs.
     */
    @JvmName("getUserListResponse")
    fun getUserList(): List<String?> {
        return userList?.map { it.userID }?.distinct() ?: emptyList()
    }

}
