package com.livestockregistration.lrmis.activity

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.SpinnerClickListener
import com.livestockregistration.lrmis.Common.SpinnerDialog
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.databinding.ActivityFindOwnerBinding
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.Api_model.LiveStock
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary
import com.livestockregistration.lrmis.model.Api_model.MarkingSummary
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.LivestockSpecies
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Random

class FindOwnerActivity : MyBaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityFindOwnerBinding
    private var livestockModule: String? = null
    private lateinit var loadingPopup: LoadingPopup
    lateinit var database: AppDatabase
    val TAG = "FindOwnerActivity"
    var areaSelectedItemId: Int? = null
    var wardSelectedItemId: Int? = null
    var districtSelectedItemId: Int? = null
    var selectedCategory: NameIdBindModel? = null
    private var selectedChiefObject: Chief? = null

    private val spinnerDialog = SpinnerDialog(this)
    var lsoLRMISNoAreaWise: List<String>? = null
    var slectedAreaLSOList: List<LSO>? = null
    private val REQUEST_CODE_REGISTERED_LIVESTOCK = 100
    private val REQUEST_CODE_MARKING_SUMMARY = 101
    private lateinit var connectionHelper: ConnectionHelper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFindOwnerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        livestockModule = intent.getStringExtra("Live stock")

        iniastialize_fun()
        findViewById()

    }

    private fun iniastialize_fun() {
        loadingPopup = LoadingPopup(this)
        database = AppDatabase.getDatabase(this)
        connectionHelper = ConnectionHelper(this)
    }


    private fun findViewById() {
        if (livestockModule == "0") {
            binding.txtTitle.setText(R.string.livestock_update)
            if (tempLSOObject != null) {
                val firstLSOObj = tempLSOObject!!
                if (firstLSOObj != null) {
                    GlobalScope.launch {
                        val selectedChief =
                            database.chiefDao()
                                .getChiefByLrmisNumber(firstLSOObj.LRMISNumberofChief!!)
                        withContext(Dispatchers.Main) {
                            binding.txtSelectDistrict.text = selectedChief.districtName
                            binding.txtSelectWard.text = selectedChief.wardName
                            binding.txtSelectArea.text = selectedChief.areaName
                            binding.etNumberOfChief.text = firstLSOObj.LRMISNumberofChief
                            areaSelectedItemId = selectedChief.areaID
                            loadingPopup.show()
                            getLSOSync(selectedChief.areaID.toString())
                        }
//                binding.etOwnerLrmis.setText(lsoUpdateList.first().LRMISNumberofLOS!!.toString())
                    }
                }
            }
        } else if (livestockModule == "1") {
            binding.txtTitle.setText(R.string.livestock_transaction)
        } else if (livestockModule == "2") {
            binding.txtTitle.setText(R.string.livestock_marking)
        } else {
            binding.txtTitle.setText(R.string.lbl_find_owner)
        }
        binding.btnFindOwner.setOnClickListener(this)
        binding.imgBack.setOnClickListener(this)
        binding.txtSelectDistrict.setOnClickListener(this)
        binding.txtSelectWard.setOnClickListener(this)
        binding.txtSelectArea.setOnClickListener(this)
        binding.txtSelectCategory.setOnClickListener(this)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_REGISTERED_LIVESTOCK) {
            if (resultCode == Activity.RESULT_OK) {
                val intent = Intent(
                    this@FindOwnerActivity, LiveStockUpdateActivity::class.java
                )
                intent.putExtra(
                    Constants.Main.PASS_CHIEF_LRMIS, binding.etNumberOfChief.text.toString()
                )
                intent.putExtra(
                    Constants.Main.PASS_OWNER_LRMIS, binding.etOwnerLrmis.text.toString()
                )
                intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectedCategory)
                startActivity(intent)
            } else if (resultCode == Activity.RESULT_CANCELED) {

            }
        }
        if (requestCode == REQUEST_CODE_MARKING_SUMMARY) {
            if (resultCode == Activity.RESULT_OK) {
                val intent = Intent(
                    this@FindOwnerActivity, MarkingTransactionActivity::class.java
                )
                intent.putExtra(
                    Constants.Main.PASS_CHIEF_LRMIS, binding.etNumberOfChief.text.toString()
                )
                intent.putExtra(
                    Constants.Main.PASS_OWNER_LRMIS, binding.etOwnerLrmis.text.toString()
                )
                intent.putExtra(Constants.Main.PASS_AREA_ID, areaSelectedItemId)
                intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectedCategory)
                startActivity(intent)
            } else if (resultCode == Activity.RESULT_CANCELED) {

            }
        }
    }

    companion object {
        var getTransactionList: List<LivestockSpecies>? = null
        var removedLiveStockSummary: MutableList<LiveStockSummary>? = null
        var removedLiveStockList: MutableList<LiveStock>? = null
        var markingSummaryList: List<MarkingSummary>? = null
        var tempLSOObject: LSOUpdate? = null

    }

    private fun getDistrictDialog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val districts = database.districtDao().getAllDistricts().toTypedArray()
                if (districts.isNotEmpty()) {
                    for (district in districts) {
                        val districtId = district.id
                        if (districtId != null && uniqueWardsSet.add(districtId)) {
                            val customModel = NameIdBindModel(districtId, district.name!!)
                            nameIdBindModel.add(customModel)
                        }
                    }
                    runOnUiThread(Runnable {
                        spinnerDialog.setDialogTitle(getString(R.string.select_district))
                        spinnerDialog.setShowKeyboard(true)
                        spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                            override fun onItemClick(position: Int) {
                                hideKeyboard(this@FindOwnerActivity)
                                val selectedItem = nameIdBindModel[position]
                                binding.txtSelectDistrict.text = selectedItem.name
                                districtSelectedItemId = selectedItem.id
                                wardSelectedItemId = 0
                                areaSelectedItemId = 0
                                binding.txtSelectWard.text = ""
                                binding.txtSelectArea.text = ""
                                binding.etNumberOfChief.text = ""
                                binding.etOwnerLrmis.text.clear()
                                binding.txtSelectCategory.text = ""
                                selectedCategory = null
                                Log.d(TAG, "onItemClick: selectedItem District = > $selectedItem")
                            }
                        })
                        spinnerDialog.showSpinnerDialog(nameIdBindModel)
                    })
                } else {
                    Common_Fun.snackBar(binding.root, "Please first of all sync process")
                }
            } catch (e: Exception) {

            }

        }
    }

    private fun getWardDialog() {
        GlobalScope.launch {
//            val areaIdsString = SharedPref.read(SharedPref.Area_Array, "")
//            val areaIdsList: List<Int>? = areaIdsString?.split(",")?.map { it.trim().toInt() }

            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val wards =
                    database.wardDao().getWardsByDistrictId(districtSelectedItemId!!).toTypedArray()
                if (wards.isNotEmpty()) {
                    for (ward in wards) {
                        val wardId = ward.id
                        if (wardId != null && uniqueWardsSet.add(wardId)) {
                            val customModel = NameIdBindModel(wardId, ward.name!!)
                            nameIdBindModel.add(customModel)
                        }
                    }
                    runOnUiThread(Runnable {
                        spinnerDialog.setDialogTitle(getString(R.string.select_ward))
                        spinnerDialog.setShowKeyboard(true)
                        spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                            override fun onItemClick(position: Int) {
                                val selectedItem = nameIdBindModel[position]
                                binding.txtSelectWard.text = selectedItem.name
                                wardSelectedItemId = selectedItem.id
                                binding.txtSelectArea.text = ""
                                binding.etNumberOfChief.text = ""
                                binding.etOwnerLrmis.text.clear()
                                binding.txtSelectCategory.text = ""
                                Log.d(TAG, "onItemClick: selectedItem Ward = > " + selectedItem)
                                hideKeyboard(this@FindOwnerActivity)
                            }
                        })
                        spinnerDialog.showSpinnerDialog(nameIdBindModel)
                    })
                } else {
                    Common_Fun.snackBar(binding.root, "Please first of all sync process")
                }
            } catch (e: Exception) {

            }

        }
    }

    private fun getAreaDialog() {
        GlobalScope.launch(Dispatchers.IO) {
//            val areaIdsString = SharedPref.read(SharedPref.Area_Array, "")
//            val areaIdsList: List<Int>? = areaIdsString?.split(",")?.map { it.trim().toInt() }
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()
            try {
                val areas = database.areaDao().getAreasByWardId(wardSelectedItemId!!).toTypedArray()
                if (areas.isNotEmpty()) {
                    for (area in areas) {
                        val areaID = area.id
                        if (areaID != null && uniqueWardsSet.add(areaID)) {
                            val customModel = NameIdBindModel(areaID, area.name!!)
                            nameIdBindModel.add(customModel)
                        }
                    }
                    withContext(Dispatchers.Main) {
                        spinnerDialog.setDialogTitle(getString(R.string.select_area))
                        spinnerDialog.setShowKeyboard(true)
                        spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                            override fun onItemClick(position: Int) {
                                loadingPopup.show()
                                hideKeyboard(this@FindOwnerActivity)
                                binding.etNumberOfChief.text = ""
                                binding.etOwnerLrmis.text.clear()
                                binding.txtSelectCategory.text = ""
                                val selectedItem = nameIdBindModel[position]
                                binding.txtSelectArea.text = selectedItem.name
                                areaSelectedItemId = selectedItem.id
                                Log.d(TAG, "###onItemClick: selectedItem Area = > $selectedItem")

                                getLSOSync(selectedItem.id.toString())
                        /*        if (Common_Fun.isNetworkConnected(this@FindOwnerActivity)) {
                                    val application: MyApp = application as MyApp
                                    if (application.getUpdateService() != null) {
                                        application.getUpdateService()!!
                                            .runManualUpdate(UpdateService.ApiEnum.ManualSync.primeNumber,
                                                selectedItem.id.toString(),
                                                false,
                                                object : UpdateService.OnUpdateCompleteListener() {
                                                    override fun onUpdateComplete(status: Int) {
                                                        if (status == 1) {
                                                            loadingPopup.dismiss()
                                                            Log.e(
                                                                "Find Owner",
                                                                "onUpdateComplete: status ==> $status"
                                                            )
                                                            GlobalScope.launch(Dispatchers.IO) {
                                                                val chiefCount = database.chiefDao()
                                                                    .getAreaToChief(
                                                                        areaSelectedItemId!!
                                                                    )
                                                                withContext(Dispatchers.Main) {
                                                                    binding.etNumberOfChief.setText(
                                                                        chiefCount
                                                                    )
                                                                }
                                                                slectedAreaLSOList =
                                                                    database.lsoListDao()
                                                                        .getLSOsByCategoryIdAndAreaId(
                                                                            areaSelectedItemId!!
                                                                        )

                                                                lsoLRMISNoAreaWise =
                                                                    slectedAreaLSOList?.distinctBy { it.lrmisNumberIdu.orEmpty() }
                                                                        ?.map { it.lrmisNumberIdu.orEmpty() }
                                                                withContext(Dispatchers.Main) {
                                                                    Log.e(
                                                                        TAG,
                                                                        "onUpdateComplete: selctedAreaOwner" + Gson().toJson(
                                                                            slectedAreaLSOList
                                                                        )
                                                                    )
                                                                    if (lsoLRMISNoAreaWise!!.isEmpty()) {
                                                                        Common_Fun.snackBar(
                                                                            binding.root,
                                                                            resources.getString(R.string.no_owner_list_found_in_this_area)
                                                                        )
                                                                        areaSelectedItemId = null
                                                                        binding.txtSelectArea.text =
                                                                            ""
                                                                        binding.txtSelectArea.hint =
                                                                            resources.getString(R.string.select_area)
                                                                        binding.etOwnerLrmis.text.clear()
                                                                    } else {
                                                                        val adapter = ArrayAdapter(
                                                                            applicationContext,
                                                                            R.layout.item_drop_down_lso_number,
                                                                            lsoLRMISNoAreaWise!!
                                                                        )
                                                                        binding.etOwnerLrmis.setAdapter(
                                                                            adapter
                                                                        )
                                                                        binding.etOwnerLrmis.setOnItemClickListener { parent, view, position, id ->
                                                                            hideKeyboard(this@FindOwnerActivity)
                                                                            binding.txtSelectCategory.text =
                                                                                ""
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        } else {
                                                            loadingPopup.dismiss()
                                                            Log.e(
                                                                "Find Owner",
                                                                "onUpdateComplete: status Else ==> $status"
                                                            )
                                                        }
                                                    }
                                                })
                                    }
                                } else {
                                    try {
                                        loadingPopup.dismiss()
                                        GlobalScope.launch(Dispatchers.IO) {
                                            val chiefCount = database.chiefDao().getAreaToChief(
                                                areaSelectedItemId!!
                                            )
                                            withContext(Dispatchers.Main) {
                                                binding.etNumberOfChief.setText(
                                                    chiefCount
                                                )
                                            }
                                            slectedAreaLSOList =
                                                database.lsoListDao().getLSOsByCategoryIdAndAreaId(
                                                    areaSelectedItemId!!
                                                )

                                            lsoLRMISNoAreaWise =
                                                slectedAreaLSOList?.distinctBy { it.lrmisNumberIdu.orEmpty() }
                                                    ?.map { it.lrmisNumberIdu.orEmpty() }
                                            withContext(Dispatchers.Main) {
                                                Log.e(
                                                    TAG,
                                                    "onUpdateComplete: selctedAreaOwner" + Gson().toJson(
                                                        slectedAreaLSOList
                                                    )
                                                )
                                                if (lsoLRMISNoAreaWise!!.isEmpty()) {
                                                    Common_Fun.snackBar(
                                                        binding.root,
                                                        resources.getString(R.string.first_go_online_and_sync)
                                                    )
                                                    areaSelectedItemId = null
                                                    binding.txtSelectArea.text = ""
                                                    binding.txtSelectArea.hint =
                                                        resources.getString(R.string.select_area)
                                                    binding.etOwnerLrmis.text.clear()
                                                } else {
                                                    val adapter = ArrayAdapter(
                                                        applicationContext,
                                                        android.R.layout.simple_dropdown_item_1line,
                                                        lsoLRMISNoAreaWise!!
                                                    )
                                                    binding.etOwnerLrmis.setAdapter(
                                                        adapter
                                                    )
                                                    binding.etOwnerLrmis.setOnItemClickListener { parent, view, position, id ->
                                                        hideKeyboard(this@FindOwnerActivity)
                                                        binding.txtSelectCategory.text = ""
                                                    }
                                                }
                                            }
                                        }

                                    } catch (e: Exception) {
                                        Log.e(TAG, "onItemClick: Area select catch => $e")
                                    }
                                }*/


                            }
                        })
                        spinnerDialog.showSpinnerDialog(nameIdBindModel)
                    }
                } else {
                    Common_Fun.snackBar(binding.root, "Please first of all sync process")
                }

            } catch (e: Exception) {

            }

        }
    }

    fun getLSOSync(areas: String) {
        if (Common_Fun.isNetworkConnected(this@FindOwnerActivity)) {
            val application: MyApp = application as MyApp
            if (application.getUpdateService() != null) {
                application.getUpdateService()!!
                    .runManualUpdate(UpdateService.ApiEnum.ManualSync.primeNumber,
                        areas,
                        false,
                        object : UpdateService.OnUpdateCompleteListener() {
                            override fun onUpdateComplete(status: Int) {
                                if (status == 1) {
                                    loadingPopup.dismiss()
                                    Log.e(
                                        "Find Owner",
                                        "onUpdateComplete: status ==> $status"
                                    )
                                    GlobalScope.launch(Dispatchers.IO) {
                                        val chiefCount = database.chiefDao()
                                            .getAreaToChief(
                                                areaSelectedItemId!!
                                            )
                                        withContext(Dispatchers.Main) {
                                            binding.etNumberOfChief.setText(
                                                chiefCount
                                            )
                                        }
                                        slectedAreaLSOList =
                                            database.lsoListDao()
                                                .getLSOsByCategoryIdAndAreaId(
                                                    areaSelectedItemId!!
                                                )

                                        lsoLRMISNoAreaWise =
                                            slectedAreaLSOList?.distinctBy { it.lrmisNumberIdu.orEmpty() }
                                                ?.map { it.lrmisNumberIdu.orEmpty() }
                                        withContext(Dispatchers.Main) {
                                            Log.e(
                                                TAG,
                                                "onUpdateComplete: selctedAreaOwner" + Gson().toJson(
                                                    slectedAreaLSOList
                                                )
                                            )
                                            if (lsoLRMISNoAreaWise!!.isEmpty()) {
                                                Common_Fun.snackBar(
                                                    binding.root,
                                                    resources.getString(R.string.no_owner_list_found_in_this_area)
                                                )
                                                areaSelectedItemId = null
                                                binding.txtSelectArea.text =
                                                    ""
                                                binding.txtSelectArea.hint =
                                                    resources.getString(R.string.select_area)
                                                binding.etOwnerLrmis.text.clear()
                                            } else {
                                                val adapter = ArrayAdapter(
                                                    applicationContext,
                                                    R.layout.custom_dropdown_item,
                                                    lsoLRMISNoAreaWise!!
                                                )
                                                binding.etOwnerLrmis.setAdapter(
                                                    adapter
                                                )
                                                binding.etOwnerLrmis.setOnItemClickListener { parent, view, position, id ->
                                                    hideKeyboard(this@FindOwnerActivity)
                                                    binding.txtSelectCategory.text =
                                                        ""
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    loadingPopup.dismiss()
                                    Log.e(
                                        "Find Owner",
                                        "onUpdateComplete: status Else ==> $status"
                                    )
                                }
                            }
                        })
            }
        } else {
            try {
                loadingPopup.dismiss()
                GlobalScope.launch(Dispatchers.IO) {
                    val chiefCount = database.chiefDao().getAreaToChief(
                        areaSelectedItemId!!
                    )
                    withContext(Dispatchers.Main) {
                        binding.etNumberOfChief.setText(
                            chiefCount
                        )
                    }
                    slectedAreaLSOList =
                        database.lsoListDao().getLSOsByCategoryIdAndAreaId(
                            areaSelectedItemId!!
                        )

                    lsoLRMISNoAreaWise =
                        slectedAreaLSOList?.distinctBy { it.lrmisNumberIdu.orEmpty() }
                            ?.map { it.lrmisNumberIdu.orEmpty() }
                    withContext(Dispatchers.Main) {
                        Log.e(
                            TAG,
                            "onUpdateComplete: selctedAreaOwner" + Gson().toJson(
                                slectedAreaLSOList
                            )
                        )
                        if (lsoLRMISNoAreaWise!!.isEmpty()) {
                            Common_Fun.snackBar(
                                binding.root,
                                resources.getString(R.string.first_go_online_and_sync)
                            )
                            areaSelectedItemId = null
                            binding.txtSelectArea.text = ""
                            binding.txtSelectArea.hint =
                                resources.getString(R.string.select_area)
                            binding.etOwnerLrmis.text.clear()
                        } else {
                            val adapter = ArrayAdapter(
                                applicationContext,
                                android.R.layout.simple_dropdown_item_1line,
                                lsoLRMISNoAreaWise!!
                            )
                            binding.etOwnerLrmis.setAdapter(
                                adapter
                            )
                            binding.etOwnerLrmis.setOnItemClickListener { parent, view, position, id ->
                                hideKeyboard(this@FindOwnerActivity)
                                binding.txtSelectCategory.text = ""
                            }
                        }
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "onItemClick: Area select catch => $e")
            }
        }
    }


    private fun getCategoryDialog() {
        GlobalScope.launch {
            val nameIdBindModel = mutableListOf<NameIdBindModel>()
            val uniqueWardsSet = HashSet<Int>()

            val categories =
                slectedAreaLSOList?.filter { it.lrmisNumberIdu == binding.etOwnerLrmis.text.toString() }
                    ?: emptyList()

            try {
                for (category in categories) {
                    val categoryID = category.categoryID
                    if (categoryID != null && uniqueWardsSet.add(categoryID)) {
                        val customModel = NameIdBindModel(categoryID, category.categoryName!!)
                        nameIdBindModel.add(customModel)
                    }
                }
            } catch (e: Exception) {

            }

            runOnUiThread(Runnable {
                spinnerDialog.setDialogTitle(getString(R.string.select_category))
                spinnerDialog.setShowKeyboard(true)
                spinnerDialog.setOnSpinnerItemSelectListener(object : SpinnerClickListener {
                    override fun onItemClick(position: Int) {
                        val selectedItem = nameIdBindModel[position]
                        binding.txtSelectCategory.text = selectedItem.name
                        selectedCategory = selectedItem
                        hideKeyboard(this@FindOwnerActivity)

                    }
                })
                spinnerDialog.showSpinnerDialog(nameIdBindModel)
                Log.e(TAG, "getCategoryDialog: nameIdBindModel" + nameIdBindModel.size)
            })
        }
    }


    override fun onBackPressed() {
        super.onBackPressed()
    }

    private fun validate(): Boolean {
        if (wardSelectedItemId == 0) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_ward))
            return false;
        } else if (areaSelectedItemId == 0) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_area))
            return false;
        } else if (binding.etOwnerLrmis.text.toString() == "") {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_LRMIS_no))
            return false;
        } else if (selectedCategory == null || selectedCategory!!.id == 0) {
            Common_Fun.snackBar(binding.root, getString(R.string.please_select_category))
            return false;
        }
        return true;
    }

    private fun notNullValidate(): Boolean {
        var isValid = true

        if (binding.txtSelectDistrict.text.isNullOrBlank()) {
            binding.txtSelectDistrict.error = "Please select a district"
            isValid = false
        } else {
            binding.txtSelectDistrict.error = null
        }

        if (binding.txtSelectWard.text.isNullOrBlank()) {
            binding.txtSelectWard.error = "Please select a ward"
            isValid = false
        } else {
            binding.txtSelectWard.error = null
        }

        if (binding.txtSelectArea.text.isNullOrBlank()) {
            binding.txtSelectArea.error = "Please select an area"
            isValid = false
        } else {
            binding.txtSelectArea.error = null
        }

        if (binding.etNumberOfChief.text.isNullOrBlank()) {
            binding.etNumberOfChief.error = "Please enter the number of chiefs"
            isValid = false
        } else {
            binding.etNumberOfChief.error = null
        }

        if (binding.txtSelectCategory.text.isNullOrBlank()) {
            binding.txtSelectCategory.error = "Please select a category"
            isValid = false
        } else {
            binding.txtSelectCategory.error = null
        }

        Log.e(TAG, "notNullValidate: $isValid")
        return isValid
    }

    fun generateUniqueNumber(): Long {
        val currentTime = System.currentTimeMillis()
        val random = Random()
        val randomComponent = random.nextInt(1000)

        return currentTime * 1000 + randomComponent
    }

    //    var removedLiveStockSummary: MutableList<LiveStockSummary>? = null
    override fun onClick(view: View) {
        val getid = view.id
        if (getid == R.id.txt_select_district) {
            getDistrictDialog()
        } else if (getid == R.id.txt_select_ward) {
            getWardDialog()
        } else if (getid == R.id.txt_select_area) {
            getAreaDialog()
        } else if (getid == R.id.txt_select_category) {
            getCategoryDialog()
        } else if (getid == R.id.btn_find_owner) {
            if (notNullValidate()) {
                hideKeyboard(this@FindOwnerActivity)
                if (livestockModule == "0") {
                    if (validate()) {
                        loadingPopup.show()

                        if (Common_Fun.isNetworkConnected(this@FindOwnerActivity)) {
                            var isLsSummary = false
                            var isLsStock = false

                            getLiveStockSummaryApi(areaSelectedItemId.toString(),
                                object : UpdateService.OnUpdateCompleteListener() {
                                    override fun onUpdateComplete(status: Int) {
                                        isLsSummary = true
                                        livestockSucessApiCalled(isLsSummary, isLsStock)
                                    }
                                })

                            getLiveStockApi(areaSelectedItemId.toString(),
                                object : UpdateService.OnUpdateCompleteListener() {
                                    override fun onUpdateComplete(status: Int) {
                                        isLsStock = true
                                        livestockSucessApiCalled(isLsSummary, isLsStock)
                                    }
                                })

                        } else {
                            loadingPopup.dismiss()
                            GlobalScope.launch {
                                val livestockSummary =
                                    database.liveStockSummaryDao()
                                        .getLiveStockSummariesByLRMIS_Area_Category(
                                            binding.etOwnerLrmis.text.toString(),
                                            areaSelectedItemId!!,
                                            selectedCategory!!.id
                                        )
                                removedLiveStockSummary =
                                    livestockSummary.toMutableList()

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    removedLiveStockSummary!!.removeIf { it.total == 0 && it.maleCount == 0 && it.femaleCount == 0 && it.initCount == 0}
                                }
//
                                val livestockList =
                                    database.liveStockDao()
                                        .getLiveStocksByLRMIS_Area_Category(
                                            binding.etOwnerLrmis.text.toString(),
                                            areaSelectedItemId!!,
                                            selectedCategory!!.id
                                        )
                                removedLiveStockList =
                                    livestockList.toMutableList()

                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    removedLiveStockList!!.removeIf { it.maleCount == 0 && it.femaleCount == 0 }
                                }

                                withContext(Dispatchers.Main) {
                                    if (removedLiveStockList!!.isNotEmpty()) {

                                        val intent = Intent(
                                            this@FindOwnerActivity,
                                            MasterStockRegisterActivity::class.java
                                        )
                                        intent.putExtra(
                                            Constants.Main.PASS_CHIEF_LRMIS,
                                            binding.etNumberOfChief.text.toString()
                                        )
                                        intent.putExtra(
                                            Constants.Main.PASS_OWNER_LRMIS,
                                            binding.etOwnerLrmis.text.toString()
                                        )
                                        intent.putExtra(
                                            Constants.Main.PASS_SELECT_CATEGORY,
                                            selectedCategory
                                        )
                                        startActivityForResult(
                                            intent,
                                            REQUEST_CODE_REGISTERED_LIVESTOCK
                                        )

                                    } else {
                                        Common_Fun.liveStockSummaryWarning(
                                            this@FindOwnerActivity,
                                            getString(R.string.livestock_summary_not_found_warning)
                                        )
                                    }
                                }
                            }
                        }

                    }
                } else if (livestockModule == "2") {
                    loadingPopup.show()

                    if (Common_Fun.isNetworkConnected(this@FindOwnerActivity)) {
                        var isMarkingSummary = false
                        var isMarkingStock = false

                        getMarkingSummaryApi(areaSelectedItemId.toString(),
                            object : UpdateService.OnUpdateCompleteListener() {
                                override fun onUpdateComplete(status: Int) {
                                    isMarkingSummary = true
                                    markingSucessApiCalled(isMarkingStock, isMarkingSummary)
                                }
                            })

                        getMarkingApi(areaSelectedItemId.toString(),
                            object : UpdateService.OnUpdateCompleteListener() {
                                override fun onUpdateComplete(status: Int) {
                                    isMarkingStock = true
                                    markingSucessApiCalled(isMarkingStock, isMarkingSummary)
                                }
                            })
                    } else {
                        loadingPopup.dismiss()
                        GlobalScope.launch {
                            if (validate()) {
                                val markingList =
                                    database.markingDao()
                                        .getMarkingByLRMIS_Area_Category(
                                            binding.etOwnerLrmis.text.toString(),
                                            areaSelectedItemId!!,
                                            selectedCategory!!.id
                                        )
                                withContext(Dispatchers.Main) {
                                    Log.e(
                                        TAG,
                                        "Marking liveStock List == > " + Gson().toJson(
                                            markingList
                                        )
                                    )
                                    if (markingList.isNotEmpty()) {
                                        val intent = Intent(
                                            this@FindOwnerActivity,
                                            MarkingSummaryActivity::class.java
                                        )
                                        intent.putExtra(
                                            Constants.Main.PASS_CHIEF_LRMIS,
                                            binding.etNumberOfChief.text.toString()
                                        )
                                        intent.putExtra(
                                            Constants.Main.PASS_OWNER_LRMIS,
                                            binding.etOwnerLrmis.text.toString()
                                        )
                                        intent.putExtra(
                                            Constants.Main.PASS_SELECT_CATEGORY,
                                            selectedCategory
                                        )
                                        startActivityForResult(
                                            intent,
                                            REQUEST_CODE_MARKING_SUMMARY
                                        )
                                    } else {
                                        Common_Fun.snackBar(
                                            binding.root,
                                            getString(R.string.not_found_marking_list)
                                        )
                                    }
                                }
                            }
                        }
                    }

                }
            }

        } else if (getid == R.id.img_back) {
            onBackPressed()
        }
    }

    private fun markingSucessApiCalled(markingStock: Boolean, markingSummary: Boolean) {
        if (markingStock && markingSummary) {
            loadingPopup.dismiss()
            GlobalScope.launch {
                if (validate()) {
                    val markingList =
                        database.markingDao()
                            .getMarkingByLRMIS_Area_Category(
                                binding.etOwnerLrmis.text.toString(),
                                areaSelectedItemId!!,
                                selectedCategory!!.id
                            )
                    withContext(Dispatchers.Main) {
                        Log.e(
                            TAG,
                            "Marking liveStock List == > " + Gson().toJson(
                                markingList
                            )
                        )
                        if (markingList.isNotEmpty()) {
                            val intent = Intent(
                                this@FindOwnerActivity,
                                MarkingSummaryActivity::class.java
                            )
                            intent.putExtra(
                                Constants.Main.PASS_CHIEF_LRMIS,
                                binding.etNumberOfChief.text.toString()
                            )
                            intent.putExtra(
                                Constants.Main.PASS_AREA_ID,
                                areaSelectedItemId
                            )
                            intent.putExtra(
                                Constants.Main.PASS_OWNER_LRMIS,
                                binding.etOwnerLrmis.text.toString()
                            )
                            intent.putExtra(
                                Constants.Main.PASS_SELECT_CATEGORY,
                                selectedCategory
                            )
                            startActivityForResult(
                                intent,
                                REQUEST_CODE_MARKING_SUMMARY
                            )
                        } else {
                            Common_Fun.snackBar(
                                binding.root,
                                getString(R.string.not_found_marking_list)
                            )
                        }
                    }
                }
            }
        }
    }

    private fun livestockSucessApiCalled(isLsSummary: Boolean, isLsStock: Boolean) {
        if (isLsStock && isLsSummary) {
            loadingPopup.dismiss()
            GlobalScope.launch {
                val livestockSummary =
                    database.liveStockSummaryDao()
                        .getLiveStockSummariesByLRMIS_Area_Category(
                            binding.etOwnerLrmis.text.toString(),
                            areaSelectedItemId!!,
                            selectedCategory!!.id
                        )
                removedLiveStockSummary =
                    livestockSummary.toMutableList()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    removedLiveStockSummary!!.removeIf { it.total == 0 && it.maleCount == 0 && it.femaleCount == 0 && it.initCount == 0}
                }
//
                val livestockList =
                    database.liveStockDao()
                        .getLiveStocksByLRMIS_Area_Category(
                            binding.etOwnerLrmis.text.toString(),
                            areaSelectedItemId!!,
                            selectedCategory!!.id
                        )
                removedLiveStockList =
                    livestockList.toMutableList()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    removedLiveStockList!!.removeIf { it.maleCount == 0 && it.femaleCount == 0 }
                }

                withContext(Dispatchers.Main) {
                    if (removedLiveStockList!!.isNotEmpty()) {

                        val intent = Intent(
                            this@FindOwnerActivity,
                            MasterStockRegisterActivity::class.java
                        )
                        intent.putExtra(
                            Constants.Main.PASS_CHIEF_LRMIS,
                            binding.etNumberOfChief.text.toString()
                        )
                        intent.putExtra(
                            Constants.Main.PASS_OWNER_LRMIS,
                            binding.etOwnerLrmis.text.toString()
                        )
                        intent.putExtra(
                            Constants.Main.PASS_SELECT_CATEGORY,
                            selectedCategory
                        )
                        startActivityForResult(
                            intent,
                            REQUEST_CODE_REGISTERED_LIVESTOCK
                        )

                    } else {
                        Common_Fun.liveStockSummaryWarning(
                            this@FindOwnerActivity,
                            getString(R.string.livestock_summary_not_found_warning)
                        )
                    }
                }
            }
        }
    }


    private fun getLiveStockSummaryApi(
        AreaCSV: String,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE

            connectionHelper.getLiveStockSummaryApi(AreaCSV,
                syncDate,
                binding.etOwnerLrmis.text.toString(),
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database.liveStockSummaryDao().getRowCount() != 0) {
                                val distinctRecords = response.liveStockSummaryList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        val deletedRecords =
                                            database.liveStockSummaryDao().deleteSpecificRecord(
                                                record.lrmisNumberIdu!!,
                                                record.areaID!!,
                                                record.categoryID!!,
                                                record.animalKindID!!
                                            )
                                        Log.d("TAG", "## delete data try" + deletedRecords)
                                    }

                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## delete data catch" + e)
                                }

                            }
                            response.liveStockSummaryList?.let { database.liveStockSummaryDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                callback.onUpdateComplete(1)
                            }
                        }
                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: live stock summary" + error)
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getMarkingSummaryApi(
        AreaCSV: String,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE

            connectionHelper.getMarkingSummaryApi(AreaCSV,
                binding.etOwnerLrmis.text.toString(),
                selectedCategory!!.id,
                syncDate,
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database.markingSummaryDao().getRowCount() != 0) {
                                val distinctRecords = response.markingSummaryList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        val deletedRecords =
                                            database.markingSummaryDao().deleteSpecificRecord(
                                                record.lrmisNumberIdu!!,
                                                record.areaID!!,
                                                record.categoryID!!,
                                                record.animalKindID!!
                                            )
                                        Log.d("TAG", "## delete data try" + deletedRecords)
                                    }

                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## delete data catch" + e)
                                }

                            }
                            response.markingSummaryList?.let { database.markingSummaryDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                callback.onUpdateComplete(1)
                            }
                        }
                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: Marking summary" + error)
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun getLiveStockApi(
        AreaCSV: String,
        callback: UpdateService.OnUpdateCompleteListener,
    ) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            connectionHelper.getLiveStockApi(
                AreaCSV,
                syncDate,
                binding.etOwnerLrmis.text.toString(),
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {
                        GlobalScope.launch {
                            if (database.liveStockDao().getRowCount() != 0) {
                                val distinctRecords = response.liveStockList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        val deletedRecords =
                                            database.liveStockDao().deleteSpecificRecord(
                                                record.lrmisNumberIdu!!,
                                                record.areaID!!,
                                                record.categoryID!!,
                                                record.animalKindID!!
                                            )
                                        Log.d("TAG", "## delete data try" + deletedRecords)
                                    }
                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## delete data catch" + e)
                                }
                            }
                            response.liveStockList?.let { database.liveStockDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                callback.onUpdateComplete(1)
                            }
                        }
                    }

                    override fun onFailure(error: String) {
                        Log.e(TAG, "onFailure: chief" + error)
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }


    private fun getMarkingApi(AreaCSV: String, callback: UpdateService.OnUpdateCompleteListener) {
        try {
            var syncDate = Constants.Main.DEFAULT_DATE
            connectionHelper.getMarkingApi(
                AreaCSV,
                syncDate,
                binding.etOwnerLrmis.text.toString(),
                selectedCategory!!.id,
                object : ApiCallInterface {
                    override fun onSuccess(response: Response_Model) {

                        GlobalScope.launch {
                            if (database.markingDao().getRowCount() != 0) {
                                val distinctRecords = response.markingList!!.distinctBy {
                                    Triple(it.lrmisNumberIdu, it.areaID, it.animalKind)
                                }
                                try {
                                    for (record in distinctRecords) {
                                        database.markingDao().deleteSpecificRecord(
                                            record.lrmisNumberIdu!!,
                                            record.areaID!!,
                                            record.categoryID!!,
                                            record.animalKindID!!
                                        )
                                    }
                                } catch (e: java.lang.Exception) {
                                    Log.d("TAG", "## delete data catch" + e)
                                }
                            }
                            response.markingList?.let { database.markingDao().insert(it) }
                            withContext(Dispatchers.Main) {
                                callback.onUpdateComplete(1)
                            }
                        }
                    }

                    override fun onFailure(error: String) {
                        Log.e("TAG", "onfail Category list : KKK ===> " + error)
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

}
	