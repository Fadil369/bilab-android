package com.brainsait.bilab.ui.badges

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.brainsait.bilab.R
import com.brainsait.bilab.data.BadgeLogic
import com.brainsait.bilab.data.Catalog
import com.brainsait.bilab.data.ProgressState
import com.brainsait.bilab.databinding.FragmentBadgesBinding
import com.brainsait.bilab.util.currentLang
import com.brainsait.bilab.util.repo
import kotlinx.coroutines.launch

class BadgesFragment : Fragment() {

    private var _binding: FragmentBadgesBinding? = null
    private val binding get() = _binding!!
    private val adapter = BadgeAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBadgesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.badgeList.layoutManager = LinearLayoutManager(requireContext())
        binding.badgeList.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                requireContext().repo.state.collect { state -> render(state) }
            }
        }
    }

    private fun render(state: ProgressState) {
        val ctx = context ?: return
        val lang = ctx.currentLang()
        val current = BadgeLogic.current(state.xp)
        val next = BadgeLogic.next(state.xp)
        val percent = BadgeLogic.progressPercent(state.xp)

        binding.ring.setProgressCompat(percent, true)
        binding.ringText.text = ctx.getString(R.string.badges_percent, percent)
        binding.levelName.text = current.name.get(lang)
        binding.xpTotal.text = ctx.getString(R.string.badges_xp, state.xp)
        binding.toNext.text = if (next != null) {
            ctx.getString(R.string.badges_to_next, next.xpNeeded - state.xp, next.name.get(lang))
        } else {
            ctx.getString(R.string.badges_max)
        }

        adapter.submitList(
            Catalog.badges.map { badge ->
                BadgeItem(
                    badge = badge,
                    earned = state.xp >= badge.xpNeeded,
                    earnedAt = state.badgeEarnedAt[badge.id],
                    lang = lang
                )
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
