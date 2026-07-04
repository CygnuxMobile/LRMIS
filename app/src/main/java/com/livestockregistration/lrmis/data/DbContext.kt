package com.livestockregistration.lrmis.data

import android.content.Context
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.model.Api_model.Cattle
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.Api_model.District
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class DbContext(private val context: Context) {

    private val database: AppDatabase = AppDatabase.getDatabase(context)

    fun DistrictDataArrayList(): ArrayList<District> {
        var DistrictDataArrayList = ArrayList<District>()
        GlobalScope.launch {
            DistrictDataArrayList.addAll(database.districtDao().getAllDistricts())
        }
        return DistrictDataArrayList
    }

    suspend fun getRecordsByIds(ids: List<Int>): List<District> {
        return database.districtDao().getRecordsByIds(ids)
    }

    fun CattleListArrayList(): ArrayList<Cattle> {
        var CattleListArrayList = ArrayList<Cattle>()
        GlobalScope.launch {
            CattleListArrayList.addAll(database.cattleDao().getAllCattle())
        }
        return CattleListArrayList
    }

    fun ChiefListArrayList(): ArrayList<Chief> {
        var CattleListArrayList = ArrayList<Chief>()
        GlobalScope.launch {
            CattleListArrayList.addAll(database.chiefDao().getAllChiefs())
        }
        return CattleListArrayList
    }
    fun getAllTableData(): Boolean {
        if (CattleListArrayList().size > 0 && DistrictDataArrayList().size > 0 && ChiefListArrayList().size > 0) {
            return true
        }
        return false
    }

}