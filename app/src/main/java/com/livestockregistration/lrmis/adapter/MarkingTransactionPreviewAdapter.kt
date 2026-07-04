package com.livestockregistration.lrmis.adapter

import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.databinding.ItemLiveStockMarkingPreviewBinding
import com.livestockregistration.lrmis.model.MarkingTransactions


class MarkingTransactionPreviewAdapter(
    val data: List<MarkingTransactions>,
    val activity: Activity,
) : RecyclerView.Adapter<MarkingTransactionPreviewAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemLiveStockMarkingPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(model: MarkingTransactions) {
            binding.txtSpeciesName.text = model.AnimalKind
            binding.tvMaleMarkedCount.text = model.MaleMarkedCount.toString()
            binding.tvFemaleMarkedCount.text = model.FemaleMarkedCount.toString()

            binding.tvMaleCount.text = model.oldMaleCount.toString()
            binding.tvFemaleCount.text = model.oldFemaleCount.toString()

            try {
                if (model.Reason == null || model.Reason == "") {
                    binding.llDescription.visibility = View.GONE
                } else {
                    binding.llDescription.visibility = View.VISIBLE
                    binding.tvDescription.text = model.Reason!!.toString()
                }
                if (model.MaleMarkedCount == 0){
                    binding.llMalePart.visibility = View.GONE
                } else {
                    binding.llMalePart.visibility = View.VISIBLE
                }
                if (model.FemaleMarkedCount == 0){
                    binding.llFemalePart.visibility = View.GONE
                } else {
                    binding.llFemalePart.visibility = View.VISIBLE
                }

            } catch (E: Exception) {
                Log.e("TAG", "Marking Preview description catch : $E")
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemLiveStockMarkingPreviewBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = data[position]
        holder.bind(model)
    }

    override fun getItemCount() = data.size


}
