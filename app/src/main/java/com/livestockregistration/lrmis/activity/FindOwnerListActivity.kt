package com.livestockregistration.lrmis.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.Service.MyBaseActivity
import com.livestockregistration.lrmis.adapter.FindOwnerLSOListAdapter
import com.livestockregistration.lrmis.databinding.ActivityFindOwnerNewAddFindOwnerBinding
import com.livestockregistration.lrmis.model.Api_model.LSO
import com.livestockregistration.lrmis.model.NameIdBindModel
import java.io.Serializable

class FindOwnerListActivity : MyBaseActivity() {
    private lateinit var binding: ActivityFindOwnerNewAddFindOwnerBinding
    var chiefLRMISNo: String? = null
    var ownerLRMISNo: String? = null
    var selectedAreaID: Int? = null
    var selectCategory: NameIdBindModel? = null
    private var lsoList: List<LSO>? = null
    var adapter: FindOwnerLSOListAdapter? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFindOwnerNewAddFindOwnerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar!!.hide()
        findViewById()

    }

    private fun findViewById() {
        lsoList = FindNewOwnerActivity.lsoListResponse
        chiefLRMISNo = intent.getStringExtra(Constants.Main.PASS_CHIEF_LRMIS)
        ownerLRMISNo = intent.getStringExtra(Constants.Main.PASS_OWNER_LRMIS)
        selectedAreaID = intent.getIntExtra(Constants.Main.PASS_AREA_ID, 0)
        selectCategory =
            intent.getSerializableExtra(Constants.Main.PASS_SELECT_CATEGORY) as NameIdBindModel?

        Log.e("TAG", "findViewById: firstOwnerSelectCategory == 2 " + selectCategory.toString())
        binding.IdToolbar.txtTitle.setText(R.string.livestock_transaction)
        binding.IdToolbar.txtSubTitle.setText(R.string.lbl_new_owner_list)
        binding.IdToolbar.imgBack.setOnClickListener(View.OnClickListener { super@FindOwnerListActivity.onBackPressed() })

        setrecyclerView()

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter!!.getFilter().filter(newText)
                return true
            }
        })

//        binding.btnFindNewOwner.setOnClickListener(View.OnClickListener {
//            val intent = Intent(this, AddNewOwnerActivity::class.java)
//            intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
//            intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
//            intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
//            intent.putExtra(Constants.Main.PASS_AREA_ID, selectedAreaID)
//            startActivity(intent)
//        })
    }

    private fun setrecyclerView() {
        binding.newOwnerRecycler.setHasFixedSize(true)
        binding.newOwnerRecycler.layoutManager = LinearLayoutManager(this)
        if (lsoList != null) {
            adapter = FindOwnerLSOListAdapter(lsoList!!,
                object : FindOwnerLSOListAdapter.FindOwnerOnClickListener {
                    override fun onClick(view: View?, position: Int, lsoObject: LSO) {
                        val intent =
                            Intent(
                                this@FindOwnerListActivity,
                                AnimalTransactionActivity::class.java
                            )
                        intent.putExtra(
                            Constants.Main.PASS_LSO_RESPONSE,
                            lsoObject as Serializable
                        )
                        intent.putExtra(Constants.Main.PASS_CHIEF_LRMIS, chiefLRMISNo)
                        intent.putExtra(Constants.Main.PASS_OWNER_LRMIS, ownerLRMISNo)
                        intent.putExtra(Constants.Main.PASS_SELECT_CATEGORY, selectCategory)
                        intent.putExtra(Constants.Main.PASS_AREA_ID, selectedAreaID)
                        intent.putExtra(Constants.Main.PASS_USER_STATUS, false)
                        startActivity(intent)
                    }
                })
            binding.newOwnerRecycler!!.adapter = adapter
        }
    }
}