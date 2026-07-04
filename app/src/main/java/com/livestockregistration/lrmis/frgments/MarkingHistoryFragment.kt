package com.livestockregistration.lrmis.frgments

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Api.ConnectionHelper
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.activity.MarkingTransactionPreviewActivity
import com.livestockregistration.lrmis.adapter.MarkingHistoryAdapter
import com.livestockregistration.lrmis.databinding.FragmentLivestockMarkingBinding
import com.livestockregistration.lrmis.model.MarkingUpdate
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MarkingHistoryFragment : Fragment() {

    private lateinit var binding: FragmentLivestockMarkingBinding
    private lateinit var database: AppDatabase
    private lateinit var connectionHelper: ConnectionHelper
    var markingUpdates: List<MarkingUpdate>? = null
    var recyclerView: RecyclerView? = null
    var markingHistoryAdapter: MarkingHistoryAdapter? = null
    private var updateStockReceiver: BroadcastReceiver? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = FragmentLivestockMarkingBinding.inflate(inflater, container, false)
        val view = binding.root

        connectionHelper = ConnectionHelper(requireActivity())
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
                        Context.RECEIVER_EXPORTED
                    )
                    requireContext().registerReceiver(
                        updateStockReceiver,
                        intentFilterFirst,
                        Context.RECEIVER_EXPORTED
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
        GlobalScope.launch {
            if (database.markingUpdateDao().getRowCount() != 0) {
                markingUpdates = database.markingUpdateDao().getAllMarkingUpdates()

                for (markingUpdate in markingUpdates!!) {
                    val animalObj = database.markingTransactionDao().getMarkingUpdateAnimalsByRefId(refId = markingUpdate.Id)
                    database.markingTransactionDao().getMarkingUpdateAnimal(markingUpdate.LRMISNumberIdu!!)
                    markingUpdate.MarkingTransactions = animalObj
                }
                if (markingUpdates!!.isNotEmpty()) {
                    val sortedMarkingUpdates = markingUpdates?.sortedByDescending { it.LastMarkDate }
                    outerSetAdapater(sortedMarkingUpdates!!)
                }
            }
        }
    }

    fun outerSetAdapater(markingUpdates: List<MarkingUpdate>) {
        requireActivity().runOnUiThread(Runnable {

            recyclerView = binding.markingHistoryRcl
            recyclerView!!.setHasFixedSize(true)
            recyclerView!!.layoutManager = LinearLayoutManager(requireActivity())

            markingHistoryAdapter = MarkingHistoryAdapter(requireActivity(),
                markingUpdates,
                object : MarkingHistoryAdapter.MarkingHistoryOnClickListener {
                    override fun onClick(view: View?, markingObject: MarkingUpdate) {
                        GlobalScope.launch {
                            val selectedChief = database.chiefDao()
                                .getChiefByLrmisNumber(markingObject.LRMISNumberOfChief!!)
                            val markingObj = database.lsoListDao()
                                .getLSOByChiefLRMISNumber(markingObject.LRMISNumberIdu!!)
                            val intent =
                                Intent(context, MarkingTransactionPreviewActivity::class.java)
                            intent.putExtra(Constants.Main.PASS_LSOUPDATE_OBJ, markingObject)
                            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, selectedChief)
                            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS_NUMBER, markingObject.LRMISNumberOfChief)
                            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS_NUMBER, markingObject.LRMISNumberIdu)
                            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, markingObj.categoryName)
                            intent.putExtra(Constants.Main.PASS_VISIBILITY, Constants.Main.CLOSE)
                            startActivity(intent)


                        }
                    }
                }
            )
            recyclerView!!.adapter = markingHistoryAdapter
        })
    }

}
