package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.Api_model.MarkingSummary

class MarkingSummaryOuterAdapter(
    private val context: Activity,
    private val speciesWiseLSSummary: HashMap<String, List<MarkingSummary>>,
    private val speciesList: ArrayList<String>,
    private val markingSummaryOuterOnClickListener: MarkingSummaryOuterOnClickListener,
) : RecyclerView.Adapter<MarkingSummaryOuterAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txt_marking_species = itemView.findViewById<TextView>(R.id.txt_livestock_species)
        val register_sub_recycler = itemView.findViewById<RecyclerView>(R.id.register_sub_recycler)
        var adapter: MarkingSummaryInnerAdapter? = null

        fun bind(position: Int) {
            val chiefNumber = speciesList[position]
            txt_marking_species.text = chiefNumber

            val sortedMarkingSummaryList =
                speciesWiseLSSummary[speciesList[position]]!!.sortedBy { it.markingDate }

            register_sub_recycler!!.setHasFixedSize(true)
            register_sub_recycler!!.layoutManager = LinearLayoutManager(context)
            adapter = MarkingSummaryInnerAdapter(context,
                sortedMarkingSummaryList,
                object : MarkingSummaryInnerAdapter.MarkingSummaryInnerOnClickListener {
                    override fun onClick(view: View?, lsoObject: MarkingSummary) {

                    }
                })
            register_sub_recycler.adapter = adapter

            itemView.setOnClickListener {
                markingSummaryOuterOnClickListener.onClick(itemView, position)
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_outer_marking_summary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return speciesList.size
    }

    interface MarkingSummaryOuterOnClickListener {
        fun onClick(view: View?, position: Int)
    }

}
