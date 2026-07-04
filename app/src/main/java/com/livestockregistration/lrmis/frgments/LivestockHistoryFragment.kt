package com.livestockregistration.lrmis.frgments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Context.RECEIVER_EXPORTED
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.activity.LiveStockUpdatePreviewActivity
import com.livestockregistration.lrmis.adapter.InnerLiveStockHistoryAdapter
import com.livestockregistration.lrmis.adapter.OuterLiveStockHistoryAdapter
import com.livestockregistration.lrmis.databinding.FragmentLivestockHistoryBinding
import com.livestockregistration.lrmis.model.Api_model.Chief
import com.livestockregistration.lrmis.model.LSOUpdate
import com.livestockregistration.lrmis.model.NameIdBindModel
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class LivestockHistoryFragment : Fragment() {
    private lateinit var binding: FragmentLivestockHistoryBinding
    var recyclerView: RecyclerView? = null
    var adapter: InnerLiveStockHistoryAdapter? = null
    var outerAdapter: OuterLiveStockHistoryAdapter? = null
    lateinit var database: AppDatabase
    var lsoUpdateObj: LSOUpdate? = null
    var ownerLRMISNo: String? = null
    var selectedChief: Chief? = null
    var chiefLRMISNo: String? = null
    var selectCategory: NameIdBindModel? = null
    var getHistoryObj: String? = null
    var lsoUpdates: List<LSOUpdate>? = null
    var chiefWiseLSOUpdate: HashMap<String, List<LSOUpdate>> = HashMap()
    private var updateStockReceiver: BroadcastReceiver? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentLivestockHistoryBinding.inflate(inflater, container, false)
        val view = binding.root

        database = AppDatabase.getDatabase(requireActivity())


        try {
            val intentFilter = IntentFilter("com.livestockregistration.lrmis.LSUPDATE")
            val intentFilterFirst = IntentFilter("com.livestockregistration.lrmis.LSUPDATE_FIRST")

            updateStockReceiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    init()
                }
            }

            if (updateStockReceiver != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requireContext().registerReceiver(
                        updateStockReceiver,
                        intentFilter,
                        RECEIVER_EXPORTED
                    )
                    requireContext().registerReceiver(
                        updateStockReceiver,
                        intentFilterFirst,
                        RECEIVER_EXPORTED
                    )
                } else {
                    requireContext().registerReceiver(updateStockReceiver, intentFilter)
                    requireContext().registerReceiver(updateStockReceiver, intentFilterFirst)
                }
            }
        } catch (ex: Exception) {

        }

        init()

        return view
    }

    override fun onDestroy() {
        super.onDestroy()
        requireContext().unregisterReceiver(updateStockReceiver)
    }
    private fun init() {

        getHistoryObj = requireActivity().intent.getStringExtra(Constants.Main.PASS_HISTORY)
        GlobalScope.launch {
            if (getHistoryObj == Constants.Main.STOCK_UPDATE) {
                selectCategory =
                    requireActivity().intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?
                ownerLRMISNo =
                    requireActivity().intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
                val lsoObj =
                    database.lsoListDao().getLrmisNumberIduForLrmisNumber(ownerLRMISNo!!)
                lsoUpdates = database.lsoUpdateDao()
                    .getLSOUpdatesByLRMISNumberofLOS(lsoObj.lrmisNumberIdu!!)
                if (!lsoUpdates!!.isEmpty()) {
                    val sortedList = lsoUpdates!!.sortedBy { it.LRMISNumberofChief }
                    lsoUpdates = sortedList
                    for (lsoUpdate in lsoUpdates!!) {
                        val animalObj = database.lsoUpdateAnimalCountDao()
                            .getLSOUpdateAnimalsByLRMISNumber(
                                lsoUpdate.LRMISNumberofLOS!!,
                                refId = lsoUpdate.Id
                            )
                        lsoUpdate.LSUpdate = animalObj
                    }
                    if (!lsoUpdates!!.isEmpty()) {
                        outerSetAdapater(lsoUpdates!!)
                    }
                }
            } else {
                if (database.lsoUpdateDao().getRowCount() != 0) {
                    lsoUpdates = database.lsoUpdateDao().getAllFirstModuleLSOUpdates()
                    Log.d("TAG", "##init: lsoUpdates$lsoUpdates")

                    val sortedList = lsoUpdates!!.sortedBy { it.LRMISNumberofChief }
                    Log.d("TAG", "##init: sortedList" + sortedList)
                    lsoUpdates = sortedList
                    Log.d("TAG", "##init: lsoUpdates 11" + lsoUpdates)
                    for (lsoUpdate in lsoUpdates!!) {
                        val animalObj =
                            database.lsoUpdateAnimalCountDao().getLSOUpdateAnimalsByLRMISNumber(
                                lsoUpdate.LRMISNumberofLOS!!,
                                refId = lsoUpdate.Id
                            )
                        database.lsoUpdateAnimalCountDao()
                            .getLSOUpdateAnimal(lsoUpdate.LRMISNumberofLOS!!)
                        lsoUpdate.LSUpdate = animalObj
                    }
                    if (!lsoUpdates!!.isEmpty()) {
                        outerSetAdapater(lsoUpdates!!)
                    }
                }
            }
        }


        binding.btnUpdate.setOnClickListener(View.OnClickListener {

            val intent =
                Intent(
                    requireActivity(),
                    LiveStockUpdatePreviewActivity::class.java
                )
            intent.putExtra(Constants.Main.PASS_LSO_UPDATE_LIST, lsoUpdateObj)
            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, selectedChief)
            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS_NUMBER, chiefLRMISNo)
            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS_NUMBER, ownerLRMISNo)
            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
            intent.putExtra(Constants.Main.PASS_VISIBILITY, Constants.Main.SAVE)
            startActivity(intent)

        })

    }

    fun outerSetAdapater(lsoUpdates: List<LSOUpdate>) {
        requireActivity().runOnUiThread(Runnable {
            recyclerView = binding.rclStockUpdateHistory
            recyclerView!!.setHasFixedSize(true)
            recyclerView!!.layoutManager = LinearLayoutManager(requireActivity())
            chiefWiseLSOUpdate = groupByLRMISNumberofChief(lsoUpdates)
            val chiefList = arrayListOf<String>()

            for (key in chiefWiseLSOUpdate.keys) {
                chiefList.add(key)
            }

            outerAdapter = OuterLiveStockHistoryAdapter(requireActivity(),
                chiefWiseLSOUpdate, chiefList,
                object : OuterLiveStockHistoryAdapter.OuterLivestockOnClickListener {
                    override fun onClick(view: View?, position: Int) {

                    }
                }
            )
            recyclerView!!.adapter = outerAdapter
        })
    }

    fun groupByLRMISNumberofChief(lsoUpdateList: List<LSOUpdate>): HashMap<String, List<LSOUpdate>> {
        val chiefWiseLSOUpdate = HashMap<String, List<LSOUpdate>>()
        for (lsoUpdate in lsoUpdateList) {
            val lRMISNumberofChief = lsoUpdate.LRMISNumberofChief
            if (lRMISNumberofChief != null) {
                val existingLSOUpdates = chiefWiseLSOUpdate[lRMISNumberofChief]
                val newLSOUpdates = if (existingLSOUpdates == null) {
                    ArrayList<LSOUpdate>()
                } else {
                    ArrayList(existingLSOUpdates)
                }
                newLSOUpdates.add(lsoUpdate)
                chiefWiseLSOUpdate[lRMISNumberofChief] = newLSOUpdates
            }
        }

        return chiefWiseLSOUpdate
    }

}
