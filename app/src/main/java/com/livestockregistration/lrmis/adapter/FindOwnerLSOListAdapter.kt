package com.livestockregistration.lrmis.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import androidx.recyclerview.widget.RecyclerView
import com.livestockregistration.lrmis.databinding.RowNewOwnerListBinding
import com.livestockregistration.lrmis.model.Api_model.LSO
import java.util.Locale

class FindOwnerLSOListAdapter(
    private val data: List<LSO>,
    private val livestockOnClickListener: FindOwnerOnClickListener,
) :
    RecyclerView.Adapter<FindOwnerLSOListAdapter.ViewHolder>() {
    private var filteredList: List<LSO> = data

    inner class ViewHolder(private val binding: RowNewOwnerListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(model: LSO, position: Int) {
            binding.txtChiefLrmisNo.text = model.lrmisNumberChief
            binding.txtOwnerLrmisNo.text = model.lrmisNumberIdu
            binding.txtArea.text = model.areaName
            binding.txtOwnerName.text = model.name
            binding.txtCategory.text = model.categoryName
            binding.txtDistrict.text = model.districtName
            binding.txtWard.text = model.wardName

            itemView.setOnClickListener {
                livestockOnClickListener.onClick(itemView, position, model)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = RowNewOwnerListBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val model = filteredList[position]
        holder.bind(model, position)
    }

    override fun getItemCount() = filteredList.size

    /**
     * Returns a filter that can be used to constrain data with a filtering pattern.
     *
     * @return A filter used to constrain data.
     */
    fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val queryString = constraint.toString().toLowerCase(Locale.getDefault())
                val filterResults = FilterResults()
                val tempList: MutableList<LSO> = ArrayList()

                for (lso in data) {
                    if (lso.lrmisNumberIdu?.toLowerCase(Locale.getDefault())
                            ?.contains(queryString) == true ||
                        lso.areaName?.toLowerCase(Locale.getDefault())
                            ?.contains(queryString) == true ||
                        lso.name?.toLowerCase(Locale.getDefault())?.contains(queryString) == true ||
                        lso.categoryName?.toLowerCase(Locale.getDefault())
                            ?.contains(queryString) == true ||
                        lso.lrmisNumberChief?.toLowerCase(Locale.getDefault())
                            ?.contains(queryString) == true
                    ) {
                        tempList.add(lso)
                    }
                }

                filterResults.values = tempList
                filterResults.count = tempList.size
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                @Suppress("UNCHECKED_CAST")
                filteredList = results?.values as List<LSO>
                notifyDataSetChanged()
            }
        }
    }

    /**
     * Interface definition for a callback to be invoked when a view is clicked.
     */
    interface FindOwnerOnClickListener {
        /**
         * Called when a view has been clicked.
         *
         * @param view The view that was clicked.
         * @param position The position of the clicked item.
         * @param model The LSO object associated with the clicked item.
         */
        fun onClick(view: View?, position: Int, model: LSO)
    }

}
