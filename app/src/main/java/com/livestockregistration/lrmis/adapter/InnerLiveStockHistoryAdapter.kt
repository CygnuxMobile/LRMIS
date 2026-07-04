package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.Common.Common_Fun
import com.livestockregistration.lrmis.Common.Constants
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.LSOUpdate

class InnerLiveStockHistoryAdapter(
    private val context: Activity,
    private val lsoUpdateList: List<LSOUpdate>,
    private val livestockOnClickListener: LivestockOnClickListener,
) : RecyclerView.Adapter<InnerLiveStockHistoryAdapter.ViewHolder>() {
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txt_chief_id = itemView.findViewById<TextView>(R.id.txt_chief_id)
        var txt_owner_id = itemView.findViewById<TextView>(R.id.txt_owner_id)
        var txt_date = itemView.findViewById<TextView>(R.id.txt_date)
        var txt_animal_name = itemView.findViewById<TextView>(R.id.txt_animal_name)
        var txt_page_number = itemView.findViewById<TextView>(R.id.txt_page_number)
        var txt_decrease_animal_number =
            itemView.findViewById<TextView>(R.id.txt_decrease_animal_number)
        var txt_increase_animal_number =
            itemView.findViewById<TextView>(R.id.txt_increase_animal_number)
        var iv_profile_verify = itemView.findViewById<ImageView>(R.id.iv_profile_verify)
        var iv_upload = itemView.findViewById<ImageView>(R.id.iv_upload)

        fun bind(position: Int) {
            val lsoRecord = lsoUpdateList[position]
            txt_owner_id.text = lsoRecord.LRMISNumberofLOS
            txt_chief_id.text = lsoRecord.LRMISNumberofChief
            txt_page_number.text = lsoRecord.PageNo
            txt_animal_name.text = lsoRecord.LSUpdate.size.toString() + " livestock species"
            txt_date.text = Common_Fun.historyDateTimeFormat(lsoRecord.LastUpdateDate!!)
            txt_decrease_animal_number.text = lsoRecord.getTotalDecrease().toString()
            txt_increase_animal_number.text = lsoRecord.getTotalIncrease().toString()

            Log.e("TAG", "bind: mainRecord.uploadStatus" + lsoRecord.uploadStatus)

            if (lsoRecord.isChiefVerified == true && lsoRecord.uploadStatus == Constants.Main.UPLOADED) {
                iv_upload.setImageResource(R.drawable.img_upload_sucess)
                iv_profile_verify.visibility = View.GONE
            } else if (lsoRecord.isChiefVerified == true && lsoRecord.uploadStatus == Constants.Main.PENDING) {
                iv_upload.setImageResource(R.drawable.ic_upload_pending)
                iv_profile_verify.setImageResource(R.drawable.img_verified)
            } else if (lsoRecord.isChiefVerified == false && lsoRecord.uploadStatus == Constants.Main.PENDING) {
                iv_upload.setImageResource(R.drawable.ic_upload_pending)
                iv_profile_verify.setImageResource(R.drawable.img_not_verified)
            } else {
                iv_upload.setImageResource(R.drawable.ic_upload_pending)
                iv_profile_verify.setImageResource(R.drawable.img_not_verified)
            }

            itemView.setOnClickListener {
                livestockOnClickListener.onClick(itemView, lsoRecord)
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.row_list_livestock, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return lsoUpdateList.size
    }

    fun notifyDataSetChangedwithScanApprove() {
        for (lsolist in lsoUpdateList) {
            lsolist.isChiefVerified = true
        }
        notifyDataSetChanged()
    }

    interface LivestockOnClickListener {
        fun onClick(view: View?, lsoObject: LSOUpdate)
    }

}
