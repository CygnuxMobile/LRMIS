package com.livestockregistration.lrmis.Common

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.livestockregistration.lrmis.model.Api_model.MenuAccessForMob

class MenuAccessForMobConverter {
    @TypeConverter
    fun fromString(value: String?): List<MenuAccessForMob> {
        if (value.isNullOrEmpty()) {
            return emptyList()
        }
        val listType = object : TypeToken<List<MenuAccessForMob>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromList(list: List<MenuAccessForMob>): String {
        val gson = Gson()
        return gson.toJson(list)
    }
}

