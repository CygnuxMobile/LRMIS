package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.MarkingUpdate

class MarkingHistoryAdapter(
    private val context: Activity,
    private val markingUpdate: List<MarkingUpdate>,
    private val markingOnClickListener: MarkingHistoryOnClickListener,
) : RecyclerView.Adapter<MarkingHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tv_owner_no = itemView.findViewById<TextView>(R.id.tv_owner_no)
        val tv_date = itemView.findViewById<TextView>(R.id.tv_date)
        val tv_total_marked_species = itemView.findViewById<TextView>(R.id.tv_total_marked_species)
        val tv_marked_species_names = itemView.findViewById<TextView>(R.id.tv_marked_species_names)
        val iv_upload = itemView.findViewById<ImageView>(R.id.iv_upload)
        var adapter: InnerLiveStockHistoryAdapter? = null

        fun bind(position: Int) {
            val LSOObject = markingUpdate[position]
            tv_owner_no.text = LSOObject.LRMISNumberIdu
            tv_date.text = Common_Fun.historyDateTimeFormat(LSOObject.LastMarkDate!!)
            val validRecords = LSOObject.MarkingTransactions.filter {
                (it.MaleMarkedCount ?: 0) > 0 || (it.FemaleMarkedCount ?: 0) > 0
            }
            tv_total_marked_species.text = validRecords.size.toString()

            val speciesNames = validRecords.mapNotNull { it.AnimalKind }.distinct()
            tv_marked_species_names.text = speciesNames.joinToString(", ")

            if (LSOObject.uploadStatus == Constants.Main.UPLOADED) {
                iv_upload.setImageResource(R.drawable.img_upload_sucess)
            } else {
                iv_upload.setImageResource(R.drawable.ic_upload_pending)
            }

            itemView.setOnClickListener {
                markingOnClickListener.onClick(itemView, LSOObject)
            }

        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.row_marking_transction_his, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return markingUpdate.size
    }

    interface MarkingHistoryOnClickListener {
        fun onClick(view: View?, position: MarkingUpdate)
    }

}
