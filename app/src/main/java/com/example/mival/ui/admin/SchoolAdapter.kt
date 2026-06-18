package com.example.mival.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mival.data.model.School
import com.example.mival.databinding.ItemAdminSchoolBinding

class SchoolAdapter(
    private val onEdit: (School) -> Unit,
    private val onDelete: (School) -> Unit
) : ListAdapter<School, SchoolAdapter.SchoolViewHolder>(SchoolDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SchoolViewHolder {
        val binding = ItemAdminSchoolBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SchoolViewHolder(binding, onEdit, onDelete)
    }

    override fun onBindViewHolder(holder: SchoolViewHolder, position: Int) {
        val school = getItem(position)
        holder.bind(school)
    }

    class SchoolViewHolder(
        private val binding: ItemAdminSchoolBinding,
        private val onEdit: (School) -> Unit,
        private val onDelete: (School) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(school: School) {
            binding.tvSchoolName.text = school.name
            binding.tvSchoolDescription.text = school.description.ifEmpty { "Pas de description" }

            binding.btnEditSchool.setOnClickListener { onEdit(school) }
            binding.btnDeleteSchool.setOnClickListener { onDelete(school) }
        }
    }

    class SchoolDiffCallback : DiffUtil.ItemCallback<School>() {
        override fun areItemsTheSame(oldItem: School, newItem: School): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: School, newItem: School): Boolean {
            return oldItem == newItem
        }
    }
}

