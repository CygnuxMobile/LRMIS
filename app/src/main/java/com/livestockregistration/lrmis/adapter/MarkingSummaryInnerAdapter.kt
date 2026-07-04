package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.Api_model.MarkingSummary
import java.lang.Exception

class MarkingSummaryInnerAdapter(
    private val context: Activity,
    private val markingSummaryList: List<MarkingSummary>,
    private val markingSummaryInnerOnClickListener: MarkingSummaryInnerOnClickListener,
) : RecyclerView.Adapter<MarkingSummaryInnerAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var tv_male_marked_count = itemView.findViewById<TextView>(R.id.tv_male_marked_count)
        var tv_total_species = itemView.findViewById<TextView>(R.id.tv_total_species)
        var tv_female_marked_count = itemView.findViewById<TextView>(R.id.tv_female_marked_count)
        var txt_date = itemView.findViewById<TextView>(R.id.txt_date)
        var txt_marked_by = itemView.findViewById<TextView>(R.id.txt_marked_by)

        fun bind(position: Int) {
            val lsoRecord = markingSummaryList[position]

            tv_male_marked_count.text = lsoRecord.maleMarkedCount.toString()
            tv_female_marked_count.text = lsoRecord.femaleMarkedCount.toString()
            tv_total_species.text = getTwoValueAddition(lsoRecord.maleCount.toString(),lsoRecord.femaleCount.toString())

            try {
            txt_date.text = Common_Fun.convertDateTimeToDate(lsoRecord.markingDate!!)
            txt_marked_by.text = lsoRecord.markedBy!!
            } catch (e: Exception){

            }

            txt_marked_by.isSelected = true

            itemView.setOnClickListener {
                markingSummaryInnerOnClickListener.onClick(itemView, lsoRecord)
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_inner_marking_summary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return markingSummaryList.size
    }

    fun getTwoValueAddition(string1: String, string2: String): String {
        try {
            val value1 = string1.toLong()
            val value2 = string2.toLong()
            var finalTotal: Long?

            finalTotal = value1 + value2

            return finalTotal.toString()
        } catch (e: NumberFormatException) {
            return "0"
        }
    }
    interface MarkingSummaryInnerOnClickListener {
        fun onClick(view: View?, lsoObject: MarkingSummary)
    }

}
