package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.databinding.ItemLivestockTransactionListBinding
import com.livestockregistration.lrmis.model.LivestockSpecies

class LSTransactionListAdapter(
    var activity: Activity,
    var animalWiseTransactionList: HashMap<String, List<LivestockSpecies>>,
    var animalList: ArrayList<String>,
    var onClickListener: livestockOnClickListener
) :
    RecyclerView.Adapter<LSTransactionListAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemLivestockTransactionListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pos: Int) {
            binding.txtSpeciesCount.text = animalWiseTransactionList[animalList[pos]]!!.size.toString()
            binding.txtSpeciesName.text = animalList[pos]
            binding.txtLivestockCount.text = animalWiseTransactionList[animalList[pos]]!!.count { it.isSelected == true }.toString()
            binding.txtMaleCount.text = animalWiseTransactionList[animalList[pos]]!!.count { it.gender.equals("Male", ignoreCase = true) }.toString()
            binding.txtFemaleCount.text = animalWiseTransactionList[animalList[pos]]!!.count { it.gender.equals("Female", ignoreCase = true) }.toString()

            binding.ivNext.setOnClickListener { view ->
                var view = view
                onClickListener.onClick(null.also { view = it }, position,animalWiseTransactionList[animalList[pos]]!!,animalList[pos] )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemLivestockTransactionListBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount() = animalList.size

    fun notifyDataSetChangedwithScanApprove(livestockHashmap: HashMap<String, List<LivestockSpecies>>) {
        animalWiseTransactionList = livestockHashmap
        notifyDataSetChanged()
    }

    interface livestockOnClickListener {
        fun onClick(view: View?, position: Int, getTransactions: List<LivestockSpecies>, livestockName: String)
    }

}
