package com.brainsait.bilab.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.brainsait.bilab.MainActivity
import com.brainsait.bilab.R
import com.brainsait.bilab.data.BadgeLogic
import com.brainsait.bilab.data.Catalog
import com.brainsait.bilab.data.CoachEngine
import com.brainsait.bilab.data.Dialect
import com.brainsait.bilab.data.Lang
import com.brainsait.bilab.data.ProgressState
import com.brainsait.bilab.databinding.FragmentHomeBinding
import com.brainsait.bilab.util.ORCID_URL
import com.brainsait.bilab.util.currentLang
import com.brainsait.bilab.util.openUrl
import com.brainsait.bilab.util.repo
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var rendering = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLang.setOnClickListener {
            val target = if (requireContext().currentLang() == Lang.AR) "en" else "ar"
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(target))
        }

        binding.dialectGroup.setOnCheckedChangeListener { _, checkedId ->
            if (rendering) return@setOnCheckedChangeListener
            val dialect = when (checkedId) {
                R.id.chip_najdi -> Dialect.NAJDI
                R.id.chip_hijazi -> Dialect.HIJAZI
                else -> Dialect.MSA
            }
            requireContext().repo.setDialect(dialect)
        }

        binding.btnContinue.setOnClickListener { (activity as? MainActivity)?.openTab(1) }
        binding.rowOrcid.setOnClickListener { requireContext().openUrl(ORCID_URL) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                requireContext().repo.state.collect { state -> render(state) }
            }
        }
    }

    private fun render(state: ProgressState) {
        val ctx = context ?: return
        val lang = ctx.currentLang()
        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val day = now.get(Calendar.DAY_OF_YEAR)

        rendering = true
        binding.greeting.text = CoachEngine.greeting(lang, state.dialect, state.name, hour)
        binding.tipText.text = CoachEngine.tip(lang, state.dialect, day)

        val targetChip = when (state.dialect) {
            Dialect.MSA -> R.id.chip_msa
            Dialect.NAJDI -> R.id.chip_najdi
            Dialect.HIJAZI -> R.id.chip_hijazi
        }
        if (binding.dialectGroup.checkedChipId != targetChip) {
            binding.dialectGroup.check(targetChip)
        }
        rendering = false

        val next = Catalog.challenges.firstOrNull { !state.isDone(it.id) }
        if (next != null) {
            binding.nextTitle.text = next.title.get(lang)
            binding.nextMeta.text = ctx.getString(R.string.challenge_weeks, next.weeks) +
                " · " + ctx.getString(R.string.challenge_xp, next.xp)
            binding.btnContinue.visibility = View.VISIBLE
        } else {
            binding.nextTitle.text = ctx.getString(R.string.next_up_empty)
            binding.nextMeta.text = ""
            binding.btnContinue.visibility = View.GONE
        }

        binding.statXp.text = state.xp.toString()
        binding.statDone.text = "${state.completedIds.size}/${Catalog.challenges.size}"
        binding.statBadge.text = BadgeLogic.current(state.xp).name.get(lang)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
