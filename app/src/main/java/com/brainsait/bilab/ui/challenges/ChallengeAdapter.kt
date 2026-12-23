package com.brainsait.bilab.ui.challenges

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.brainsait.bilab.R
import com.brainsait.bilab.data.Catalog
import com.brainsait.bilab.data.Challenge
import com.brainsait.bilab.data.Lang
import com.brainsait.bilab.databinding.ItemChallengeBinding
import com.brainsait.bilab.util.dp

data class ChallengeItem(
    val challenge: Challenge,
    val done: Boolean,
    val lang: Lang
)

class ChallengeAdapter(
    private val onClick: (Challenge) -> Unit,
    private val onComplete: (Challenge) -> Unit
) : ListAdapter<ChallengeItem, ChallengeAdapter.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemChallengeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemChallengeBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ChallengeItem) {
            val ctx = binding.root.context
            val challenge = item.challenge
            val track = Catalog.trackById(challenge.trackId)
            val accent = runCatching { Color.parseColor(track?.colorHex ?: "#2E6BE6") }.getOrDefault(Color.parseColor("#2E6BE6"))

            binding.track.text = track?.name?.get(item.lang) ?: ""
            binding.track.setTextColor(accent)
            binding.track.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = ctx.dp(999).toFloat()
                setColor(ColorUtils.setAlphaComponent(accent, 36))
                setStroke(ctx.dp(1), ColorUtils.setAlphaComponent(accent, 96))
            }

            binding.meta.text = ctx.getString(R.string.challenge_weeks, challenge.weeks) +
                " · " + ctx.getString(R.string.challenge_xp, challenge.xp)
            binding.title.text = challenge.title.get(item.lang)
            binding.summary.text = challenge.summary.get(item.lang)

            if (item.done) {
                binding.btnAction.text = ctx.getString(R.string.action_done)
                binding.btnAction.setTextColor(Color.parseColor("#3DDC84"))
                binding.btnAction.backgroundTintList =
                    ColorStateList.valueOf(Color.parseColor("#1B2742"))
                binding.btnAction.setIconResource(R.drawable.ic_check)
                binding.btnAction.iconTint = ColorStateList.valueOf(Color.parseColor("#3DDC84"))
                binding.btnAction.setOnClickListener { onClick(challenge) }
            } else {
                binding.btnAction.text = ctx.getString(R.string.action_complete)
                binding.btnAction.setTextColor(Color.WHITE)
                binding.btnAction.backgroundTintList =
                    ColorStateList.valueOf(Color.parseColor("#2E6BE6"))
                binding.btnAction.icon = null
                binding.btnAction.setOnClickListener { onComplete(challenge) }
            }

            binding.root.setOnClickListener { onClick(challenge) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<ChallengeItem>() {
            override fun areItemsTheSame(oldItem: ChallengeItem, newItem: ChallengeItem): Boolean =
                oldItem.challenge.id == newItem.challenge.id

            override fun areContentsTheSame(oldItem: ChallengeItem, newItem: ChallengeItem): Boolean =
                oldItem == newItem
        }
    }
}
