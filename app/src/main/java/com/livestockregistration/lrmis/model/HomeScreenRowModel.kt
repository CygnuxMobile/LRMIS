package com.livestockregistration.lrmis.model
/**
 * Represents a model for a row in the home screen.
 *
 * @property imgId The resource ID of the image for this row.
 * @property txt_Title The main title text for this row.
 * @property txt_subTitle The subtitle text for this row.
 * @property imgIdTime The resource ID of the image representing time for this row.
 */
class HomeScreenRowModel(
    var imgId: Int,
    var txt_Title: String,
    var txt_subTitle: String,
    var imgIdTime: Int
)