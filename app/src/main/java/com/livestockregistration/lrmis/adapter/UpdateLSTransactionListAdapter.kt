package com.livestockregistration.lrmis.adapter

import android.app.AlertDialog
import android.content.Context
import android.os.Build
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.frgments.UpdateLiveStockFragment
import com.livestockregistration.lrmis.model.Api_model.Color
import com.livestockregistration.lrmis.model.LivestockSpecies

class UpdateLSTransactionListAdapter(
    private var livestockSpeciesList: List<LivestockSpecies>,
    var colorIdBindModel: List<Color>,
    var context: Context?,
    var fragment: UpdateLiveStockFragment,
    private val onItemClickListener: OnItemClickListener,
) :
    RecyclerView.Adapter<UpdateLSTransactionListAdapter.LivestockSpeciesViewHolder>() {

    var livestockObj = livestockSpeciesList
//    var selectedCount = 0

    interface OnItemClickListener {
        fun onItemClick(updatedList: List<LivestockSpecies>)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivestockSpeciesViewHolder {
        val itemView =
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_update_livestock_list, parent, false)
        return LivestockSpeciesViewHolder(itemView)
    }

    fun findRecordByTimestamp(timestamp: Long): LivestockSpecies? {
        return livestockSpeciesList.find { it.timestamp == timestamp }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onBindViewHolder(holder: LivestockSpeciesViewHolder, position: Int) {
        holder.bind(livestockObj, position)
    }

    override fun getItemCount(): Int {
        return livestockObj.size
    }

    private var isTogglingSelection = false

    fun toggleSelectAll() {
        if (!isTogglingSelection) {
            isTogglingSelection = true
            for (livestock in livestockObj) {
                livestock.isSelected = !livestock.isSelected!!
            }
//            Log.e("TAG", "toggleSelectAll: selectedCount 1 : $selectedCount")
            Log.e("TAG", "toggleSelectAll: selectedCount 2 : ${livestockObj.size}")
//            selectedCount = if (selectedCount == 0) livestockObj.size else 0
//            Log.e("TAG", "toggleSelectAll: selectedCount 3 : $selectedCount")
            Log.e("TAG", "toggleSelectAll: selectedCount 4 : ${livestockObj.size}")
            notifyDataSetChanged()
            updateSelectedCount()
            isTogglingSelection = false
        }
    }

    fun getColorHashCode(colorName: String): String? {
        val lowerCaseColorName = colorName.toLowerCase()
        val color = colorIdBindModel.find { it.name?.toLowerCase() == lowerCaseColorName }
        return color?.hashCode
    }

    fun getColorName(colorHaseCode: String): String? {
        val colorName =
            colorIdBindModel.find { it.name?.toLowerCase() == colorHaseCode.toLowerCase() }
        if (colorName == null) {
            val colorCode =
                colorIdBindModel.find { it.hashCode?.toLowerCase() == colorHaseCode.toLowerCase() }
            return colorCode?.name
        }
        return colorName?.name
    }

    inner class LivestockSpeciesViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var txt_year: TextView
        var txt_month: TextView
        var txt_days: TextView
        var txt_count: TextView
        var txt_gender: TextView
        var txt_babeisi_no: EditText
        var ll_year: LinearLayout
        var ll_month: LinearLayout
        var ll_days: LinearLayout
        var color_auto_complete: AutoCompleteTextView
        var transferSelect: CheckBox

        init {
            txt_babeisi_no = itemView.findViewById<View>(R.id.txt_babeisi_no) as EditText
            txt_year = itemView.findViewById<View>(R.id.txt_year) as TextView
            txt_month = itemView.findViewById<View>(R.id.txt_month) as TextView
            txt_days = itemView.findViewById<View>(R.id.txt_days) as TextView
            txt_count = itemView.findViewById<View>(R.id.txt_count) as TextView
            txt_gender = itemView.findViewById<View>(R.id.txt_gender) as TextView
            ll_year = itemView.findViewById<View>(R.id.ll_year) as LinearLayout
            ll_month = itemView.findViewById<View>(R.id.ll_month) as LinearLayout
            ll_days = itemView.findViewById<View>(R.id.ll_days) as LinearLayout
            transferSelect = itemView.findViewById<View>(R.id.transferSelect) as CheckBox
            color_auto_complete =
                itemView.findViewById<View>(R.id.color_auto_complete) as AutoCompleteTextView
        }

        @RequiresApi(Build.VERSION_CODES.O)
        fun bind(data: List<LivestockSpecies>, position: Int) {
            val count = position + 1
            val positionItem = data[position]
            txt_count.text = count.toString()
            txt_babeisi_no.setText(positionItem.babeisiNo)
            color_auto_complete.setText(positionItem.color!!.trim())
//            if (positionItem.color!!.trim().isNotEmpty()) {
//                positionItem.isColorValid = true
//                val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
//                if (matchingRecord != null) {
//                    matchingRecord.isColorValid = true
//                }
//            } else {
//                positionItem.isColorValid = false
//                val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
//                if (matchingRecord != null) {
//                    matchingRecord.isColorValid = false
//                }
//            }

            txt_year.text = positionItem.ageYy
            txt_month.text = positionItem.ageMm
            txt_days.text = positionItem.ageDd

            val lsoLRMISNoAreaWise =
                colorIdBindModel.distinctBy { it.name.orEmpty() }
                    ?.map { it.name.orEmpty() }

            val adapter = ArrayAdapter(
                context!!,
                android.R.layout.simple_dropdown_item_1line,
                lsoLRMISNoAreaWise!!
            )
            color_auto_complete.setAdapter(
                adapter
            )
            color_auto_complete.setOnItemClickListener { parent, view, position, id ->
                context!!.hideKeyboard(color_auto_complete)
            }

            txt_babeisi_no.removeTextChangedListener(txt_babeisi_no.tag as? TextWatcher)
            if (!positionItem.babeisiNo.isNullOrBlank()) {
                txt_babeisi_no.isEnabled = false
            }
            val textWatcher = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    positionItem.babeisiNo = s.toString()
                    val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
                    if (matchingRecord != null) {
                        matchingRecord.babeisiNo = s.toString()
                    }
//                    onItemClickListener.onItemClick(livestockSpeciesList)
                }
            }

            txt_babeisi_no.addTextChangedListener(textWatcher)
            txt_babeisi_no.tag = textWatcher


//            et_color.removeTextChangedListener(et_color.tag as? TextWatcher)
            color_auto_complete.removeTextChangedListener(color_auto_complete.tag as? TextWatcher)
//            if (!positionItem.colorName.isNullOrBlank()){
//                et_color.isEnabled = false
//            }
            val colorTextWatcher = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    positionItem.color = s.toString()
                    val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
                    if (matchingRecord != null) {
                        matchingRecord.color = s.toString()
//                    val colorHashCode = getColorHashCode(s.toString())
//                    if (colorHashCode != null) {
//                        positionItem.color = colorHashCode
////                        positionItem.isColorValid = true
//                        val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
//                        if (matchingRecord != null) {
//                            matchingRecord.color = colorHashCode
////                            matchingRecord.isColorValid = true
//                        }
//                    } else {
//                        positionItem.isColorValid = false
//                        val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
//                        if (matchingRecord != null) {
//                            matchingRecord.isColorValid = false
//                        }
                    }
//                    onItemClickListener.onItemClick(livestockSpeciesList)
                }
            }

            color_auto_complete.addTextChangedListener(colorTextWatcher)
            color_auto_complete.tag = colorTextWatcher
//            et_color.addTextChangedListener(colorTextWatcher)
//            et_color.tag = colorTextWatcher


            transferSelect.isChecked = positionItem.isSelected!!
            txt_gender.text = positionItem.gender


            transferSelect.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
                    if (matchingRecord != null) {
                        matchingRecord.isSelected = true
                    }
                    positionItem.isSelected = true
//                    onItemClickListener.onItemClick(livestockSpeciesList)

//                    selectedCount++
                } else {
                    val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
                    if (matchingRecord != null) {
                        matchingRecord.isSelected = false
                    }
                    positionItem.isSelected = false
//                    onItemClickListener.onItemClick(livestockSpeciesList)
//                    if (selectedCount != 0) {
//                        selectedCount--
//                    }
                }
                updateSelectedCount()
            }

            ll_year.setOnClickListener(View.OnClickListener {
                showNumberPickerDialog(positionItem)
            })
            ll_month.setOnClickListener(View.OnClickListener {
                showNumberPickerDialog(positionItem)
            })
            ll_days.setOnClickListener(View.OnClickListener {
                showNumberPickerDialog(positionItem)
            })


//            colorIdBindModel?.let { colors ->
//                val colorToPreselect = positionItem.color
//                val positionToPreselect = colors.indexOfFirst {
//                    it.hashCode.equals(
//                        colorToPreselect,
//                        ignoreCase = true
//                    )
//                }
//                Log.e("TAG", "bind: positionToPreselect   "+colorToPreselect +"          "+ positionToPreselect)
//                val adapter = ArrayAdapter(
//                    context!!, android.R.layout.simple_spinner_item,
//                    colors.map { it.name!! }
//                )
//
//                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//                colorSpinner.adapter = adapter
//
//                if (positionToPreselect != -1) {
//                    colorSpinner.setSelection(positionToPreselect)
//                }
//                if (positionToPreselect == 1){
//                    colorSpinner.isEnabled = false
//                }
//                colorSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
//                    override fun onItemSelected(
//                        parent: AdapterView<*>,
//                        view: View?,
//                        position: Int,
//                        id: Long,
//                    ) {
//                        val selectedColor = colorIdBindModel!![position]
//                        positionItem.color = selectedColor.hashCode
//                        Log.e("TAG", "onItemSelected: selectedColor == > $selectedColor")
//                        val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
//                        if (matchingRecord != null) {
//                            matchingRecord.color = selectedColor.hashCode
//                        }
////                        onItemClickListener.onItemClick(livestockSpeciesList)
//                    }
//
//                    override fun onNothingSelected(parent: AdapterView<*>) {
//                        // Do nothing here
//                    }
//                }
//
//            }
        }

        @RequiresApi(Build.VERSION_CODES.O)
        private fun showNumberPickerDialog(positionItem: LivestockSpecies) {
            val dialogView =
                LayoutInflater.from(context).inflate(R.layout.dialog_age_picker, null)
            val year_number_picker: NumberPicker = dialogView.findViewById(R.id.year_number_picker)
            val month_number_picker: NumberPicker =
                dialogView.findViewById(R.id.month_number_picker)
            val day_number_picker: NumberPicker = dialogView.findViewById(R.id.day_number_picker)

            year_number_picker.minValue = 0
            year_number_picker.maxValue = 100
            year_number_picker.wrapSelectorWheel = true
            year_number_picker.value = txt_year.text.toString().toInt()

            month_number_picker.minValue = 0
            month_number_picker.maxValue = 12
            month_number_picker.wrapSelectorWheel = true
            month_number_picker.value = txt_month.text.toString().toInt()


            day_number_picker.minValue = 0
            day_number_picker.maxValue = 31
            day_number_picker.wrapSelectorWheel = true
            day_number_picker.value = txt_days.text.toString().toInt()


            val builder = AlertDialog.Builder(context)
            builder.setView(dialogView)
            builder.setTitle("Species Age")
            builder.setPositiveButton("OK", null)
           /* builder.setPositiveButton("OK") { dialog, _ ->
                if (((year_number_picker.value.toString().toIntOrNull() ?: 0) * 12 + (month_number_picker.value.toString().toIntOrNull() ?: 0) < 3))
                {
                    Toast.makeText(context, "Livestock age must be at least 3 months", Toast.LENGTH_SHORT).show()
//                    Common_Fun.snackBar(binding.root, "Livestock age must be at least 3 months")
                }
                txt_year.text = year_number_picker.value.toString()
                txt_month.text = month_number_picker.value.toString()
                txt_days.text = day_number_picker.value.toString()
                val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
                if (matchingRecord != null) {
                    matchingRecord.ageDd = day_number_picker.value.toString()
                    matchingRecord.ageMm = month_number_picker.value.toString()
                    matchingRecord.ageYy = year_number_picker.value.toString()
                }
                positionItem.ageDd = day_number_picker.value.toString()
                positionItem.ageMm = month_number_picker.value.toString()
                positionItem.ageYy = year_number_picker.value.toString()
//                onItemClickListener.onItemClick(livestockSpeciesList)
            }*/

            builder.setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }

            val dialog = builder.create()
            dialog.show()

            val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            okButton.setOnClickListener {
                val totalMonths = (year_number_picker.value * 12) + month_number_picker.value
                if (totalMonths < 3) {
                    Toast.makeText(context, "Livestock age must be at least 3 months", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                txt_year.text = year_number_picker.value.toString()
                txt_month.text = month_number_picker.value.toString()
                txt_days.text = day_number_picker.value.toString()
                val matchingRecord = findRecordByTimestamp(positionItem.timestamp!!)
                if (matchingRecord != null) {
                    matchingRecord.ageDd = day_number_picker.value.toString()
                    matchingRecord.ageMm = month_number_picker.value.toString()
                    matchingRecord.ageYy = year_number_picker.value.toString()
                }
                positionItem.ageDd = day_number_picker.value.toString()
                positionItem.ageMm = month_number_picker.value.toString()
                positionItem.ageYy = year_number_picker.value.toString()

                dialog.dismiss()
            }
        }
    }

    fun getUpdatedList(): List<LivestockSpecies> {
        return livestockObj
    }

    fun saveOnclick() {
        onItemClickListener.onItemClick(livestockSpeciesList)
    }

    /**
     * Filters the [livestockObj] list by color.
     *
     * @param color The color to filter by.
     */
//    fun filterLivestockByColor(color: String) {
//        livestockObj = livestockObj.filter {
//            it.color.equals(color, ignoreCase = true)
//        }
//        val filterGender = null
//        applyFilters(filterGender, color)
//    }

    /**
     * Filters the [livestockObj] list by gender.
     *
     * @param gender The gender to filter by.
     */
//    fun filterLivestockByGender(gender: String) {
//        var filterGender: String? = null
//        if (gender != "") {
//            filterGender = gender
//            livestockObj = livestockObj.filter {
//                it.gender.equals(gender, ignoreCase = true)
//            }
//        }
//        applyFilters(filterGender)
//    }

    /**
     * Resets the applied filters and updates the [livestockObj] list.
     */
    fun resetFilter() {
        livestockObj = livestockSpeciesList
        notifyDataSetChanged()
    }

    /**
     * Applies filters to the [livestockObj] list based on gender and color.
     *
     * @param filterGender The gender to filter by.
     * @param filterColor The color to filter by.
     */
    private fun applyFilters(filterGender: String?) {
        val filteredList = mutableListOf<LivestockSpecies>()

        // Apply gender filter
        if (filterGender != null) {
            filteredList.addAll(livestockObj.filter {
                it.gender.equals(
                    filterGender,
                    ignoreCase = true
                )
            })
        } else {
            filteredList.addAll(livestockObj)
        }

        // Apply color filter
//        if (filterColor != null) {
//            filteredList.retainAll { it.color.equals(filterColor, ignoreCase = true) }
//        }

        livestockObj = filteredList
        notifyDataSetChanged()
    }

    fun filterLivestockByGender(gender: String) {
        val filteredList = if (gender.isEmpty()) {
            livestockSpeciesList
        } else {
            livestockSpeciesList.filter { it.gender.equals(gender, ignoreCase = true) }
        }

        livestockObj = filteredList
        notifyDataSetChanged()
    }

    private fun updateSelectedCount() {
        // Notify your activity or fragment to update the count in the TextView
        val updatedCount = livestockSpeciesList.count { it.isSelected == true }
        fragment.updateCount(updatedCount)
    }

}
