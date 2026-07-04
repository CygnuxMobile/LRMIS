package com.livestockregistration.lrmis.Common

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.livestockregistration.lrmis.model.MarkingTransactions

class MarkingTransactionsConverter {
    @TypeConverter
    fun fromString(value: String): List<MarkingTransactions> {
        val listType = object : TypeToken<List<MarkingTransactions>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromList(list: List<MarkingTransactions>): String {
        val gson = Gson()
        return gson.toJson(list)
    }
}
