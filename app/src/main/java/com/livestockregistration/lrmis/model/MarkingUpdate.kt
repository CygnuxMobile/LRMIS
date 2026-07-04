package com.livestockregistration.lrmis.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.io.Serializable
/**
 * Data class representing a Marking Update.
 *
 * @property Id Auto-generated primary key.
 * @property LRMISNumberIdu LRMIS number ID for the update.
 * @property LRMISNumberOfChief LRMIS number of the chief.
 * @property CategoryID Category ID for the marking update.
 * @property MarkedBy The person who marked the update.
 * @property uploadStatus Upload status of the marking update.
 * @property areaID Area ID for the marking update.
 * @property LastMarkDate Last marking date.
 * @property MarkingTransactions List of marking transactions associated with the update.
 */
@Entity(tableName = "Marking_Update")
data class MarkingUpdate(
    @PrimaryKey(autoGenerate = true) val Id: Long,
    @SerializedName("LRMISNumberIdu") var LRMISNumberIdu: String? = null,
    @SerializedName("LRMISNumberOfChief") var LRMISNumberOfChief: String? = null,
    @SerializedName("CategoryID") var CategoryID: Int? = null,
    @SerializedName("MarkedBy") var MarkedBy: String? = null,
    @SerializedName("uploadStatus") var uploadStatus: Int? = 0,
    @SerializedName("areaID") var areaID: Int? = 0,
    @SerializedName("LastMarkDate") var LastMarkDate: String? = null,
    @SerializedName("MarkingTransactions") var MarkingTransactions: List<MarkingTransactions> = arrayListOf(),
) : Serializable