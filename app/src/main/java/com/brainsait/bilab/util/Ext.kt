package com.brainsait.bilab.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import com.brainsait.bilab.BilabApp
import com.brainsait.bilab.data.Lang
import com.brainsait.bilab.data.ProgressRepository
import com.google.android.material.snackbar.Snackbar

const val ORCID_URL = "https://orcid.org/0009-0003-7485-3575"
const val WEBSITE_URL = "https://fadil369.github.io/bilab/programs/"
const val TELEGRAM_URL = "https://t.me/hack_369_bot?start=lab"

val Context.repo: ProgressRepository
    get() = (applicationContext as BilabApp).repository

fun Context.currentLang(): Lang {
    val locales = resources.configuration.locales
    val language = if (locales.isEmpty) "en" else locales[0].language
    return if (language == "ar") Lang.AR else Lang.EN
}

fun Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()

fun Context.openUrl(url: String) {
    runCatching {
        startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

fun View.snack(text: String, anchor: View? = null) {
    val bar = Snackbar.make(this, text, Snackbar.LENGTH_SHORT)
    if (anchor != null) bar.anchorView = anchor
    bar.show()
}
