package com.livestockregistration.lrmis.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.livestockregistration.lrmis.Api.ApiCallInterface
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Api.Response_Model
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
import com.livestockregistration.lrmis.adapter.MarkingTransactionPreviewAdapter
import com.livestockregistration.lrmis.databinding.ActivityMarkingTransactionPreviewBinding
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.MarkingUpdate
import com.yagmurerdogan.toastic.Toastic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class MarkingTransactionPreviewActivity : MyBaseActivity(), View.OnClickListener {
    val TAG = "MarkingTransactionPreview"
    private lateinit var binding: ActivityMarkingTransactionPreviewBinding
    private var markingUpdateObject: MarkingUpdate? = null
    private var selectedChief: Chief? = null
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var selectCategory: String? = null
    private var markingUpdateJsonString: String? = null
    private var markingUpdateListObj: MutableList<MarkingUpdate>? = null
    var adapter: MarkingTransactionPreviewAdapter? = null
    private lateinit var database: AppDatabase
    private lateinit var connectionHelper: ConnectionHelper
    private var visiblity: String? = null
    var insertedId: Long? = 0
    private lateinit var loadingPopup: LoadingPopup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMarkingTransactionPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        loadingPopup = LoadingPopup(this@MarkingTransactionPreviewActivity)
        connectionHelper = ConnectionHelper(this)
        database = AppDatabase.getDatabase(this)
        findViewById()
    }

    @SuppressLint("LongLogTag")
    private fun findViewById() {
        markingUpdateObject =
            intent.getSerializableExtra(Constants.Main.PASS_LSOUPDATE_OBJ) as? MarkingUpdate
        selectedChief = intent.getSerializableExtra(Constants.Main.PASS_CHIEF_LRMIS) as? Chief
        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS_NUMBER)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS_NUMBER)
        selectCategory = intent.getStringExtra(Constants.Main.PASS_SELECT_CATEGORY)
        visiblity = intent.getStringExtra(Constants.Main.PASS_VISIBILITY)

        binding.toolbar.txtTitle.setText(R.string.livestock_marking)
        binding.toolbar.txtSubTitle.setText(R.string.transaction_preview)

        if (visiblity == Constants.Main.SAVE) {
            binding.btnSave.visibility = View.VISIBLE
            binding.btnClose.visibility = View.GONE
        } else {
            binding.btnSave.visibility = View.GONE
            binding.btnClose.visibility = View.VISIBLE
        }

        runOnUiThread(Runnable {
            binding.txtDistrictName.text = selectedChief!!.districtName
            binding.txtAreaName.text = selectedChief!!.areaName
            binding.txtWardName.text = selectedChief!!.wardName
            binding.txtChiefName.text = selectedChief!!.chiefName.toString()
            binding.txtChiefName.isSelected = true

            binding.txtChiefNumber.text = chiefLRMISNo
            binding.txtOwnerNumber.text = ownerLRMISNo
            binding.txtCategory.text = selectCategory
        })


        GlobalScope.launch {
            val lsoObj = database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
            withContext(Dispatchers.Main) {
                binding.txtLsoName.text = lsoObj.name
                binding.txtLsoName.isSelected = true
            }
        }

        var emptyMarkingUpdate: List<MarkingUpdate> = emptyList()
        markingUpdateListObj = emptyMarkingUpdate.toMutableList()
        markingUpdateListObj!!.add(markingUpdateObject!!)
        markingUpdateJsonString = Gson().toJson(markingUpdateListObj)
        Log.d(TAG, "#Marking markingUpdateList JSON=> $markingUpdateJsonString")

        setrecyclerView()

        binding.toolbar.imgBack.setOnClickListener(this)
        binding.btnSave.setOnClickListener(this)
        binding.btnClose.setOnClickListener(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
    var isSaved = false
    override fun onClick(view: View) {
        val viewId = view.id
        if (viewId == R.id.img_back) {
            onBackPressed()
        } else if (viewId == R.id.btn_save) {
            if(!binding.btnSave.isEnabled) {
                return
            }
            binding.btnSave.isEnabled = false
            Log.e("TAG", "onClick: MARK SAVED=$isSaved")
            if (isSaved){
                return
            }
            loadingPopup.show()
            GlobalScope.launch {
                markingUpdateObject?.let { marking ->
                    insertedId = database.markingUpdateDao().insert(marking)
                    for (markingUpdateAnimalCount in marking.MarkingTransactions) {
                        markingUpdateAnimalCount.refId = insertedId
                    }
                    database.markingTransactionDao().insert(marking.MarkingTransactions)
                    submitLogFile(marking)
                }
                isSaved = true
                if (loadingPopup.isShowing){
                    loadingPopup.dismiss()
                }
                if (Common_Fun.isNetworkConnected(this@MarkingTransactionPreviewActivity)) {
                    updateMarking()
                } else {
                    runOnUiThread(Runnable {
                        binding.btnSave.isEnabled = true
                        Toastic.toastic(
                            context = this@MarkingTransactionPreviewActivity,
                            message = getString(R.string.data_save_sucessfully),
                            duration = Toastic.LENGTH_LONG,
                            type = Toastic.SUCCESS,
                            isIconAnimated = false
                        ).show()
                    })
                    startActivity(
                        Intent(
                            this@MarkingTransactionPreviewActivity,
                            LiveStockUpdateHistoryActivity::class.java
                        ).putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_MARKING)
                    )
                }
            }
        } else if (viewId == R.id.btn_close) {
            onBackPressed()
        }
    }

    private fun setrecyclerView() {
        binding.stockUpdateReviewRecycler!!.setHasFixedSize(true)
        binding.stockUpdateReviewRecycler!!.layoutManager = LinearLayoutManager(this)
        adapter = MarkingTransactionPreviewAdapter(markingUpdateObject!!.MarkingTransactions, this)
        binding.stockUpdateReviewRecycler!!.adapter = adapter
    }

    private fun updateMarking() {
        runOnUiThread(Runnable {
            loadingPopup.show()
        })
        UpdateService.isUploadProcessRunning = true
        GlobalScope.launch {
            Log.e("TAG", "findViewById: lsTransactionObj == > $markingUpdateObject")
            connectionHelper.markingTransactionUpdateApi(markingUpdateObject!!, object :
                ApiCallInterface {
                override fun onSuccess(response: Response_Model) {
                    binding.btnSave.isEnabled = true
                    GlobalScope.launch {
                        val abc =  database.markingUpdateDao().updateUploadStatus(insertedId!!, Constants.Main.UPLOADED)
                        Log.e("TAG", "###### : abc : $abc")
                        Log.e("TAG", "###### : insertedId : $insertedId")
                    }
                    runOnUiThread(Runnable {
                        loadingPopup.dismiss()
                        Toastic.toastic(
                            context = this@MarkingTransactionPreviewActivity,
                            message = getString(R.string.data_save_sucessfully),
                            duration = Toastic.LENGTH_LONG,
                            type = Toastic.SUCCESS,
                            isIconAnimated = false
                        ).show()
                        startActivity(
                            Intent(
                                this@MarkingTransactionPreviewActivity,
                                LiveStockUpdateHistoryActivity::class.java
                            ).putExtra(Constants.Main.PASS_HISTORY, Constants.Main.IS_MARKING)
                        )
                    })
                    markingUpdateObject!!.uploadStatus = Constants.Main.UPLOADED
                    val areaCSV = SharedPref.read(SharedPref.Area_Array, "").toString()
                    if (areaCSV.isNotEmpty()) {
                        val application: MyApp = application as MyApp
                        if (application.getUpdateService() != null) {
                            application.getUpdateService()!!
                                .runManualUpdate(UpdateService.ApiEnum.ALL.primeNumber,
                                    areaCSV,true,
                                    object : UpdateService.OnUpdateCompleteListener() {
                                        override fun onUpdateComplete(status: Int) {
                                            if (status == 1) {
                                                Log.e("TAG", "onUpdateComplete: status==> $status")
                                            }
                                        }
                                    })
                        }
                    }
                    UpdateService.isUploadProcessRunning = false
                }

                override fun onFailure(error: String) {
                    binding.btnSave.isEnabled = true
                    runOnUiThread(Runnable {
                        loadingPopup.dismiss()
                    })
                    Log.e("TAG", "onfail callback : KKK ===> " + error)
                    UpdateService.isUploadProcessRunning = false
                }
            })
        }
    }

    private fun submitLogFile(markingObject: MarkingUpdate?) {
        val logFileHelper = LogFileHelper(this)

        val logDate =
            DateFormat.format(Common_Fun.PLogFormat, System.currentTimeMillis()).toString()

        val jsonObject = JSONObject().apply {
            put("logDate", logDate)
            put("MarkingListSaveDB", markingObject)
        }
        logFileHelper.writeToExternalStorage(jsonObject.toString())
    }
}