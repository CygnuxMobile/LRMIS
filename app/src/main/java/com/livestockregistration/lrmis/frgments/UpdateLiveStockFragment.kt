package com.livestockregistration.lrmis.frgments

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.Common.NonScrollableLinearLayoutManager
import com.livestockregistration.lrmis.Room_DB.AppDatabase
import com.livestockregistration.lrmis.adapter.UpdateLSTransactionListAdapter
import com.livestockregistration.lrmis.databinding.FragmentUpdateLivestockDetailBinding
import com.livestockregistration.lrmis.model.Api_model.Color
import com.livestockregistration.lrmis.model.LivestockSpecies
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class UpdateLiveStockFragment(
    var lsSpeciesList: List<LivestockSpecies>,
    var livestockName: String,
) : Fragment() {

    interface OnFragmentInteractionListener {
        fun onCloseFragment(tempUpdatedList: List<LivestockSpecies>?, livestockName: String)
    }

    private var listener: OnFragmentInteractionListener? = null
    var updateAdapter: UpdateLSTransactionListAdapter? = null
    lateinit var binding: FragmentUpdateLivestockDetailBinding
    private var database: AppDatabase? = null
    private lateinit var checkBoxMale: CheckBox
    private lateinit var checkBoxFemale: CheckBox
    var filterColor: String? = ""
    private var filterGender: String? = ""
    var tempUpdatedList: List<LivestockSpecies>? = null
    var isAllChecked: Boolean = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentUpdateLivestockDetailBinding.inflate(inflater, container, false)
        val view = binding.root

        database = AppDatabase.getDatabase(requireActivity())
        binding.txtLivestockSpecies.text = lsSpeciesList[0].livestockspecies
        binding.txtLivestockCount.text = lsSpeciesList.count { it.markingStatus == true }.toString()
        binding.tvUnmarkedLivestock.text =
            lsSpeciesList.count { it.markingStatus == false }.toString()
        checkBoxFemale = binding.checkBoxFemale
        checkBoxMale = binding.checkBoxMale

        tempUpdatedList = lsSpeciesList.map { LivestockSpecies(it) }.toMutableList()
        Log.e("TAG", "onCreateView: AAA " + Gson().toJson(tempUpdatedList))

        if (lsSpeciesList.count { it.markingStatus == true } == 0) {
            binding.btnSave.visibility = View.GONE
        }

        binding.btnSave.setOnClickListener(View.OnClickListener {
          /*  if (lsSpeciesList.any { it.isSelected == true && it.isColorValid == false }) {
                Common_Fun.snackBar(binding.root, "Please Enter Valid Color")
            } else*/
            val selectedSpeciesCount = lsSpeciesList.count { it.isSelected == true }
            if (selectedSpeciesCount != 0) {
                val selectedSpeciesList = lsSpeciesList.filter { it.isSelected == true }
                if (lsSpeciesList.any { it.isSelected == true && it.babeisiNo.isNullOrBlank() }) {
                    Common_Fun.snackBar(binding.root, "Selected Livestock BabeisiNo Blank")
                } else if (lsSpeciesList.any { it.isSelected == true && it.color.isNullOrBlank() }) {
                    Common_Fun.snackBar(binding.root, "Selected Livestock color not selected")
                } else if (lsSpeciesList.any { it.isSelected == true && it.ageDd == "0" && it.ageMm == "0" && it.ageYy == "0"}) {
                    Common_Fun.snackBar(binding.root, "Please enter selected Livestock Age")
                } else {
                    Log.e("TAG", "onCreateView: AAA tempUpdatedList" + Gson().toJson(tempUpdatedList))
                    Log.e("TAG", "onCreateView: AAA lsSpeciesList" + Gson().toJson(lsSpeciesList))
                    listener?.onCloseFragment(lsSpeciesList, livestockName)
                    hideKeyboard()
                }
            }

        })
        binding.btnCancel.setOnClickListener(View.OnClickListener {
            Log.e("TAG", "AAA CANCEL tempUpdatedList" + Gson().toJson(tempUpdatedList))
            hideKeyboard()
            listener?.onCloseFragment(tempUpdatedList, livestockName)
        })

        binding.ivCheckedAll.setOnClickListener(View.OnClickListener {
            if (isAllChecked) {
                updateAdapter!!.toggleSelectAll()
                isAllChecked = false
            } else {
                updateAdapter!!.toggleSelectAll()
                isAllChecked = true
            }
        })

        var colorIdBindModel: List<Color>? = null
        GlobalScope.launch {
            colorIdBindModel = database!!.colorDao().getAllColors()
//            val noneColor = Color(
//                DBId = 0,
//                id = 0,
//                name = "None",
//                hashCode = ""
//            )
//            colorIdBindModel?.let { currentColors ->
//                colorIdBindModel = arrayOf(noneColor, *currentColors)
//            }

            requireActivity().runOnUiThread {
                Log.e("TAG", "onCreateView: colorIdBindModel" + colorIdBindModel.toString())
                Log.e("TAG", "onCreateView: colorIdBindModel 111" + Gson().toJson(colorIdBindModel))
//                updateColorSpinnerAdapter(colorIdBindModel!!)
//                binding.updateListRecycler.setHasFixedSize(true)
//                binding.updateListRecycler.layoutManager = LinearLayoutManager(context)

                val layoutManager = NonScrollableLinearLayoutManager(requireContext())
                binding.updateListRecycler.layoutManager = layoutManager
                layoutManager.setScrollEnabled(false)
                val filterLsSpeciesList = lsSpeciesList.filter { it.markingStatus == true }
                updateAdapter =
                    UpdateLSTransactionListAdapter(filterLsSpeciesList, colorIdBindModel!!,
                        context,
                        this@UpdateLiveStockFragment,

                        object : UpdateLSTransactionListAdapter.OnItemClickListener {
                            override fun onItemClick(updatedList: List<LivestockSpecies>) {
//                            resetFilter()
//                                tempUpdatedList = updatedList
                            }
                        })
                binding.updateListRecycler.adapter = updateAdapter
                binding.tvLoading.visibility = View.GONE
            }
        }





        checkBoxMale.setOnCheckedChangeListener { _, isChecked ->
            resetFilter()
//            if (isChecked) {
            filterGender = filterString()
//                checkBoxFemale.isChecked = false
            updateAdapter?.filterLivestockByGender(filterGender!!)
//            } else {
//                filterGender = ""
//                updateAdapter?.filterLivestockByGender(filterGender!!)
//            }
        }

        checkBoxFemale.setOnCheckedChangeListener { _, isChecked ->
            resetFilter()
//            if (isChecked) {
            filterGender = filterString()
//                checkBoxMale.isChecked = false
            updateAdapter?.filterLivestockByGender(filterGender!!)
//            } else {
//                filterGender = ""
//                updateAdapter?.filterLivestockByGender(filterGender!!)
//            }
        }


        /*     val customAdapter = ArrayAdapter(requireActivity(), colorIdBindModel)
             binding.colorSpinner.adapter = customAdapter

             binding.colorSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                 override fun onItemSelected(
                     parent: AdapterView<*>?,
                     view: View?,
                     position: Int,
                     id: Long,
                 ) {
                     val selectedItem = colorIdBindModel[position]
                     resetFilter()
                     if (position == 0) {
                         filterColor = ""
                         resetFilter()
                     } else {
                         filterColor = selectedItem.name
     //                    updateAdapter!!.filterLivestockByColor(filterColor!!)
                         updateAdapter?.filterLivestockByColor(filterColor!!)
                     }
                     Log.e("TAG", "onItemSelected: Color ====> $selectedItem")

                 }

                 override fun onNothingSelected(parent: AdapterView<*>?) {
                     resetFilter()
                 }
             }*/
        resetFilter()
        return view
    }

    private fun filterString(): String {
        if (checkBoxFemale.isChecked && checkBoxMale.isChecked) {
            return ""
        } else if (!checkBoxFemale.isChecked && !checkBoxMale.isChecked) {
            return ""
        } else if (checkBoxFemale.isChecked) {
            return "Female"
        } else if (checkBoxMale.isChecked) {
            return "Male"
        } else {
            return ""
        }
    }

//    private fun updateColorSpinnerAdapter(colorIdBindModel: Array<Color>) {
//        if (!isAdded) return
//
//        colorIdBindModel?.let { colors ->
//            val adapter = ArrayAdapter(
//                requireActivity(), android.R.layout.simple_spinner_item,
//                colors.map { it.name!! }
//            )
//
//            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//            binding.colorSpinner.adapter = adapter
//
//            binding.colorSpinner.onItemSelectedListener =
//                object : AdapterView.OnItemSelectedListener {
//                    override fun onItemSelected(
//                        parent: AdapterView<*>,
//                        view: View?,
//                        position: Int,
//                        id: Long,
//                    ) {
//                        val selectedItem = colorIdBindModel[position]
//                        resetFilter()
//                        if (position == 0) {
//                            filterColor = ""
//                            resetFilter()
//                        } else {
//                            filterColor = selectedItem.hashCode
//                            //                    updateAdapter!!.filterLivestockByColor(filterColor!!)
////                            updateAdapter?.filterLivestockByColor(filterColor!!)
//                        }
//                        Log.e("TAG", "onItemSelected: Color ====> $selectedItem")
//
//                    }
//
//                    override fun onNothingSelected(parent: AdapterView<*>) {
//                        resetFilter()
//                    }
//                }
//        }
//    }


    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnFragmentInteractionListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }


    fun resetFilter() {
        updateAdapter?.resetFilter()
    }

    fun updateCount(selectedCount: Int) {
        Log.e("TAG", "toggleSelectAll updateCount: " + selectedCount)
        binding.txtLivestockSelectedCount.text = selectedCount.toString()
    }


}
