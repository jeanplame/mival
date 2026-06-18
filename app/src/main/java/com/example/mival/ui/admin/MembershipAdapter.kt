package com.example.mival.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.mival.R
import com.example.mival.data.model.MembershipRequest
import com.example.mival.data.model.MembershipStatus
import com.example.mival.databinding.ItemAdminMembershipBinding

class MembershipAdapter(
    private val currentFilter: MembershipStatus = MembershipStatus.PENDING,
    private val onApprove: (String) -> Unit = {},
    private val onReject: (String) -> Unit = {},
    private val onDelete: (MembershipRequest) -> Unit = {},
    private val onViewDocument: (String) -> Unit = {},
    private val onItemClick: (MembershipRequest) -> Unit = {}
) : ListAdapter<MembershipRequest, MembershipAdapter.ViewHolder>(MembershipDiffCallback()) {

    class ViewHolder(val binding: ItemAdminMembershipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminMembershipBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = getItem(position)
        holder.binding.apply {
            tvMemberName.text = "${request.firstname} ${request.lastname}"
            tvMemberEmail.text = request.email
            tvMemberInfo.text = "${request.department} • ${request.edition} • ${request.phone}"

            ivMemberPhoto.load(request.photoUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_person_add)
                error(R.drawable.ic_person_add)
            }

            // Permettre de cliquer sur la photo pour l'agrandir
            ivMemberPhoto.setOnClickListener {
                if (request.photoUrl.isNotBlank()) {
                    onViewDocument(request.photoUrl)
                }
            }

            chipStatus.text = when(request.status) {
                MembershipStatus.PENDING -> "En attente"
                MembershipStatus.ACCEPTED -> "Accepté"
                MembershipStatus.REJECTED -> "Refusé"
            }

            // Afficher les boutons seulement pour les demandes en attente
            val showActions = currentFilter == MembershipStatus.PENDING
            btnApprove.visibility = if (showActions) View.VISIBLE else View.GONE
            btnReject.visibility = if (showActions) View.VISIBLE else View.GONE

            btnViewDocument.setOnClickListener { 
                if (request.documentUrl.isNotBlank()) {
                    onViewDocument(request.documentUrl)
                } else {
                    onViewDocument("") // Déclenchera le message d'erreur dans le fragment
                }
            }

            btnApprove.setOnClickListener { onApprove(request.id) }
            btnReject.setOnClickListener { onReject(request.id) }
            btnDelete.setOnClickListener { onDelete(request) }

            root.setOnClickListener { onItemClick(request) }
        }
    }

    class MembershipDiffCallback : DiffUtil.ItemCallback<MembershipRequest>() {
        override fun areItemsTheSame(oldItem: MembershipRequest, newItem: MembershipRequest) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MembershipRequest, newItem: MembershipRequest) =
            oldItem == newItem
    }
}
