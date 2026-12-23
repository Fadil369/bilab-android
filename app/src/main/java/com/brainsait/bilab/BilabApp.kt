package com.brainsait.bilab

import android.app.Application
import com.brainsait.bilab.data.ProgressRepository

class BilabApp : Application() {
    val repository: ProgressRepository by lazy { ProgressRepository(this) }
}
