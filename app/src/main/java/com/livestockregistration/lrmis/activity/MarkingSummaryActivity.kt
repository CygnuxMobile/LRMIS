package com.livestockregistration.lrmis.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.adapter.MarkingSummaryOuterAdapter
import com.livestockregistration.lrmis.databinding.ActivityMarkingSummaryBinding
import com.livestockregistration.lrmis.model.Api_model.MarkingSummary
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MarkingSummaryActivity : MyBaseActivity(), View.OnClickListener {
    private lateinit var binding: ActivityMarkingSummaryBinding
    private var chiefLRMISNo: String? = null
    private var ownerLRMISNo: String? = null
    private var ownerAreadID: Int? = 0
    private var selectCategory: NameIdBindModel? = null
    lateinit var database: AppDatabase
    private var markingSummary: List<MarkingSummary>? = null
    private var recyclerView: RecyclerView? = null
    private var outerAdapter: MarkingSummaryOuterAdapter? = null
    private var speciesWiseMarkingSummary: HashMap<String, List<MarkingSummary>> = HashMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMarkingSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()

        init()

    }

    private fun init() {
        database = AppDatabase.getDatabase(this)

        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        ownerAreadID = intent.getIntExtra(Constants.Main.PASS_AREA_ID,0)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        binding.toolbar.txtTitle.setText(R.string.livestock_marking)
        binding.toolbar.txtSubTitle.setText(R.string.marking_summary)

        GlobalScope.launch {
            val lsoList = database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
            withContext(Dispatchers.Main) {
                if (database.markingSummaryDao().getRowCount() != 0) {
                    markingSummary = database.markingSummaryDao()
                        .getMarkingSummariesByLRMIS_Area_Category(
                            ownerLRMISNo!!,
                            ownerAreadID!!,
                            selectCategory!!.id
                        )
//                    markingSummary = FindOwnerActivity.markingSummaryList
                    withContext(Dispatchers.Main) {
                        if (!markingSummary.isNullOrEmpty()) {
                            Log.d("TAG", "init: markingSummary List : " + Gson().toJson(markingSummary))
                            val sortedList = markingSummary!!.sortedBy { it.animalKindID }
                            markingSummary = sortedList
                            if (!markingSummary!!.isEmpty()) {
                                binding.tvNoDataFound.visibility = View.GONE
                                binding.rclStockUpdateHistory.visibility = View.VISIBLE
                                outerSetAdapater(markingSummary!!)
                            } else {
                                binding.tvNoDataFound.visibility = View.VISIBLE
                                binding.rclStockUpdateHistory.visibility = View.GONE
                            }
                        } else  {
                            binding.tvNoDataFound.visibility = View.VISIBLE
                            binding.rclStockUpdateHistory.visibility = View.GONE
                        }
                    }
                }
            }
        }

        binding.btnNext.setOnClickListener(this)
        binding.toolbar.imgBack.setOnClickListener(this)
    }

    fun outerSetAdapater(lsoSummaryObj: List<MarkingSummary>) {
        runOnUiThread(Runnable {
            recyclerView = binding.rclStockUpdateHistory
            recyclerView!!.setHasFixedSize(true)
            recyclerView!!.layoutManager = LinearLayoutManager(this)
            var tempMarkingSummary = lsoSummaryObj.filter { it.maleCount != 0 || it.femaleCount != 0 }
            tempMarkingSummary = tempMarkingSummary.filter { (it.maleMarkedCount ?: 0) > 0 || (it.femaleMarkedCount ?: 0) > 0 }
            speciesWiseMarkingSummary = groupByLRMISNumberofChief(tempMarkingSummary)
            val speciesList = arrayListOf<String>()

            if (tempMarkingSummary.isNotEmpty()) {
                binding.tvNoDataFound.visibility = View.GONE
                binding.rclStockUpdateHistory.visibility = View.VISIBLE
            } else {
                binding.tvNoDataFound.visibility = View.VISIBLE
                binding.rclStockUpdateHistory.visibility = View.GONE
            }

            for (key in speciesWiseMarkingSummary.keys) {
                speciesList.add(key)
            }

            outerAdapter = MarkingSummaryOuterAdapter(this,
                speciesWiseMarkingSummary, speciesList,
                object : MarkingSummaryOuterAdapter.MarkingSummaryOuterOnClickListener {
                    override fun onClick(view: View?, position: Int) {

                    }
                }
            )
            recyclerView!!.adapter = outerAdapter
        })
    }

    fun groupByLRMISNumberofChief(markingSummaryList: List<MarkingSummary>): HashMap<String, List<MarkingSummary>> {
        val animalWiseMarkingSummary = HashMap<String, List<MarkingSummary>>()
        for (lsoUpdate in markingSummaryList) {
            val animalKind = lsoUpdate.animalKind
            if (animalKind != null) {
                val existingLSOUpdates = animalWiseMarkingSummary[animalKind]
                val newLSOUpdates = if (existingLSOUpdates == null) {
                    ArrayList<MarkingSummary>()
                } else {
                    ArrayList(existingLSOUpdates)
                }
                newLSOUpdates.add(lsoUpdate)
                animalWiseMarkingSummary[animalKind] = newLSOUpdates
            }
        }

        return animalWiseMarkingSummary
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