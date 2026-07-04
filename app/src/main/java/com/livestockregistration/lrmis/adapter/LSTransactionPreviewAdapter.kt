package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.databinding.ItemLivestockTransactionPreviewBinding
import com.livestockregistration.lrmis.model.LivestockSpecies

class LSTransactionPreviewAdapter(
    var activity: Activity,
    var animalWiseTransactionList: HashMap<String, List<LivestockSpecies>>,
    var animalList: ArrayList<String>,
) :
    RecyclerView.Adapter<LSTransactionPreviewAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemLivestockTransactionPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pos: Int) {
            binding.txtSpeciesCount.text = animalWiseTransactionList[animalList[pos]]!!.size.toString()
            binding.txtSpeciesName.text = animalList[pos]
            binding.txtLivestockCount.text = animalWiseTransactionList[animalList[pos]]!!.count { it.isSelected == true }.toString()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemLivestockTransactionPreviewBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount() = animalList.size


}
