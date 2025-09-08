package com.top.fullscore.ui.level

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class LevelViewModelFactory(
    private val application: Application,
    private val stageId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LevelViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LevelViewModel(application, stageId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}