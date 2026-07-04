package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Common_Fun.Companion.hideKeyboard
import com.livestockregistration.lrmis.databinding.ItemMarkingTransactionBinding
import com.livestockregistration.lrmis.model.MarkingTransactions

class MarkingTransactionAdapter(
    val data: MutableList<MarkingTransactions>,
    val activity: Activity,
    private val onItemClickListener: OnItemClickListener,
) : RecyclerView.Adapter<MarkingTransactionAdapter.ViewHolder>() {
    var maleMark: String = ""
    var femaleMark: String = ""

    interface OnItemClickListener {
        fun onItemClick(updatedList: List<MarkingTransactions>)
    }

    inner class ViewHolder(val binding: ItemMarkingTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemMarkingTransactionBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentItem = data[getRealPos(position, data)]

        val unMarkedFemale = getSubtraction(
            currentItem.oldFemaleCount.toString(),
            currentItem.oldFemaleMarkedCount.toString()
        )
        val unMarkedMale = getSubtraction(
            currentItem.oldMaleCount.toString(),
            currentItem.oldMaleMarkedCount.toString()
        )

        Log.e("TAG", "onBindViewHolder:getRealPos ==>" + currentItem)
        holder.binding.txtSpeciesName.text = currentItem.AnimalKind
        holder.binding.tvTotalSpeciesCount.text =
            getAddition(currentItem.oldMaleCount.toString(), currentItem.oldFemaleCount.toString())
        holder.binding.tvMaleCount.text = unMarkedMale
        holder.binding.tvFemaleCount.text = unMarkedFemale

        if (unMarkedMale.toInt() == 0 && unMarkedFemale.toInt() == 0) {
            holder.binding.txtAllMarked.visibility = View.VISIBLE
            holder.binding.llGenderMarking.visibility = View.GONE
            holder.binding.etDescription.visibility = View.GONE
        }

        holder.binding.etMarkingMale.removeTextChangedListener(holder.binding.etMarkingMale.tag as? TextWatcher)
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
//                if (s.toString().isEmpty() || s.toString() == "0" || s.toString() == "") {
                    val parsedInt = s.toString().toIntOrNull()
                    if (parsedInt != null) {
                        currentItem.MaleMarkedCount = s.toString().toInt()
                    } else {
                        currentItem.MaleMarkedCount = 0
                    }
//                    maleMark = currentItem.MaleMarkedCount.toString()
                    holder.binding.etDescription.visibility = View.GONE
//                    return
//                }
//                currentItem.MaleMarkedCount = s.toString().toInt()
                maleMark = currentItem.MaleMarkedCount.toString()
                femaleMark = currentItem.FemaleMarkedCount.toString()
                if (currentItem.MaleMarkedCount.toString().toLong() > unMarkedMale.toLong()) {
                    activity.hideKeyboard(activity)
                    holder.binding.etMarkingMale.text.clear()
                    currentItem.MaleMarkedCount = 0
                    Common_Fun.snackBar(
                        holder.binding.root,
                        "Please enter Valid ${currentItem.AnimalKind} Count"
                    )
                    currentItem.Reason = ""
                    holder.binding.etDescription.visibility = View.GONE
                }
                if (checkEquality(femaleMark, unMarkedFemale) && checkEquality(maleMark, unMarkedMale)) {
                    currentItem.Reason = ""
                    holder.binding.etDescription.visibility = View.GONE
                } else {
                    holder.binding.etDescription.visibility = View.VISIBLE
                }
                onItemClickListener.onItemClick(data)
            }
        }

        holder.binding.etMarkingMale.addTextChangedListener(textWatcher)
        holder.binding.etMarkingMale.tag = textWatcher



        holder.binding.etMarkingFemale.removeTextChangedListener(holder.binding.etMarkingFemale.tag as? TextWatcher)
        val textWatcherFemale = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
//                if (s.toString().isEmpty() || s.toString() == "0" || s.toString() == "") {
                    val parsedInt = s.toString().toIntOrNull()
                    if (parsedInt != null) {
                        currentItem.FemaleMarkedCount = s.toString().toInt()
                    } else {
                        currentItem.FemaleMarkedCount = 0
                    }
//                    femaleMark = currentItem.FemaleMarkedCount.toString()
                    holder.binding.etDescription.visibility = View.GONE
//                    return
//                }
                femaleMark = currentItem.FemaleMarkedCount.toString()
                maleMark = currentItem.MaleMarkedCount.toString()
                if (currentItem.FemaleMarkedCount.toString().toLong() > unMarkedFemale.toLong()) {
                    activity.hideKeyboard(activity)
                    holder.binding.etMarkingFemale.text.clear()
                    currentItem.FemaleMarkedCount = 0
                    Common_Fun.snackBar(
                        holder.binding.root,
                        "Please enter Valid ${currentItem.AnimalKind} Count"
                    )
                    currentItem.Reason = ""
                    holder.binding.etDescription.visibility = View.GONE
                }
                if (checkEquality(femaleMark, unMarkedFemale) && checkEquality(maleMark, unMarkedMale)) {
                    currentItem.Reason = ""
                    holder.binding.etDescription.visibility = View.GONE
                } else {
                    holder.binding.etDescription.visibility = View.VISIBLE
                }
                onItemClickListener.onItemClick(data)
            }
        }

        holder.binding.etMarkingFemale.addTextChangedListener(textWatcherFemale)
        holder.binding.etMarkingFemale.tag = textWatcherFemale




        holder.binding.etDescription.removeTextChangedListener(holder.binding.etDescription.tag as? TextWatcher)
        val textWatcherDescription = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s.toString().isEmpty() && s.toString() == null) {
                    return
                }
                currentItem.Reason = s.toString()
                onItemClickListener.onItemClick(data)
            }
        }

        holder.binding.etDescription.addTextChangedListener(textWatcherDescription)
        holder.binding.etDescription.tag = textWatcherDescription

        onItemClickListener.onItemClick(data)
    }

    override fun getItemCount() = data.size

    private fun getRealPos(pos: Int, arrayListTemp: MutableList<MarkingTransactions>): Int {
        return arrayListTemp.indexOf(data[pos])
    }

    fun checkEquality(maleMark: String, unMarkedMale: String): Boolean {
        val mark = if (maleMark == "" || maleMark == null) "0" else maleMark
        return mark == unMarkedMale
    }

    private fun getAddition(string1: String, string2: String): String {
        return try {
            val value1 = string1.toLong()
            val value2 = string2.toLong()
            var finalTotal: Long?

            finalTotal = value1 + value2

            finalTotal.toString()
        } catch (e: NumberFormatException) {
            "Invalid input"
        }
    }

    private fun getSubtraction(string1: String, string2: String): String {
        return try {
            val value1 = string1.toLong()
            val value2 = string2.toLong()
            var finalTotal: Long?

            finalTotal = value1 - value2
            if (finalTotal < 0) {
                finalTotal = 0
            }
            finalTotal.toString()
        } catch (e: NumberFormatException) {
            "Invalid input"
        }
    }
}
