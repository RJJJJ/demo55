package com.top.fullscore.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

object GameDataService {
    private lateinit var prefs: SharedPreferences

    var highestUnlockedChapter by mutableIntStateOf(1)
        private set

    fun initialize(context: Context) {
        prefs = context.getSharedPreferences("game_data_prefs", Context.MODE_PRIVATE)
        highestUnlockedChapter = prefs.getInt("highestUnlockedChapter", 1)
    }

    fun isChapterUnlocked(chapter: Int): Boolean {
        return chapter <= highestUnlockedChapter
    }

    // ✅ 最終修正版：確保 addWrongQuestion 函式存在
    fun addWrongQuestion(questionId: Int) {
        // TODO: 之後在這裡實現將錯題 ID 寫入 SharedPreferences 的邏輯
        println("錯題已記錄: $questionId")
    }

    fun completeChapter(chapter: Int) {
        val totalChapters = 5
        if (chapter == highestUnlockedChapter && chapter < totalChapters) {
            highestUnlockedChapter++
            prefs.edit {
                putInt("highestUnlockedChapter", highestUnlockedChapter)
            }
        }
    }

    fun unlockAllStages() {
        val totalChapters = 5
        highestUnlockedChapter = totalChapters
        prefs.edit {
            putInt("highestUnlockedChapter", highestUnlockedChapter)
        }
    }

    fun resetAllData() {
        highestUnlockedChapter = 1
        prefs.edit {
            putInt("highestUnlockedChapter", highestUnlockedChapter)
        }
    }
}