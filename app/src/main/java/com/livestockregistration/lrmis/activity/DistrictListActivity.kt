package com.livestockregistration.lrmis.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.SearchView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.adapter.CustomSpinnerAdapter
import com.livestockregistration.lrmis.adapter.DistrictListAdapter
import com.livestockregistration.lrmis.data.DbContext
import com.livestockregistration.lrmis.databinding.ActivityDistrictListBinding
import com.livestockregistration.lrmis.model.Api_model.Area
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DistrictListActivity : MyBaseActivity() {
    private lateinit var binding: ActivityDistrictListBinding
    private lateinit var districtAdapter: DistrictListAdapter

    private val stringList = mutableListOf<String>()
    private var dbContext: DbContext? = null
    private lateinit var loadingPopup: LoadingPopup
    var isSuccess: Boolean = false
    private lateinit var connectionHelper: ConnectionHelper
    lateinit var database: AppDatabase
    var districtList: MutableList<NameIdBindModel>? = null
    var selectDistrict: NameIdBindModel? = null
    var areaList: List<Area>? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDistrictListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        dbContext = DbContext(this)
        loadingPopup = LoadingPopup(this@DistrictListActivity)
        connectionHelper = ConnectionHelper(this@DistrictListActivity)
        database = AppDatabase.getDatabase(this@DistrictListActivity)

        findViewById()

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                districtAdapter?.getFilter()?.filter(newText)
                return true
            }
        })
    }

    private fun findViewById() {
        binding.toolbarLayout.txtTitle.setText(R.string.select_district)
        binding.toolbarLayout.imgBack.setOnClickListener(View.OnClickListener { onBackPressed() })
        binding.toolbarLayout.imageTimeMachine.visibility = View.VISIBLE
        binding.toolbarLayout.imageTimeMachine.setImageResource(R.drawable.baseline_refresh_24)
        binding.toolbarLayout.imageTimeMachine.setOnClickListener(View.OnClickListener {
            val userName = SharedPref.read(SharedPref.USER_Name).toString()
            loadingPopup.show()


            GlobalScope.launch {
                connectionHelper.getDistrictListApi(userName, object :
                    ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database.districtDao().getRowCount() > 0) {
                                database.districtDao()
                                    .deleteRecordsByIds(response.getDistrictList())
                            }
                            response.districtList?.let { database.districtDao().insert(it) }
                        }

                        connectionHelper.getWardListApi(userName, object : ApiCallInterface {
                            override fun onSuccess(response: Response_Model) {
                                GlobalScope.launch {
                                    if (database!!.wardDao().getRowCount() > 0) {
                                        database!!.wardDao()
                                            .deleteRecordsByIds(response.getWardList())
                                    }
                                    response.wardList?.let { database!!.wardDao().insert(it) }
                                }

                                connectionHelper.getAreaListApi(userName, object :
                                    ApiCallInterface {
                                    override fun onSuccess(response: Response_Model) {
                                        GlobalScope.launch {
                                            if (database.areaDao().getRowCount() > 0) {
                                                database.areaDao()
                                                    .deleteRecordsByIds(response.getAreaList())
                                            }
                                            response.areaList?.let { database.areaDao().insert(it) }
                                            withContext(Dispatchers.Main) {
                                                loadingPopup.dismiss()
                                            }
                                        }
                                    }

                                    override fun onFailure(error: String) {
                                        loadingPopup.dismiss()
                                        Toast.makeText(
                                            this@DistrictListActivity,
                                            "Area API Failed \n $error",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                })
                            }

                            override fun onFailure(error: String) {
                                loadingPopup.dismiss()
                                Toast.makeText(
                                    this@DistrictListActivity,
                                    "Ward API Failed \n $error",
                                    Toast.LENGTH_SHORT
                                ).show()
                                Log.e("TAG", "onFailure: Ward" + error)
                            }
                        })
                    }

                    override fun onFailure(error: String) {
                        loadingPopup.dismiss()
                        Toast.makeText(
                            this@DistrictListActivity,
                            "District API Failed \n $error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
            }


//            connectionHelper.getAreaListApi(userName, object :
//                ApiCallInterface {
//                override fun onSuccess(response: Response_Model) {
//                    GlobalScope.launch {
//                        if (database.areaDao().getRowCount() > 0) {
//                            database.areaDao()
//                                .deleteRecordsByIds(response.getAreaList())
//                        }
//                        database.areaDao().insert(response.areaList)
//                        withContext(Dispatchers.Main) {
//                            loadingPopup.dismiss()
//                        }
//                    }
//                }
//
//                override fun onFailure(error: String) {
//                    loadingPopup.dismiss()
//                }
//            })
        })

        districtList = mutableListOf<NameIdBindModel>()
        val uniqueWardsSet = HashSet<Int>()
        districtList!!.add(NameIdBindModel(0, getString(R.string.select_district)))
        GlobalScope.launch {
            val animals = database.districtDao().getAllDistricts().toTypedArray()
            for (animal in animals) {
                val wardId = animal.id
                if (wardId != null && uniqueWardsSet.add(wardId)) {
                    val customModel = NameIdBindModel(wardId, animal.name!!)
                    districtList!!.add(customModel)
                }
            }
        }

        districtSpinner()

        binding.btnDone.setOnClickListener(View.OnClickListener {
            hideKeyboard(this@DistrictListActivity)
            loadingPopup.show()
            stringList.clear()
            val isSavedArray = addArraySharedPref()
            if (stringList.isNotEmpty() && (selectDistrict!!.id != 0)) {
                clearAllTableData()
                if (isSavedArray) {
                    val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                    if (areaCSV.isNotEmpty()) {
                        val application: MyApp = application as MyApp
                        if (application.getUpdateService() != null) {
                            application.getUpdateService()!!
                                .runManualUpdate(UpdateService.ApiEnum.ALL.primeNumber,
                                    areaCSV,true,
                                    object : UpdateService.OnUpdateCompleteListener() {
                                        override fun onUpdateComplete(status: Int) {
                                            loadingPopup.dismiss()
                                            if (status == 1) {
                                                isSuccess = true
                                                Log.e("TAG", "onUpdateComplete: status==> $status")

                                            }
                                            this@DistrictListActivity.runOnUiThread(Runnable {
                                                Common_Fun.SyncDialog(
                                                    this@DistrictListActivity,
                                                    HomeActivity::class.java,
                                                    isSuccess
                                                )
                                            })
                                        }
                                    })
                        }
                    } else {
                        loadingPopup.dismiss()
                        Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_DISTRICT_AND_AREA)
                    }
                }
            } else {
                loadingPopup.dismiss()
                Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_SELECT_DISTRICT_AND_AREA)
            }


        })
    }

    private fun addArraySharedPref(): Boolean {
        if (areaList != null) {
            for (country in areaList!!) {
                if (country.isChecked == true) {
                    stringList.add(country.id.toString())
                }
            }
            val catidString = stringList.joinToString(",")
            SharedPref.write(SharedPref.Area_Array, catidString);
            SharedPref.write(SharedPref.District_Array, selectDistrict!!.id.toString())
            Log.e(
                "TAG", "findViewById: Area_Array = " + SharedPref.read(SharedPref.Area_Array, "")
            )
            return true
        }
        return false
    }

    fun clearAllTableData() {
        GlobalScope.launch {
            database.chiefDao().deleteAllChiefs()
            database.liveStockDao().deleteAllLiveStock()
            database.lsoListDao().deleteAllLSOList()
            database.liveStockSummaryDao().deleteAllLiveStockSummary()
            database.markingDao().deleteAllMarking()

            SharedPref.write(SharedPref.SYNC_DATE_CHIEF, Constants.Main.DEFAULT_DATE)
            SharedPref.write(SharedPref.SYNC_DATE_LIVE_STOCK, Constants.Main.DEFAULT_DATE)
            SharedPref.write(SharedPref.SYNC_DATE_LOS, Constants.Main.DEFAULT_DATE)
            SharedPref.write(SharedPref.SYNC_DATE_LIVE_STOCK_SUMMARY, Constants.Main.DEFAULT_DATE)
            SharedPref.write(SharedPref.SYNC_DATE_MARKING, Constants.Main.DEFAULT_DATE)
        }
    }

    private fun districtSpinner() {
        runOnUiThread {
            val customAdapter = CustomSpinnerAdapter(this@DistrictListActivity, districtList!!)
            binding.districtSpinner.adapter = customAdapter

            binding.districtSpinner.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long,
                    ) {
                        val selectedItem = districtList!![position]
                        selectDistrict = selectedItem
                        Log.e("TAG", "onItemSelected: Name Animal ====>" + selectDistrict!!.name)
                        GlobalScope.launch {
                            areaList = database.areaDao().getAreasByDistrictId(selectedItem.id)
                            withContext(Dispatchers.Main) {
                                districtAdapter = DistrictListAdapter(areaList!!)
                                binding.recyclerDistrictList.layoutManager =
                                    LinearLayoutManager(this@DistrictListActivity)
                                binding.recyclerDistrictList.adapter = districtAdapter
                                districtAdapter.notifyDataSetChanged()
                            }
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                    }
                }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

}