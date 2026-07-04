package com.livestockregistration.lrmis.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.adapter.RegisteredStockOuterAdapter
import com.livestockregistration.lrmis.databinding.ActivityMasterStockRegisterBinding
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MasterStockRegisterActivity : MyBaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityMasterStockRegisterBinding
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var selectCategory: NameIdBindModel? = null
    lateinit var database: AppDatabase
    private var livestockSummary: List<LiveStockSummary>? = null
    private var recyclerView: RecyclerView? = null
    private var outerAdapter: RegisteredStockOuterAdapter? = null
    private var speciesWiseLSSummary: HashMap<String, List<LiveStockSummary>> = HashMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMasterStockRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        init()

    }

    private fun init() {
        database = AppDatabase.getDatabase(this)

        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        binding.toolbar.txtTitle.setText(R.string.livestock_update)
        binding.toolbar.txtSubTitle.setText(R.string.master_stock_register)

        GlobalScope.launch {
            val lsoList = database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
            withContext(Dispatchers.Main) {
                if (database.liveStockSummaryDao().getRowCount() != 0) {
                    livestockSummary = database.liveStockSummaryDao()
                        .getLiveStockSummariesByLRMIS_Area_Category(
                            ownerLRMISNo!!,
                            lsoList.areaID!!,
                            selectCategory!!.id
                        )
                    livestockSummary = FindOwnerActivity.removedLiveStockSummary

                    val sortedList = livestockSummary!!.sortedBy { it.animalKindID }
                    livestockSummary = sortedList
                    if (!livestockSummary!!.isEmpty()) {
                        binding.tvNoDataFound.visibility = View.GONE
                        binding.rclStockUpdateHistory.visibility = View.VISIBLE
                        outerSetAdapater(livestockSummary!!)
                    } else {
                        binding.tvNoDataFound.visibility = View.VISIBLE
                        binding.rclStockUpdateHistory.visibility = View.GONE
                    }
                }
            }
        }

        binding.btnNext.setOnClickListener(this)
        binding.toolbar.imgBack.setOnClickListener(this)
    }

    fun outerSetAdapater(lsoSummaryObj: List<LiveStockSummary>) {
        runOnUiThread(Runnable {
            recyclerView = binding.rclStockUpdateHistory
            recyclerView!!.setHasFixedSize(true)
            recyclerView!!.layoutManager = LinearLayoutManager(this)
            var tempMarkingSummary = lsoSummaryObj.filter { it.maleCount != 0 || it.femaleCount != 0 }
            speciesWiseLSSummary = groupByLRMISNumberofChief(tempMarkingSummary)
            val speciesList = arrayListOf<String>()

            for (key in speciesWiseLSSummary.keys) {
                speciesList.add(key)
            }

            if (speciesWiseLSSummary.isNotEmpty()) {
                binding.tvNoDataFound.visibility = View.GONE
                binding.rclStockUpdateHistory.visibility = View.VISIBLE
                outerAdapter = RegisteredStockOuterAdapter(this,
                    speciesWiseLSSummary, speciesList,
                    object : RegisteredStockOuterAdapter.RegisteredStockOuterOnClickListener {
                        override fun onClick(view: View?, position: Int) {

                        }
                    }
                )
                recyclerView!!.adapter = outerAdapter
            } else {
                binding.tvNoDataFound.visibility = View.VISIBLE
                binding.rclStockUpdateHistory.visibility = View.GONE
            }
        })
    }

    fun groupByLRMISNumberofChief(liveStockSummaryList: List<LiveStockSummary>): HashMap<String, List<LiveStockSummary>> {
        val animalWiseLiveStockSummary = HashMap<String, List<LiveStockSummary>>()
        for (lsoUpdate in liveStockSummaryList) {
            val animalKind = lsoUpdate.animalKind
            if (animalKind != null) {
                val existingLSOUpdates = animalWiseLiveStockSummary[animalKind]
                val newLSOUpdates = if (existingLSOUpdates == null) {
                    ArrayList<LiveStockSummary>()
                } else {
                    ArrayList(existingLSOUpdates)
                }
                newLSOUpdates.add(lsoUpdate)
                animalWiseLiveStockSummary[animalKind] = newLSOUpdates
            }
        }

        return animalWiseLiveStockSummary
    }


    override fun onClick(view: View) {
        val getId = view.id
        if (getId == R.id.btn_next) {
            val resultIntent = Intent()
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        } else if (getId == R.id.img_back) {
            onBackPressed()
        }
    }
}