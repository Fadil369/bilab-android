package com.brainsait.bilab.ui.badges

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.brainsait.bilab.R
import com.brainsait.bilab.data.BadgeDef
import com.brainsait.bilab.data.Lang
import com.brainsait.bilab.databinding.ItemBadgeBinding
import com.brainsait.bilab.util.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BadgeItem(
    val badge: BadgeDef,
    val earned: Boolean,
    val earnedAt: Long?,
    val lang: Lang
)

class BadgeAdapter : ListAdapter<BadgeItem, BadgeAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemBadgeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    inner class VH(private val binding: ItemBadgeBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: BadgeItem) {
            val ctx = binding.root.context
            val accent = runCatching { Color.parseColor(item.badge.colorHex) }
                .getOrDefault(Color.parseColor("#6793AC"))

            binding.name.text = item.badge.name.get(item.lang)
            binding.name.setTextColor(
                ContextCompat.getColor(ctx, if (item.earned) R.color.text_primary else R.color.text_muted)
            )

            binding.medallion.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                if (item.earned) {
                    setColor(accent)
                    setStroke(ctx.dp(2), ColorUtils.setAlphaComponent(Color.WHITE, 60))
                } else {
                    setColor(Color.parseColor("#1B2742"))
                    setStroke(ctx.dp(1), Color.parseColor("#33FFFFFF"))
                }
            }
            binding.medallionIcon.setImageResource(if (item.earned) R.drawable.ic_star else R.drawable.ic_lock)
            binding.medallionIcon.imageTintList = ColorStateList.valueOf(
                if (item.earned) Color.WHITE else Color.parseColor("#7C88A3")
            )

            binding.requirement.text = when {
                item.earned && item.earnedAt != null -> {
                    val fmt = SimpleDateFormat("d MMM", Locale.forLanguageTag(item.lang.code))
                    ctx.getString(R.string.badges_earned_on, fmt.format(Date(item.earnedAt)))
                }
                item.earned -> ctx.getString(R.string.badges_first_rank)
                else -> ctx.getString(R.string.badges_xp, item.badge.xpNeeded)
            }

            if (item.earned) {
                binding.stateIcon.setImageResource(R.drawable.ic_check)
                binding.stateIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#3DDC84"))
                binding.stateIcon.contentDescription = ctx.getString(R.string.cd_badge_earned)
            } else {
                binding.stateIcon.setImageResource(R.drawable.ic_lock)
                binding.stateIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#7C88A3"))
                binding.stateIcon.contentDescription = ctx.getString(R.string.cd_badge_locked)
            }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<BadgeItem>() {
            override fun areItemsTheSame(oldItem: BadgeItem, newItem: BadgeItem): Boolean =
                oldItem.badge.id == newItem.badge.id

            override fun areContentsTheSame(oldItem: BadgeItem, newItem: BadgeItem): Boolean =
                oldItem == newItem
        }
    }
}
