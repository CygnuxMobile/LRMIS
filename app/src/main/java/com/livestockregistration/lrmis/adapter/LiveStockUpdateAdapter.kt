package com.livestockregistration.lrmis.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.activity.LiveStockUpdatePreviewActivity
import com.livestockregistration.lrmis.databinding.ItemLiveStockUpdateBinding
import com.livestockregistration.lrmis.model.LSOUpdateAnimalCount

class LiveStockUpdateAdapter(
    private val data: List<LSOUpdateAnimalCount>,
    val activity: LiveStockUpdatePreviewActivity
) :
    RecyclerView.Adapter<LiveStockUpdateAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemLiveStockUpdateBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(model: LSOUpdateAnimalCount) {
            binding.txtAnimalName.text = model.AnimalKind
            binding.txtIncreaseMale.text = model.MaleCount.toString()
            binding.txtDecreaseFemale.text = model.FemaleCount.toString()
            binding.txtMaleInitCount.text = getInitValue(model.MaleCount.toString(),model.IncMale.toString(),model.DecMale.toString())
            binding.txtFemaleInitCount.text = getInitValue(model.FemaleCount.toString(),model.IncFemale.toString(),model.DecFemale.toString())
            binding.txtTotalAnimal.text =
                getTwoValueAddition(model.MaleCount.toString(), model.FemaleCount.toString())
            binding.tvMaleIncCount.text = model.IncMale.toString()
            binding.tvMaleDecCount.text = model.DecMale.toString()
            binding.tvFemaleIncCount.text = model.IncFemale.toString()
            binding.tvFemaleDecCount.text = model.DecFemale.toString()
//            if (model.IncMale ?: 0 > 0) {
//                binding.imgUpDownMale.setImageDrawable(activity.resources.getDrawable(R.drawable.img_sortup_arrow))
//            } else if (model.DecMale ?: 0 > 0) {
//                binding.imgUpDownMale.setImageDrawable(activity.resources.getDrawable(R.drawable.img_sortdown_arrow))
//            } else {
//                binding.imgUpDownMale.visibility = View.INVISIBLE
//            }
//
//            if (model.IncFemale ?: 0 > 0) {
//                binding.imgUpDownFemale.setImageDrawable(activity.resources.getDrawable(R.drawable.img_sortup_arrow))
//            } else if (model.DecFemale ?: 0 > 0) {
//                binding.imgUpDownFemale.setImageDrawable(activity.resources.getDrawable(R.drawable.img_sortdown_arrow))
//            } else {
//                binding.imgUpDownFemale.visibility = View.INVISIBLE
//            }
//            val maleSubObj = getTwoValueSub(model.IncMale.toString() , model.DecMale.toString())
//            val femaleSubObj = getTwoValueSub(model.IncFemale.toString() , model.DecFemale.toString())
//            setTextColorBasedOnValue(binding.tvMaleCount, binding.tvMaleSign, maleSubObj.toInt())
//            setTextColorBasedOnValue(
//                binding.tvFemaleCount,
//                binding.tvFemaleSign,
//                femaleSubObj.toInt()
//            )
//            setUpDownArrowBasedOnValue(binding.imgUpDownMale , maleSubObj.toInt())
//            setUpDownArrowBasedOnValue(binding.imgUpDownFemale , femaleSubObj.toInt())
//            binding.tvMaleCount.text = maleSubObj
//            binding.tvFemaleCount.text = femaleSubObj
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemLiveStockUpdateBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = data[position]
        holder.bind(model)
    }

    override fun getItemCount() = data.size

    /**
     * Adds two numeric values represented as strings and returns the result as a string.
     *
     * This function attempts to convert the input strings to long values, performs the addition,
     * and returns the result as a string. If any input cannot be converted to a long, it returns
     * "Invalid input".
     *
     * @param string1 The first numeric value as a string.
     * @param string2 The second numeric value as a string.
     * @return The sum of the two numeric values as a string, or "Invalid input" if conversion fails.
     */
    fun getTwoValueAddition(string1: String, string2: String): String {
        try {
            val value1 = string1.toLong()
            val value2 = string2.toLong()
            var finalTotal: Long?

            finalTotal = value1 + value2

            return finalTotal.toString()
        } catch (e: NumberFormatException) {
            return "Invalid input"
        }
    }
    fun getTwoValueSub(string1: String, string2: String): String {
        try {
            val value1 = string1.toLong()
            val value2 = string2.toLong()
            var finalTotal: Long?

            finalTotal = value1 - value2

            return finalTotal.toString()
        } catch (e: NumberFormatException) {
            return "0"
        }
    }
    fun getInitValue(total: String, incCount: String, decCount: String): String {
        try {
            val totalObj = total.toLong()
            val incCountObj = incCount.toLong()
            val decCountObj = decCount.toLong()
            var finalTotal: Long?

            finalTotal = totalObj + decCountObj - incCountObj

            return finalTotal.toString()
        } catch (e: NumberFormatException) {
            return "0"
        }
    }

    private fun setTextColorBasedOnValue(textView: TextView, tvSign: TextView, value: Int) {
        if (value < 0) {
            textView.setTextColor(Color.RED)
            tvSign.text = "-"
        } else {
            tvSign.text = "+"
        }
    }

    private fun setUpDownArrowBasedOnValue(imageView: ImageView, value: Int) {
        if (value > 0) {
            imageView.setImageDrawable(activity.resources.getDrawable(R.drawable.img_sortup_arrow))
        } else if (value < 0){
            imageView.setImageDrawable(activity.resources.getDrawable(R.drawable.img_sortdown_arrow))
        } else {
            imageView.visibility = View.INVISIBLE
        }

    }
}
