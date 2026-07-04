package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary

class RegisteredStockInnerAdapter(
    private val context: Activity,
    private val liveStockSummaryList: List<LiveStockSummary>,
    private val registeredStockInnerOnClickListener: RegisteredStockInnerOnClickListener,
) : RecyclerView.Adapter<RegisteredStockInnerAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        var txt_stock_booklet_no = itemView.findViewById<TextView>(R.id.txt_stock_booklet_no)
        var txt_male_count = itemView.findViewById<TextView>(R.id.txt_male_count)
        var txt_female_count = itemView.findViewById<TextView>(R.id.txt_female_count)
        var txt_total_count = itemView.findViewById<TextView>(R.id.txt_total_count)
        var txt_date = itemView.findViewById<TextView>(R.id.txt_date)
        var txt_init_count = itemView.findViewById<TextView>(R.id.txt_init_count)

        fun bind(position: Int) {
            val lsoRecord = liveStockSummaryList[position]

            if (lsoRecord.initCount.toString() == "0") {
                txt_male_count.text = lsoRecord.maleCount.toString()
                txt_female_count.text = lsoRecord.femaleCount.toString()
                txt_total_count.text = lsoRecord.total.toString()
                txt_init_count.text = lsoRecord.total.toString()
            } else {
                txt_male_count.text = lsoRecord.maleCount.toString()
                txt_female_count.text = lsoRecord.femaleCount.toString()
                txt_total_count.text = lsoRecord.total.toString()
                txt_init_count.text = lsoRecord.initCount.toString()
            }


//            txt_stock_booklet_no.text = lsoRecord.stockBookletNumber
//            txt_male_count.text = lsoRecord.maleCount.toString()
//            txt_female_count.text = lsoRecord.femaleCount.toString()
//            txt_total_count.text = lsoRecord.total.toString()
//            txt_init_count.text = lsoRecord.initCount.toString()
            txt_date.text = Common_Fun.convertDateTimeToDate(lsoRecord.transactionDate!!)

            itemView.setOnClickListener {
                registeredStockInnerOnClickListener.onClick(itemView, lsoRecord)
            }

            setTextColorBasedOnValue(txt_male_count, lsoRecord.maleCount!!)
            setTextColorBasedOnValue(txt_female_count, lsoRecord.femaleCount!!)

            if (liveStockSummaryList.size - 1 == position) {
                txt_total_count.setTextColor(Color.BLACK)
                txt_total_count.setTypeface(null, Typeface.BOLD)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_inner_register_livestock, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return liveStockSummaryList.size
    }

    private fun setTextColorBasedOnValue(textView: TextView, value: Int) {
        if (value < 0) {
            textView.setTextColor(Color.RED)
        }
    }

    interface RegisteredStockInnerOnClickListener {
        fun onClick(view: View?, lsoObject: LiveStockSummary)
    }

}
