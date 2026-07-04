package com.livestockregistration.lrmis.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.Api_model.Area
import java.util.Locale

class DistrictListAdapter(private val districtList: List<Area>) :
    RecyclerView.Adapter<DistrictListAdapter.DistrictViewHolder>() {
    private var filteredList: List<Area> = districtList

    inner class DistrictViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txt_district_name: TextView
        var txt_ward_name: TextView
        var iv_checked: ImageView
        var rl_district: RelativeLayout

        init {
            txt_district_name = itemView.findViewById<View>(R.id.txt_district_name) as TextView
            txt_ward_name = itemView.findViewById<View>(R.id.txt_ward_name) as TextView
            iv_checked = itemView.findViewById<View>(R.id.iv_checked) as ImageView
            rl_district = itemView.findViewById<View>(R.id.rl_district) as RelativeLayout
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DistrictViewHolder {
        val itemView =
            LayoutInflater.from(parent.context).inflate(R.layout.item_districtlist, parent, false)
        return DistrictViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: DistrictViewHolder, position: Int) {
        val districtItem = filteredList[position]
        holder.txt_district_name.text = districtItem.name
        holder.txt_ward_name.text = districtItem.wardName
        holder.rl_district.setOnClickListener(View.OnClickListener {
            districtItem.isChecked = districtItem.isChecked?.not() ?: true

            if (districtItem.isChecked == true) {
                holder.iv_checked.setImageResource(R.drawable.sele_check)
            } else {
                holder.iv_checked.setImageResource(R.drawable.unsele_check)
            }
        })

        if (districtItem.isChecked == true) {
            holder.iv_checked.setImageResource(R.drawable.sele_check)
        } else {
            holder.iv_checked.setImageResource(R.drawable.unsele_check)
        }
    }
    /**
     * Returns a Filter that performs filtering on a list of Area objects based on the provided constraint.
     *
     * @return A Filter object for performing filtering.
     */
    fun getFilter(): Filter {
        return object : Filter() {
            /**
             * Performs the filtering operation on the data set.
             *
             * @param constraint The filtering constraint.
             * @return FilterResults containing the filtered data.
             */
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val queryString = constraint.toString().toLowerCase(Locale.getDefault())
                val filterResults = FilterResults()
                val tempList: MutableList<Area> = ArrayList()

                for (lso in districtList) {
                    if (lso.name?.toLowerCase(Locale.getDefault())?.contains(queryString) == true) {
                        tempList.add(lso)
                    }
                }

                filterResults.values = tempList
                filterResults.count = tempList.size
                return filterResults
            }

            /**
             * Publishes the filtering results to the UI thread.
             *
             * @param constraint The filtering constraint.
             * @param results The FilterResults containing the filtered data.
             */
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                @Suppress("UNCHECKED_CAST")
                filteredList = results?.values as List<Area>
                notifyDataSetChanged()
            }
        }
    }


    override fun getItemCount(): Int {
        return filteredList.size
    }
}