package com.brainsait.bilab.ui.challenges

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
import com.brainsait.bilab.data.Catalog
import com.brainsait.bilab.data.Challenge
import com.brainsait.bilab.data.ProgressState
import com.brainsait.bilab.databinding.FragmentChallengesBinding
import com.brainsait.bilab.util.currentLang
import com.brainsait.bilab.util.repo
import com.brainsait.bilab.util.snack
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class ChallengesFragment : Fragment() {

    private var _binding: FragmentChallengesBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ChallengeAdapter
    private var selectedTrack: String? = null
    private var state: ProgressState = ProgressState()
    private var pendingChallengeId: String? = null
    private var pendingTrackId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChallengesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ChallengeAdapter(
            onClick = { openSheet(it) },
            onComplete = { complete(it) }
        )
        binding.list.layoutManager = LinearLayoutManager(requireContext())
        binding.list.adapter = adapter

        buildFilterChips()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                requireContext().repo.state.collect { s ->
                    state = s
                    render()
                }
            }
        }

        pendingTrackId?.let { track -> pendingTrackId = null; selectTrack(track) }
        pendingChallengeId?.let { id -> pendingChallengeId = null; openSheet(id) }
    }

    /** Opens a challenge sheet from a deep link; queues until the view exists. */
    fun showChallenge(challengeId: String) {
        if (_binding == null) {
            pendingChallengeId = challengeId
            return
        }
        openSheet(challengeId)
    }

    /** Selects a track filter chip from a deep link; queues until chips are built. */
    fun selectTrack(trackId: String) {
        val group = _binding?.trackGroup
        if (group == null) {
            pendingTrackId = trackId
            return
        }
        for (i in 0 until group.childCount) {
            val chip = group.getChildAt(i) as? Chip ?: continue
            if (chip.tag == trackId) {
                group.check(chip.id)
                return
            }
        }
    }

    private fun buildFilterChips() {
        val ctx = context ?: return
        val lang = ctx.currentLang()
        val inflater = LayoutInflater.from(ctx)

        fun addChip(trackId: String?, label: String) {
            val chip = inflater.inflate(R.layout.view_filter_chip, binding.trackGroup, false) as Chip
            chip.id = View.generateViewId()
            chip.text = label
            chip.tag = trackId
            binding.trackGroup.addView(chip)
        }

        addChip(null, ctx.getString(R.string.filter_all))
        Catalog.tracks.forEach { addChip(it.id, it.name.get(lang)) }

        binding.trackGroup.check(binding.trackGroup.getChildAt(0).id)
        binding.trackGroup.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<Chip>(checkedId)
            selectedTrack = chip?.tag as? String
            render()
        }
    }

    private fun render() {
        val ctx = context ?: return
        val lang = ctx.currentLang()
        val all = Catalog.challenges
        val filtered = if (selectedTrack == null) all else all.filter { it.trackId == selectedTrack }

        binding.progressLabel.text = ctx.getString(
            R.string.challenges_progress,
            state.completedIds.size,
            all.size,
            state.xp
        )
        adapter.submitList(filtered.map { ChallengeItem(it, state.isDone(it.id), lang) })
        binding.empty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun complete(challenge: Challenge) {
        val ctx = context ?: return
        val earned = ctx.repo.complete(challenge.id)
        if (earned.isNotEmpty()) {
            val lang = ctx.currentLang()
            view?.snack(
                getString(R.string.badge_unlocked, earned.last().name.get(lang)),
                requireActivity().findViewById(R.id.bottom_nav)
            )
        }
    }

    private fun openSheet(challenge: Challenge) = openSheet(challenge.id)

    private fun openSheet(challengeId: String) {
        val existing = parentFragmentManager.findFragmentByTag(ChallengeSheet.TAG)
        if (existing is ChallengeSheet) existing.dismissAllowingStateLoss()
        ChallengeSheet.newInstance(challengeId).show(parentFragmentManager, ChallengeSheet.TAG)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
