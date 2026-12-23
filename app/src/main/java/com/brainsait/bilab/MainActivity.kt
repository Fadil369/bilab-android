package com.brainsait.bilab

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.brainsait.bilab.databinding.ActivityMainBinding
import com.brainsait.bilab.ui.badges.BadgesFragment
import com.brainsait.bilab.ui.challenges.ChallengesFragment
import com.brainsait.bilab.ui.home.HomeFragment
import com.brainsait.bilab.ui.profile.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.updatePadding(top = bars.top)
            binding.bottomNav.updatePadding(bottom = bars.bottom)
            insets
        }

        currentTab = savedInstanceState?.getInt(KEY_TAB, 0) ?: 0

        binding.bottomNav.setOnItemSelectedListener { item ->
            val index = tabIndex(item.itemId)
            if (index != currentTab || supportFragmentManager.findFragmentByTag(TAGS[index]) == null) {
                selectTab(index)
            }
            true
        }

        selectTab(currentTab)
        if (binding.bottomNav.selectedItemId != MENU_IDS[currentTab]) {
            binding.bottomNav.selectedItemId = MENU_IDS[currentTab]
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (currentTab != 0) {
                    openTab(0)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, currentTab)
    }

    fun openTab(index: Int) {
        if (binding.bottomNav.selectedItemId == MENU_IDS[index]) selectTab(index)
        else binding.bottomNav.selectedItemId = MENU_IDS[index]
    }

    private fun selectTab(index: Int) {
        currentTab = index
        val fm = supportFragmentManager
        val tx = fm.beginTransaction().setReorderingAllowed(true)
        for ((i, tag) in TAGS.withIndex()) {
            val f = fm.findFragmentByTag(tag)
            if (f != null) {
                if (i == index) tx.show(f) else tx.hide(f)
            }
        }
        if (fm.findFragmentByTag(TAGS[index]) == null) {
            tx.add(R.id.nav_host, createFragment(index), TAGS[index])
        }
        tx.commitNow()
    }

    private fun createFragment(index: Int): Fragment = when (index) {
        0 -> HomeFragment()
        1 -> ChallengesFragment()
        2 -> BadgesFragment()
        else -> ProfileFragment()
    }

    private fun tabIndex(itemId: Int): Int = when (itemId) {
        R.id.nav_challenges -> 1
        R.id.nav_badges -> 2
        R.id.nav_profile -> 3
        else -> 0
    }

    private companion object {
        const val KEY_TAB = "tab"
        val TAGS = arrayOf("home", "challenges", "badges", "profile")
        val MENU_IDS = intArrayOf(R.id.nav_coach, R.id.nav_challenges, R.id.nav_badges, R.id.nav_profile)
    }
}
