package com.example.mival.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mival.databinding.ItemQuickAccessCardBinding

data class QuickAccessItem(
    @DrawableRes val iconRes: Int,
    @DrawableRes val iconBgRes: Int,
    @DrawableRes val cardBgRes: Int,
    @ColorRes val iconTintRes: Int,
    @ColorRes val titleColorRes: Int,
    @ColorRes val subtitleColorRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val navigationId: Int
)

class QuickAccessAdapter(
    private val items: List<QuickAccessItem>,
    private val onItemClick: (QuickAccessItem) -> Unit
) : RecyclerView.Adapter<QuickAccessAdapter.QuickAccessViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickAccessViewHolder {
        val binding = ItemQuickAccessCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return QuickAccessViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickAccessViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class QuickAccessViewHolder(
        private val binding: ItemQuickAccessCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: QuickAccessItem) {
            val ctx = binding.root.context

            binding.ivIcon.setImageResource(item.iconRes)
            binding.ivIcon.setBackgroundResource(item.iconBgRes)
            binding.ivIcon.setColorFilter(ContextCompat.getColor(ctx, item.iconTintRes))

            binding.cardContent.setBackgroundResource(item.cardBgRes)

            binding.tvTitle.setText(item.titleRes)
            binding.tvTitle.setTextColor(ContextCompat.getColor(ctx, item.titleColorRes))

            binding.tvSubtitle.setText(item.subtitleRes)
            binding.tvSubtitle.setTextColor(ContextCompat.getColor(ctx, item.subtitleColorRes))

            binding.cardRoot.setOnClickListener { onItemClick(item) }
        }
    }
}

