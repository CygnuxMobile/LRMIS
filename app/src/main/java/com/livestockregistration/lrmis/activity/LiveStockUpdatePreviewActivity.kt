package com.livestockregistration.lrmis.activity

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
import com.livestockregistration.lrmis.Common.CommonPopup
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.LoadingPopup
import com.livestockregistration.lrmis.Common.LogFileHelper
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.MyApp
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.Service.UpdateService
import com.livestockregistration.lrmis.adapter.LiveStockUpdateAdapter
import com.livestockregistration.lrmis.databinding.ActivityLiveStockUpdatePreviewBinding
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.NameIdBindModel
import com.yagmurerdogan.toastic.Toastic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class LiveStockUpdatePreviewActivity : MyBaseActivity() {
    private lateinit var binding: ActivityLiveStockUpdatePreviewBinding
    var adapter: LiveStockUpdateAdapter? = null
    private lateinit var database: AppDatabase
    var lsoUpdateObject: LSOUpdate? = null
    private var selectedChiefObject: Chief? = null
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var selectCategory: NameIdBindModel? = null
    private var visiblity: String? = null
    private lateinit var connectionHelper: ConnectionHelper
//    private var lsoUpdateJsonString: String? = null
//    private var lsoUpdateMutableList: MutableList<LSOUpdate>? = null
    private var isSaveDataDB = false
    var insertedId: Long? = 0
    private lateinit var loadingPopup: LoadingPopup
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLiveStockUpdatePreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        connectionHelper = ConnectionHelper(this)
        database = AppDatabase.getDatabase(this)
        loadingPopup = LoadingPopup(this)

        findViewById()
    }

    private fun findViewById() {
        selectedChiefObject = intent.getSerializableExtra(Constants.Main.PASS_CHIEF_LRMIS) as? Chief
        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS_NUMBER)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS_NUMBER)
        selectCategory = intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?
        visiblity = intent.getStringExtra(Constants.Main.PASS_VISIBILITY)

        GlobalScope.launch {
            val lsoObj = database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
            withContext(Dispatchers.Main) {
                binding.txtLsoName.text = lsoObj.name
                binding.txtLsoName.isSelected = true
            }
        }

        if (visiblity == Constants.Main.CLOSE) {
            binding.btnSave.visibility = View.GONE
            binding.btnSaveAndVerify.visibility = View.GONE
            binding.btnClose.visibility = View.VISIBLE
            lsoUpdateObject =
                intent.getSerializableExtra(Constants.Main.PASS_LSO_UPDATE_LIST) as? LSOUpdate

        } else if (visiblity == Constants.Main.SAVE) {
            binding.btnSave.visibility = View.VISIBLE
            binding.btnSaveAndVerify.visibility = View.VISIBLE
            binding.btnClose.visibility = View.GONE
            lsoUpdateObject = LiveStockUpdateActivity.passLsoUpdateList
            LiveStockUpdateActivity.passLsoUpdateList = null
        }
        runOnUiThread(Runnable {
            if (selectedChiefObject != null) {
                binding.txtDistrictName.text = selectedChiefObject!!.districtName
                binding.txtAreaName.text = selectedChiefObject!!.areaName
                binding.txtWardName.text = selectedChiefObject!!.wardName
                binding.txtChiefName.text = selectedChiefObject!!.chiefName.toString()
            }
            binding.txtChiefName.isSelected = true

            binding.txtChiefNumber.text = chiefLRMISNo
            binding.txtOwnerNumber.text = ownerLRMISNo
            binding.txtCategory.text = selectCategory!!.name

            if(lsoUpdateObject != null) {
            binding.txtSelectedDate.text = lsoUpdateObject!!.Date
            binding.txtPageNumber.text = lsoUpdateObject!!.PageNo
            binding.txtStockBookletNo.text = lsoUpdateObject!!.StockBookletNo
            }
        })
        var abc: List<LSOUpdate> = emptyList()
//        lsoUpdateMutableList = abc.toMutableList()
//        lsoUpdateMutableList!!.add(lsoUpdateObject!!)
//        lsoUpdateJsonString = Gson().toJson(lsoUpdateMutableList)
//        Log.d("TAG", "###lsoUpdateList  On ceate JSON  " + lsoUpdateJsonString)

        setrecyclerView()
        binding.toolbar.txtTitle.setText(R.string.livestock_update)
        binding.toolbar.txtSubTitle.setText(R.string.lbl_preview)

        binding.btnSave.setOnClickListener(View.OnClickListener {
            GlobalScope.launch {
                if (!isSaveDataDB) {
                    withContext(Dispatchers.Main) {
                        binding.btnSave.isEnabled = false
                    }
                    lsoUpdateObject?.let { lso ->
                        val insertedId = database.lsoUpdateDao().insert(lso)
                        for (lsoUpdateAnimalCount in lso.LSUpdate) {
                            lsoUpdateAnimalCount.refId = insertedId
                        }
                        Log.e("TAG", "findViewById: lsoUpdate?.LSUpdate)" + lso.LSUpdate)
                        database.lsoUpdateAnimalCountDao().insert(lso.LSUpdate)
                        submitLogFile(lso)
                    }
                    runOnUiThread(Runnable {
                        Toastic.toastic(
                            context = this@LiveStockUpdatePreviewActivity,
                            message = getString(R.string.data_save_sucessfully),
                            duration = Toastic.LENGTH_LONG,
                            type = Toastic.SUCCESS,
                            isIconAnimated = false
                        ).show()
                    })
                    isSaveDataDB = true
                }
                // Open Dialog Kkkkkkkk
                successPopUpDialog()
//                startActivity(Intent(this@LiveStockUpdatePreviewActivity, LiveStockUpdateHistoryActivity::class.java))

            }
        })

        binding.btnSaveAndVerify.setOnClickListener(View.OnClickListener {
//            UpdateService.isUploadProcessRunning = true
            if (!isSaveDataDB) {
                GlobalScope.launch {
                    lsoUpdateObject?.let { lso ->
                        insertedId = database.lsoUpdateDao().insert(lso)
                        for (lsoUpdateAnimalCount in lso.LSUpdate) {
                            lsoUpdateAnimalCount.refId = insertedId!!
                        }
                        Log.e("TAG", "findViewById: lsoUpdate?.LSUpdate)" + lso.LSUpdate)
                        database.lsoUpdateAnimalCountDao().insert(lso.LSUpdate)
                        submitLogFile(lso)
                    }
                    isSaveDataDB = true
                }
            }
            if (!checkPermission()) {
                try {
                    requestPermission()
                    if (Build.MANUFACTURER == "TECNO MOBILE LIMITED" && Build.BRAND == "TECNO" || Build.BRAND == "samsung" || Build.BRAND == "OPPO" || Build.BRAND == "vivo") {
                        Log.e("#brand", Build.BRAND)

                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        val uri = Uri.fromParts("package", packageName, null)
                        intent.data = uri
                        startActivity(intent)
                    }
                } catch (e: ActivityNotFoundException) {
                    val intent = Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                    startActivity(intent)
                }
                UpdateService.isUploadProcessRunning = false
            } else {
                Common_Fun.ChiefIDCardDialog(
                    this@LiveStockUpdatePreviewActivity,
                    "Verify Chief ID Card",
                    {
                        runOnUiThread(Runnable {
                            Log.e(
                                "TAG",
                                "Scanner Scan: " + it.text.toString().replace("\n", "").trim()
                            )
                            Log.e("TAG", "Scanner Scan: LRMIS" + selectedChiefObject!!.lrmisNumber)
                            if (selectedChiefObject!!.serialNo == it.text.toString()
                                    .replace("\n", "")
                                    .trim()
                            ) {
                                if (Common_Fun.alertDialog!!.isShowing()) {
                                    Common_Fun.alertDialog!!.dismiss()
                                }
                                Toastic.toastic(
                                    context = this@LiveStockUpdatePreviewActivity,
                                    message = getString(R.string.verification_successfully_completed),
                                    duration = Toastic.LENGTH_LONG,
                                    type = Toastic.SUCCESS,
                                    isIconAnimated = false
                                ).show()
                                lsoUpdateObject!!.isChiefVerified = true
                                GlobalScope.launch {
                                    database.lsoUpdateDao()
                                        .updateIsVerification(
                                            selectedChiefObject!!.lrmisNumber!!,
                                            true
                                        )
                                }
                                if (Common_Fun.isNetworkConnected(this@LiveStockUpdatePreviewActivity)) {
                                    UpdateService.isUploadProcessRunning = true
                                    UpdateLiveStock()
                                } else {
                                    UpdateService.isUploadProcessRunning = false
                                    successPopUpDialog()
                                }


                            } else {
                                if (Common_Fun.alertDialog!!.isShowing()) {
                                    Common_Fun.alertDialog!!.dismiss()
                                }
                                Toastic.toastic(
                                    context = this@LiveStockUpdatePreviewActivity,
                                    message = getString(R.string.verification_donot_match),
                                    duration = Toastic.LENGTH_SHORT,
                                    type = Toastic.WARNING,
                                    isIconAnimated = false
                                ).show()
                                UpdateService.isUploadProcessRunning = false
                            }
                        })
                    },
                    {
                        runOnUiThread {
                            Log.e("TAG", "Camera initialization error: ${it.message}")
                            Common_Fun.snackBar(
                                binding.root,
                                it.message.toString()
                            )
                            if (Common_Fun.alertDialog!!.isShowing()) {
                                Common_Fun.alertDialog!!.dismiss()
                            }
                            UpdateService.isUploadProcessRunning = false
                        }
                    },
                    object : Common_Fun.Companion.OnCloseBtnClickListener() {
                        override fun onUpdateComplete(status: Int) {
//                            startActivity(
//                                Intent(
//                                    this@LiveStockUpdatePreviewActivity,
//                                    HomeActivity::class.java
//                                )
//                            )
                            if (Common_Fun.alertDialog!!.isShowing()) {
                                Common_Fun.alertDialog!!.dismiss()
                            }
                            UpdateService.isUploadProcessRunning = false
                        }
                    })
            }

        })
        binding.toolbar.imgBack.setOnClickListener(View.OnClickListener { onBackPressed() })
        binding.btnClose.setOnClickListener(View.OnClickListener {
            val intent = Intent(this@LiveStockUpdatePreviewActivity, HomeActivity::class.java)
            startActivity(intent)
        })
    }

//    private fun livestockSucessApiCalled(isLsSummary: Boolean, isLsStock: Boolean) {
//        if (isLsStock && isLsSummary) {
//            loadingPopup.dismiss()
//            GlobalScope.launch {
//
////
//            val intent = Intent(
//                    this@FindOwnerActivity, LiveStockUpdateActivity::class.java
//                )
//                intent.putExtra(
//                    Constants.Main.PASS_CHIEF_LRMIS, binding.etNumberOfChief.text.toString()
//                )
//                intent.putExtra(
//                    Constants.Main.PASS_OWNER_LRMIS, binding.etOwnerLrmis.text.toString()
//                )
//                intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectedCategory)
//                startActivity(intent)
//            }
//        }
//    }

    private fun successPopUpDialog() {
        UpdateService.isUploadProcessRunning = false
        GlobalScope.launch(Dispatchers.Main) {

            var pd = CommonPopup(this@LiveStockUpdatePreviewActivity)
            var type = resources.getString(R.string.app_name)
            var msg =
                "Data Successfully saved. \n\nDo you wish to continue doing update with same Chief and Livestock Owner"
            pd.setTitle(type)
            pd.setSubTitle(msg)
            pd.setCancelable(false)
            pd.visibleSameChiefDiffOwnerButton()
            pd.visibleGoneCancelButton()
            pd.visibleSameChiefSameOwnerButton()
            pd.setonAcceptButton(
                resources.getString(R.string.finish_to_update),
                object : CommonPopup.OnAcceptClick {
                    override fun onAccept() {
                        pd.dismiss()
                        startActivity(
                            Intent(
                                this@LiveStockUpdatePreviewActivity,
                                LiveStockUpdateHistoryActivity::class.java
                            ).putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_UPDATE)
                        )
                        FindOwnerActivity.tempLSOObject = null
                    }
                })
            pd.setonDiffOwnerButton(
                resources.getString(R.string.same_chief_different_livestock),
                object : CommonPopup.OnDiffOwnerClick {
                    override fun onDiffOwner() {
                        pd.dismiss()
                        FindOwnerActivity.tempLSOObject = lsoUpdateObject!!
//                        val jsonString = LSOUpdate.getJSON(lsoUpdateMutableList!!)
                        val intent = Intent(this@LiveStockUpdatePreviewActivity, FindOwnerActivity::class.java)
                        intent.putExtra("Live stock", "0")
//                        intent.putExtra(Constants.Main.PASS_LSO_UPDATE_LIST, jsonString)
                        startActivity (intent)
                        finish()
//                        dataFetchApi()
                    }
                })
            pd.setonSameOwnerButton(
                resources.getString(R.string.same_chief_same_livestock),
                object : CommonPopup.OnSameOwnerClick {
                    override fun onSameOwner() {
                        pd.dismiss()
                        dataFetchApi()
                    }
                })
            pd.show()
        }

    }

    private fun dataFetchApi () {
        var isLsSummary = false
        var isLsStock = false

        if (Common_Fun.isNetworkConnected(this@LiveStockUpdatePreviewActivity)) {
            loadingPopup.show()
            getLiveStockSummaryApi(lsoUpdateObject!!.areaID.toString(),
                object : UpdateService.OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        isLsSummary = true
                        livestockSucessApiCalled(isLsSummary, isLsStock)
                    }
                })

            getLiveStockApi(lsoUpdateObject!!.areaID.toString(),
                object : UpdateService.OnUpdateCompleteListener() {
                    override fun onUpdateComplete(status: Int) {
                        isLsStock = true
                        livestockSucessApiCalled(isLsSummary, isLsStock)
                    }
                })
        } else {
            livestockSucessApiCalled(true, true)
        }
    }

    private fun livestockSucessApiCalled(isLsSummary: Boolean, isLsStock: Boolean) {
        if (isLsStock && isLsSummary) {
            loadingPopup.dismiss()

            GlobalScope.launch {
                val livestockSummary =
                    database.liveStockSummaryDao()
                        .getLiveStockSummariesByLRMIS_Area_Category(
                            lsoUpdateObject!!.LRMISNumberofLOS.toString(),
                            lsoUpdateObject!!.areaID!!,
                            lsoUpdateObject!!.categoryID!!
                        )
                FindOwnerActivity.removedLiveStockSummary =
                    livestockSummary.toMutableList()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    FindOwnerActivity.removedLiveStockSummary!!.removeIf { it.total == 0 && it.maleCount == 0 && it.femaleCount == 0 && it.initCount == 0}
                }

                val livestockList =
                    database.liveStockDao()
                        .getLiveStocksByLRMIS_Area_Category(
                            lsoUpdateObject!!.LRMISNumberofLOS.toString(),
                            lsoUpdateObject!!.areaID!!,
                            lsoUpdateObject!!.categoryID!!
                        )
                FindOwnerActivity.removedLiveStockList =
                    livestockList.toMutableList()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    FindOwnerActivity.removedLiveStockList!!.removeIf { it.maleCount == 0 && it.femaleCount == 0 }
                }

                // Clear static data to ensure fresh state in LiveStockUpdateActivity
                LiveStockUpdateActivity.passLsoUpdateList = null
                FindOwnerActivity.tempLSOObject = null

                val intent = Intent(
                    this@LiveStockUpdatePreviewActivity, LiveStockUpdateActivity::class.java
                )
                intent.putExtra(
                    Constants.Main.PASS_CHIEF_LRMIS, lsoUpdateObject!!.LRMISNumberofChief.toString()
                )
                intent.putExtra(
                    Constants.Main.PASS_OWNER_LRMIS, lsoUpdateObject!!.LRMISNumberofLOS.toString()
                )
                intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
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
                lsoUpdateObject!!.LRMISNumberofLOS.toString() ,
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
                        Log.e("TAG", "onFailure: live stock summary" + error)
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
                lsoUpdateObject!!.LRMISNumberofLOS.toString() ,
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
                        Log.e("TAG", "onFailure: chief" + error)
                        callback.onUpdateComplete(0)
                    }
                })
        } catch (e: Exception) {
            callback.onUpdateComplete(0)
        }
    }

    private fun UpdateLiveStock() {

        GlobalScope.launch {
//            Log.e("TAG", "findViewById: lsUpdateList" + lsoUpdateMutableList)
            withContext(Dispatchers.Main) {
                loadingPopup.show()
            }

            connectionHelper.liveStockUpdateApi(lsoUpdateObject!!, object :
                ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    GlobalScope.launch {
                        withContext(Dispatchers.Main) {
                            loadingPopup.dismiss()
                        }
                        val abc = database.lsoUpdateDao()
                            .updateUploadStatus(insertedId!!, Constants.Main.UPLOADED)
                        Log.e("TAG", "###### : abc : $abc")
                        Log.e("TAG", "###### : insertedId : $insertedId")
                    }
                    lsoUpdateObject!!.uploadStatus = Constants.Main.UPLOADED
                    val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                    if (areaCSV.isNotEmpty()) {
                        val application: MyApp = application as MyApp
                        if (application.getUpdateService() != null) {
                            GlobalScope.launch {
                                withContext(Dispatchers.Main) {
                                    loadingPopup.show()
                                }
                            }
                            application.getUpdateService()!!
                                .runManualUpdate(UpdateService.ApiEnum.ALL.primeNumber,
                                    areaCSV, true,
                                    object : UpdateService.OnUpdateCompleteListener() {
                                        override fun onUpdateComplete(status: Int) {
                                            GlobalScope.launch {
                                                withContext(Dispatchers.Main) {
                                                    loadingPopup.dismiss()
                                                }
                                            }
                                            if (status == 1) {
                                                Log.e("TAG", "onUpdateComplete: status==> $status")
                                            }
                                            successPopUpDialog()
                                        }
                                    })
                        }
                    } else{
                        successPopUpDialog()
                    }

                    // Open Dialog Kkkkkkkk
//                    val intent =
//                        Intent(this@LiveStockUpdatePreviewActivity, LiveStockUpdateHistoryActivity::class.java)
//                    startActivity(intent)
                    UpdateService.isUploadProcessRunning = false
                }

                override fun onFailure(error: String) {
                    GlobalScope.launch {
                        withContext(Dispatchers.Main) {
                            loadingPopup.dismiss()
                        }
                    }
                    Log.e("TAG", "onfail callback : KKK ===> " + error)
                    UpdateService.isUploadProcessRunning = false
                }
            })
        }
    }

    private fun setrecyclerView() {
        binding.stockUpdateReviewRecycler!!.setHasFixedSize(true)
        binding.stockUpdateReviewRecycler!!.layoutManager = LinearLayoutManager(this)
        adapter = LiveStockUpdateAdapter(lsoUpdateObject!!.LSUpdate,this@LiveStockUpdatePreviewActivity)
        binding.stockUpdateReviewRecycler!!.adapter = adapter
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    /**
     * Submits the log file with the provided [LSOUpdate] object.
     *
     * @param lsoObject The LSOUpdate object to be included in the log.
     */
    private fun submitLogFile(lsoObject: LSOUpdate?) {
        val logFileHelper = LogFileHelper(this)

        val logDate =
            DateFormat.format(Common_Fun.PLogFormat, System.currentTimeMillis()).toString()

        val jsonObject = JSONObject().apply {
            put("logDate", logDate)
            put("LSOListSaveDB", lsoObject)
        }
        logFileHelper.writeToExternalStorage(jsonObject.toString())
    }

    private fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.CAMERA
                ), 1
            )
        } else {
            ActivityCompat.requestPermissions(
                this, arrayOf(
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA
                ), 1
            )
        }
    }

    private fun checkPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val result1 =
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
            val result2 = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            if (result1 == 0 && result2 == 0) {
                return true
            }
        } else {
            val result =
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            val result1 =
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            val result2 = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            if (result == 0 && result1 == 0 && result2 == 0) {
                return true
            }
        }
        return false
    }
}