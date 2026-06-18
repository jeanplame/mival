package com.example.mival.ui.membership

import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mival.R
import com.example.mival.data.model.MemberBenefit
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textview.MaterialTextView

class BenefitsAdapter(private val onClick: (MemberBenefit) -> Unit) :
    ListAdapter<MemberBenefit, BenefitsAdapter.BenefitViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BenefitViewHolder {
        val context = parent.context

        val card = MaterialCardView(context).apply {
            layoutParams = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                val m = (8 * context.resources.displayMetrics.density).toInt()
                setMargins(m, m, m, m)
            }
            radius = (8 * context.resources.displayMetrics.density)
            cardElevation = (2 * context.resources.displayMetrics.density)
            setCardBackgroundColor(ContextCompat.getColor(context, R.color.white))
        }

        val container = LinearLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            orientation = LinearLayout.VERTICAL
            val pad = (12 * context.resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val icon = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams((40 * context.resources.displayMetrics.density).toInt(), (40 * context.resources.displayMetrics.density).toInt())
        }

        val title = MaterialTextView(context).apply {
            setTextColor(ContextCompat.getColor(context, R.color.black))
            textSize = 14f
        }

        val desc = MaterialTextView(context).apply {
            setTextColor(ContextCompat.getColor(context, R.color.black))
            textSize = 12f
            alpha = 0.85f
            setLines(2)
        }

        container.addView(icon)
        container.addView(title)
        container.addView(desc)
        card.addView(container)

        return BenefitViewHolder(card, icon, title, desc, onClick)
    }

    override fun onBindViewHolder(holder: BenefitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class BenefitViewHolder(
        itemView: View,
        private val icon: ImageView,
        private val title: MaterialTextView,
        private val desc: MaterialTextView,
        private val onClick: (MemberBenefit) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        fun bind(benefit: MemberBenefit) {
            title.text = benefit.benefitName
            desc.text = benefit.description
            val context = itemView.context
            val color = when (benefit.icon.name) {
                "GALLERY" -> ContextCompat.getColor(context, R.color.mival_cyan)
                "DOCUMENT" -> ContextCompat.getColor(context, R.color.md_theme_light_tertiary)
                "EVENT" -> ContextCompat.getColor(context, R.color.md_theme_light_secondary)
                else -> ContextCompat.getColor(context, R.color.md_theme_light_primary)
            }
            icon.setImageResource(
                when (benefit.icon.name) {
                    "GALLERY" -> R.drawable.ic_photo_library
                    "DOCUMENT" -> R.drawable.ic_document
                    "EVENT" -> R.drawable.ic_event
                    "CERTIFICATE" -> R.drawable.ic_members
                    "NETWORK" -> R.drawable.ic_people
                    "PRIORITY" -> R.drawable.ic_star
                    else -> R.drawable.ic_info
                }
            )
            icon.setColorFilter(color)
            // light background tint
            icon.setBackgroundResource(R.drawable.bg_stat_icon_blue)
            icon.backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(color, (0.08f * 255).toInt()))

            itemView.setOnClickListener { onClick(benefit) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MemberBenefit>() {
            override fun areItemsTheSame(oldItem: MemberBenefit, newItem: MemberBenefit): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: MemberBenefit, newItem: MemberBenefit): Boolean = oldItem == newItem
        }
    }
}

