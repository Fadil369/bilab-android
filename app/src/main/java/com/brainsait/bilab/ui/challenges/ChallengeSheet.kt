package com.brainsait.bilab.ui.challenges

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.brainsait.bilab.R
import com.brainsait.bilab.data.Catalog
import com.brainsait.bilab.data.DeepLinks
import com.brainsait.bilab.data.ProgressState
import com.brainsait.bilab.databinding.SheetChallengeBinding
import com.brainsait.bilab.util.currentLang
import com.brainsait.bilab.util.dp
import com.brainsait.bilab.util.repo
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class ChallengeSheet : BottomSheetDialogFragment() {

    private var _binding: SheetChallengeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SheetChallengeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()

        // Keep the sheet content clear of the gesture/navigation bar.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(bottom = ctx.dp(24) + bars.bottom)
            insets
        }

        val challenge = Catalog.challengeById(requireArguments().getString(ARG_ID) ?: "") ?: run {
            dismiss()
            return
        }
        val lang = ctx.currentLang()
        val track = Catalog.trackById(challenge.trackId)
        val accent = runCatching { Color.parseColor(track?.colorHex ?: "#2E6BE6") }
            .getOrDefault(Color.parseColor("#2E6BE6"))

        binding.track.text = track?.name?.get(lang) ?: ""
        binding.track.setTextColor(accent)
        binding.track.background = GradientDrawable().apply {
            cornerRadius = ctx.dp(999).toFloat()
            setColor(ColorUtils.setAlphaComponent(accent, 36))
            setStroke(ctx.dp(1), ColorUtils.setAlphaComponent(accent, 96))
        }
        binding.meta.text = ctx.getString(R.string.challenge_weeks, challenge.weeks) +
            " · " + ctx.getString(R.string.challenge_xp, challenge.xp)
        binding.title.text = challenge.title.get(lang)
        binding.detail.text = challenge.detail.get(lang)

        binding.outcomes.removeAllViews()
        challenge.outcomes.forEach { outcome ->
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, ctx.dp(6), 0, 0)
            }
            val icon = ImageView(ctx).apply {
                setImageResource(R.drawable.ic_check)
                imageTintList = ContextCompat.getColorStateList(ctx, R.color.cyan)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            row.addView(icon, LinearLayout.LayoutParams(ctx.dp(18), ctx.dp(18)))
            val text = TextView(ctx).apply {
                text = outcome.get(lang)
                textSize = 14f
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            }
            val lp = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            lp.marginStart = ctx.dp(10)
            row.addView(text, lp)
            binding.outcomes.addView(row)
        }

        binding.btnClose.setOnClickListener { dismiss() }
        binding.btnShare.setOnClickListener {
            val link = DeepLinks.shareLink("challenge/${challenge.id}")
            val text = ctx.getString(R.string.share_challenge_text, challenge.title.get(lang), link)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            runCatching {
                startActivity(Intent.createChooser(send, ctx.getString(R.string.share_challenge_chooser)))
            }
        }
        binding.btnComplete.setOnClickListener {
            val earned = ctx.repo.complete(challenge.id)
            if (earned.isNotEmpty()) {
                Toast.makeText(
                    ctx,
                    getString(R.string.badge_unlocked, earned.last().name.get(lang)),
                    Toast.LENGTH_LONG
                ).show()
            }
            dismiss()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ctx.repo.state.collect { s -> renderButton(s, challenge.id) }
            }
        }
    }

    private fun renderButton(state: ProgressState, challengeId: String) {
        val ctx = context ?: return
        if (state.isDone(challengeId)) {
            binding.btnComplete.text = ctx.getString(R.string.action_done)
            binding.btnComplete.isEnabled = false
            binding.btnComplete.icon = ContextCompat.getDrawable(ctx, R.drawable.ic_check)
            binding.btnComplete.iconTint = ContextCompat.getColorStateList(ctx, R.color.green)
            binding.btnComplete.backgroundTintList =
                ContextCompat.getColorStateList(ctx, R.color.surface_3)
            binding.btnComplete.setTextColor(ContextCompat.getColor(ctx, R.color.green))
        } else {
            binding.btnComplete.text = ctx.getString(R.string.action_complete)
            binding.btnComplete.isEnabled = true
            binding.btnComplete.icon = null
            binding.btnComplete.backgroundTintList =
                ContextCompat.getColorStateList(ctx, R.color.primary)
            binding.btnComplete.setTextColor(ContextCompat.getColor(ctx, R.color.white))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "challenge_sheet"
        private const val ARG_ID = "challenge_id"

        fun newInstance(challengeId: String): ChallengeSheet = ChallengeSheet().apply {
            arguments = Bundle().apply { putString(ARG_ID, challengeId) }
        }
    }
}
