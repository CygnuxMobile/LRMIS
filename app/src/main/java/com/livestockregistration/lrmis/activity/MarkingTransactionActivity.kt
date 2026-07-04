package com.livestockregistration.lrmis.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import com.google.gson.Gson
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Common.NonScrollableLinearLayoutManager
import com.livestockregistration.lrmis.Common.SharedPref
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.adapter.MarkingTransactionAdapter
import com.livestockregistration.lrmis.databinding.ActivityMarkingTransactionBinding
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.MarkingTransactions
import com.livestockregistration.lrmis.model.MarkingUpdate
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MarkingTransactionActivity : MyBaseActivity(), View.OnClickListener {
    var TAG = "MarkingTransactionActivity"
    private lateinit var binding: ActivityMarkingTransactionBinding
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var selectCategory: NameIdBindModel? = null
    private val database: AppDatabase = AppDatabase.getDatabase(this)
    private var selectedChiefObject: Chief? = null
    var adapter: MarkingTransactionAdapter? = null
    private var markingUpdateObject: MarkingUpdate? = null
    private val markingTransactionList: MutableList<MarkingTransactions> = mutableListOf()
    var tempUpdatedList: List<MarkingTransactions>? = null
    val REQUEST_CODE_MARKING_SUMMARY = 100
    private var ownerAreadID: Int? = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMarkingTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        findViewById()
    }

    private fun findViewById() {

        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        ownerAreadID = intent.getIntExtra(Constants.Main.PASS_AREA_ID,0)
        binding.toolbar.txtTitle.setText(R.string.msg_Marking_Transaction)
        binding.toolbar.imageTimeMachine.visibility = View.VISIBLE
        binding.toolbar.imageTimeMachine.setImageResource(R.drawable.icon_information_white)
        binding.txtChiefNumber.text = chiefLRMISNo
        binding.txtOwnerNumber.text = ownerLRMISNo
        binding.txtChiefCategory.text = selectCategory!!.name


        try {
            GlobalScope.launch {
                selectedChiefObject = database.chiefDao().getChiefByLrmisNumber(chiefLRMISNo.toString())

                binding.txtChiefDistrict.text = selectedChiefObject!!.districtName
                binding.txtChiefArea.text = selectedChiefObject!!.areaName
                binding.txtChiefWard.text = selectedChiefObject!!.wardName
                binding.txtChiefName.text = selectedChiefObject!!.chiefName.toString()
                binding.txtChiefName.isSelected = true

                GlobalScope.launch {
                    val lsoObj = database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
                    withContext(Dispatchers.Main) {
                        binding.txtLsoName.text = lsoObj.name
                        binding.txtLsoName.isSelected = true
                    }
                }

                val markingList =
                    database.markingDao().getMarkingByLRMIS_Area_Category(
                        ownerLRMISNo.toString(),
                        selectedChiefObject!!.areaID!!,
                        selectCategory!!.id
                    )
                val tempMarkingList = markingList.filter { it.maleCount!! + it.femaleCount!! != 0 }
                withContext(Dispatchers.Main) {
                    tempMarkingList.let {
                        for (marking in it) {
                            val markingAnimalCount = MarkingTransactions(
                                Id = 0,
                                refId = marking.DBId,
                                AnimalKind = marking.animalKind,
                                AnimalKindID = marking.animalKindID,
                                oldMaleCount = marking.maleCount!!,
                                oldFemaleCount = marking.femaleCount!!,
                                oldMaleMarkedCount = marking.maleMarkedCount!!,
                                oldFemaleMarkedCount = marking.femaleMarkedCount!!,
                                areaID = marking.areaID,
                                LRMISNumberIdu = marking.lrmisNumberIdu,
                                Reason = "",
                            )

                            markingTransactionList.add(markingAnimalCount)
                        }
                    }
                    setRecyclerView()
                }

                markingUpdateObject = MarkingUpdate(
                    Id = 0,
                    LRMISNumberIdu = ownerLRMISNo,
                    LRMISNumberOfChief = chiefLRMISNo,
                    CategoryID = selectCategory!!.id,
                    MarkedBy = SharedPref.read(SharedPref.USER_Name),
                    uploadStatus = 0,
                    areaID = selectedChiefObject!!.areaID!!,
                    LastMarkDate = Common_Fun.getCurrentDateTime()
                )
            }

        } catch (e: Exception) {

        }

        binding.btnPreview.setOnClickListener(this)
        binding.toolbar.imgBack.setOnClickListener(this)
        binding.toolbar.imageTimeMachine.setOnClickListener(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun onClick(view: View) {
        val getId = view.id
        if (getId == R.id.btn_preview) {
            if (tempUpdatedList!!.isNotEmpty()) {
                val hasNonZeroCounts = tempUpdatedList?.any {
                    it.MaleMarkedCount ?: 0 > 0 || it.FemaleMarkedCount ?: 0 > 0
                } ?: false
                if (!hasNonZeroCounts){
                    Common_Fun.snackBar(binding.root, Constants.Main.ENTER_MARK_ANY_ONE_SPECIES)
                    return
                }
                val markingList = tempUpdatedList!!.toMutableList()
//                markingList.removeAll { it.MaleMarkedCount == 0 && it.FemaleMarkedCount == 0 }
                val maleCountReasonCheck = markingList.any { transaction ->
                    val temp = (transaction.oldMaleMarkedCount ?: 0) + (transaction.MaleMarkedCount ?: 0)
                    temp != (transaction.oldMaleCount ?: 0) && (transaction.Reason.isNullOrBlank())
                }
                val femaleCountReasonCheck = markingList.any { transaction ->
                    val temp = (transaction.oldFemaleMarkedCount ?: 0) + (transaction.FemaleMarkedCount ?: 0)
                    temp != (transaction.oldFemaleCount ?: 0) && (transaction.Reason.isNullOrBlank())
                }
                if (maleCountReasonCheck ||  femaleCountReasonCheck) {
                    Common_Fun.snackBar(binding.root, Constants.Main.PLEASE_ENTER_REASON)
                } else {
                    markingUpdateObject!!.MarkingTransactions = markingList
                    Log.e(TAG, "onClick: markingUpdateObject" + Gson().toJson(tempUpdatedList))
                    if (markingUpdateObject!!.MarkingTransactions.isNotEmpty()) {
                        val intent = Intent(
                            this@MarkingTransactionActivity,
                            MarkingTransactionPreviewActivity::class.java
                        )
                        intent.putExtra(Constants.Main.PASS_LSOUPDATE_OBJ, markingUpdateObject)
                        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, selectedChiefObject)
                        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS_NUMBER, chiefLRMISNo)
                        intent.putExtra(Constants.Main.PASS_OWNER_LRMIS_NUMBER, ownerLRMISNo)
                        intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory!!.name)
                        intent.putExtra(Constants.Main.PASS_VISIBILITY, Constants.Main.SAVE)
                        startActivity(intent)
                    }
                }

            }
        } else if (getId == R.id.img_back) {
            onBackPressed();
        }else if (getId == R.id.imageTimeMachine) {
            val intent =
                Intent(this@MarkingTransactionActivity, MarkingSummaryActivity::class.java)
            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
            intent.putExtra(Constants.Main.PASS_AREA_ID, ownerAreadID)
            startActivityForResult(intent, REQUEST_CODE_MARKING_SUMMARY)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_MARKING_SUMMARY) {
            if (resultCode == Activity.RESULT_OK) {

            } else if (resultCode == Activity.RESULT_CANCELED) {

            }
        }


    }


    private fun setRecyclerView() {
        val layoutManager = NonScrollableLinearLayoutManager(this)
        binding.markingListRecyclerview.layoutManager = layoutManager
        layoutManager.setScrollEnabled(false)
        adapter = MarkingTransactionAdapter(
            markingTransactionList,
            this,
            object : MarkingTransactionAdapter.OnItemClickListener {
                override fun onItemClick(updatedList: List<MarkingTransactions>) {
                    tempUpdatedList = updatedList
                }
            })
        binding.markingListRecyclerview.adapter = adapter

        val allMarked = markingTransactionList.allSpeciesMarked()
        if (!allMarked) {
            binding.btnPreview.isEnabled = true
            binding.btnPreview.background = resources.getDrawable(R.drawable.rectangle_bg_teal_600_radius_24)
            binding.btnPreview.setTextColor(resources.getColor(R.color.white))
            println("## ## There are still animals left to mark.")
        } else {
            binding.btnPreview.isEnabled = false
            println("## ## All species are marked.")
        }
    }

    fun List<MarkingTransactions>.allSpeciesMarked(): Boolean {
        for (transaction in this) {
            val pendingFemaleMarkingCount = (transaction.oldFemaleCount ?: 0) - (transaction.oldFemaleMarkedCount ?: 0)
            val pendingMaleMarkingCount = (transaction.oldMaleCount ?: 0) - (transaction.oldMaleMarkedCount ?: 0)

            if (pendingFemaleMarkingCount > 0 || pendingMaleMarkingCount > 0) {
                return false
            }
        }
        return true
    }
}