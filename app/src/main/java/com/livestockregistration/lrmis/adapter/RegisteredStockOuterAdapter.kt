package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.R
import com.livestockregistration.lrmis.model.Api_model.LiveStockSummary

class RegisteredStockOuterAdapter(
    private val context: Activity,
    private val speciesWiseLSSummary: HashMap<String, List<LiveStockSummary>>,
    private val speciesList: ArrayList<String>,
    private val registeredStockOuterOnClickListener: RegisteredStockOuterOnClickListener,
) : RecyclerView.Adapter<RegisteredStockOuterAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var txt_livestock_species = itemView.findViewById<TextView>(R.id.txt_livestock_species)
        val register_sub_recycler = itemView.findViewById<RecyclerView>(R.id.register_sub_recycler)
        var adapter: RegisteredStockInnerAdapter? = null

        fun bind(position: Int) {
            val chiefNumber = speciesList[position]
            txt_livestock_species.text = chiefNumber

            val sortedRegisteredList =
                speciesWiseLSSummary[speciesList[position]]!!.sortedBy { it.transactionDate }

            register_sub_recycler!!.setHasFixedSize(true)
            register_sub_recycler!!.layoutManager = LinearLayoutManager(context)
            adapter = RegisteredStockInnerAdapter(context,
                sortedRegisteredList,
                object : RegisteredStockInnerAdapter.RegisteredStockInnerOnClickListener {
                    override fun onClick(view: View?, lsoObject: LiveStockSummary) {

                    }
                })
            register_sub_recycler!!.adapter = adapter

            itemView.setOnClickListener {
                registeredStockOuterOnClickListener.onClick(itemView, position)
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_outer_register_livestock, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return speciesList.size
    }

    interface RegisteredStockOuterOnClickListener {
        fun onClick(view: View?, position: Int)
    }

}
