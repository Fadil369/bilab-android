package com.brainsait.bilab.ui.profile

import android.content.Intent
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
import com.brainsait.bilab.R
import com.brainsait.bilab.data.BadgeLogic
import com.brainsait.bilab.data.DeepLinks
import com.brainsait.bilab.data.Dialect
import com.brainsait.bilab.data.Lang
import com.brainsait.bilab.data.ProgressState
import com.brainsait.bilab.databinding.FragmentProfileBinding
import com.brainsait.bilab.util.ORCID_URL
import com.brainsait.bilab.util.TELEGRAM_URL
import com.brainsait.bilab.util.WEBSITE_URL
import com.brainsait.bilab.util.cancelReminder
import com.brainsait.bilab.util.currentLang
import com.brainsait.bilab.util.openUrl
import com.brainsait.bilab.util.repo
import com.brainsait.bilab.util.scheduleReminder
import com.brainsait.bilab.util.snack
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var rendering = false

    private val reminderPermission =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {
            // Delivery follows the user's choice; the work itself stays scheduled either way.
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()

        binding.btnSave.setOnClickListener {
            ctx.repo.setName(binding.nameInput.text?.toString().orEmpty())
            binding.nameInput.clearFocus()
            view.snack(getString(R.string.profile_saved), requireActivity().findViewById(R.id.bottom_nav))
        }

        binding.langGroup.setOnCheckedChangeListener { _, checkedId ->
            if (rendering) return@setOnCheckedChangeListener
            val target = if (checkedId == R.id.chip_ar) Lang.AR else Lang.EN
            if (target == ctx.currentLang()) return@setOnCheckedChangeListener
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(target.code)
            )
        }

        binding.dialectGroup.setOnCheckedChangeListener { _, checkedId ->
            if (rendering) return@setOnCheckedChangeListener
            val dialect = when (checkedId) {
                R.id.chip_najdi -> Dialect.NAJDI
                R.id.chip_hijazi -> Dialect.HIJAZI
                else -> Dialect.MSA
            }
            ctx.repo.setDialect(dialect)
        }

        binding.rowWebsite.setOnClickListener { ctx.openUrl(WEBSITE_URL) }
        binding.rowOrcid.setOnClickListener { ctx.openUrl(ORCID_URL) }
        binding.rowTelegram.setOnClickListener { ctx.openUrl(TELEGRAM_URL) }
        binding.rowShare.setOnClickListener { shareProgress() }

        val prefs = ctx.getSharedPreferences("bilab", android.content.Context.MODE_PRIVATE)
        binding.switchReminder.isChecked = prefs.getBoolean("reminder_on", false)
        binding.switchReminder.setOnCheckedChangeListener { _, on ->
            if (prefs.getBoolean("reminder_on", false) == on) return@setOnCheckedChangeListener
            prefs.edit().putBoolean("reminder_on", on).apply()
            val nav = requireActivity().findViewById<View>(R.id.bottom_nav)
            if (on) {
                if (android.os.Build.VERSION.SDK_INT >= 33 &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        ctx, android.Manifest.permission.POST_NOTIFICATIONS
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    reminderPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                scheduleReminder(ctx.applicationContext)
                view.snack(getString(R.string.reminder_on), nav)
            } else {
                cancelReminder(ctx.applicationContext)
                view.snack(getString(R.string.reminder_off), nav)
            }
        }

        binding.btnReset.setOnClickListener {
            MaterialAlertDialogBuilder(ctx)
                .setTitle(R.string.reset_confirm_title)
                .setMessage(R.string.reset_confirm_msg)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.reset_confirm_yes) { _, _ ->
                    ctx.repo.reset()
                    view.snack(getString(R.string.reset_done), requireActivity().findViewById(R.id.bottom_nav))
                }
                .show()
        }

        binding.version.text = getString(R.string.about_version, appVersionName())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ctx.repo.state.collect { state -> render(state) }
            }
        }
    }

    private fun render(state: ProgressState) {
        val ctx = context ?: return
        val lang = ctx.currentLang()

        rendering = true
        val nameText = binding.nameInput.text?.toString().orEmpty()
        if (!binding.nameInput.hasFocus() && nameText != state.name) {
            binding.nameInput.setText(state.name)
        }

        binding.profileLevel.text = BadgeLogic.current(state.xp).name.get(lang) +
            " · " + ctx.getString(R.string.badges_xp, state.xp)

        if (binding.langGroup.checkedChipId != (if (lang == Lang.AR) R.id.chip_ar else R.id.chip_en)) {
            binding.langGroup.check(if (lang == Lang.AR) R.id.chip_ar else R.id.chip_en)
        }
        val targetDialect = when (state.dialect) {
            Dialect.MSA -> R.id.chip_msa
            Dialect.NAJDI -> R.id.chip_najdi
            Dialect.HIJAZI -> R.id.chip_hijazi
        }
        if (binding.dialectGroup.checkedChipId != targetDialect) {
            binding.dialectGroup.check(targetDialect)
        }
        rendering = false
    }

    private fun shareProgress() {
        val ctx = context ?: return
        val lang = ctx.currentLang()
        val state = ctx.repo.state.value
        val badge = BadgeLogic.current(state.xp).name.get(lang)
        val text = getString(R.string.share_text, badge, state.xp, DeepLinks.shareLink("challenges"))
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching { startActivity(Intent.createChooser(send, getString(R.string.share_chooser))) }
    }

    @Suppress("DEPRECATION")
    private fun appVersionName(): String = runCatching {
        requireContext().packageManager.getPackageInfo(requireContext().packageName, 0).versionName
            ?: "2.3.0"
    }.getOrDefault("2.3.0")

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
