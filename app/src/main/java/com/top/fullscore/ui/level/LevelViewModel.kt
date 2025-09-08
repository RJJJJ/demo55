// 確保 package name 與您的檔案實際資料夾路徑完全一致
package com.top.fullscore.ui.level

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.top.fullscore.data.GameDataService
import com.top.fullscore.data.Question
import java.util.*

class LevelViewModel(
    application: Application,
    private val stageId: Int
) : AndroidViewModel(application) {

    // --- 遊戲狀態屬性 ---
    var quizQuestions by mutableStateOf<List<Question>>(emptyList())
        private set

    var currentQuestionIndex by mutableIntStateOf(0)
        private set

    var lives by mutableIntStateOf(3)
        private set

    var isGameOver by mutableStateOf(false)
        private set

    var isQuizComplete by mutableStateOf(false)
        private set

    var comboCount by mutableIntStateOf(0)
        private set

    var maxComboAchieved by mutableIntStateOf(0)
        private set

    var correctlyAnsweredCount by mutableIntStateOf(0)
        private set

    // 用於觸發 UI 更新的 ID
    var questionRefreshId by mutableStateOf(UUID.randomUUID())
        private set

    // 錯題重答列表
    private var wronglyAnsweredQuestions = mutableListOf<Question>()
    private var isReviewingWrongQuestions = false

    val totalQuestions: Int
        get() = quizQuestions.size

    val currentQuestion: Question?
        get() {
            if (isReviewingWrongQuestions) {
                return wronglyAnsweredQuestions.firstOrNull()
            }
            return quizQuestions.getOrNull(currentQuestionIndex)
        }

    // ViewModel 建立時執行的初始化區塊
    init {
        startGame()
    }

    private fun startGame() {
        val allQuestions = loadQuestionsFromCsv()
        // ✅ 修正：使用 stageId 來篩選題目
        quizQuestions = allQuestions.filter { it.stage == stageId }.shuffled()
        resetGameStates()
    }

    private fun resetGameStates() {
        lives = 3
        currentQuestionIndex = 0
        isGameOver = false
        isQuizComplete = false
        comboCount = 0
        maxComboAchieved = 0
        correctlyAnsweredCount = 0
        wronglyAnsweredQuestions.clear()
        isReviewingWrongQuestions = false
        questionRefreshId = UUID.randomUUID()
    }

    private fun loadQuestionsFromCsv(): List<Question> {
        val context = getApplication<Application>().applicationContext
        return try {
            context.assets.open("questions.csv").bufferedReader().useLines { lines ->
                lines.drop(1)
                    .mapNotNull { line ->
                        val cols = line.split(",")
                        if (cols.size > 10) {
                            Question(
                                id = cols[0],
                                chapter = cols[1].toIntOrNull() ?: 0,
                                text = cols[2],
                                imageName = cols[3].ifEmpty { null },
                                options = listOf(cols[4], cols[5], cols[6], cols[7]),
                                correctAnswer = cols[8],
                                stage = cols[10].trim().toIntOrNull() ?: 0
                            )
                        } else { null }
                    }.toList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun submitAnswer(answer: String) {
        val question = currentQuestion ?: return
        if (answer == question.correctAnswer) {
            handleCorrectAnswer()
        } else {
            handleWrongAnswer(question)
        }
    }

    private fun handleCorrectAnswer() {
        correctlyAnsweredCount++
        comboCount++
        if (comboCount > maxComboAchieved) {
            maxComboAchieved = comboCount
        }
        if (isReviewingWrongQuestions) {
            wronglyAnsweredQuestions.removeFirstOrNull()
        }
    }

    private fun handleWrongAnswer(question: Question) {
        lives--
        comboCount = 0
        // ✅ 修正：透過 GameDataService 來呼叫 addWrongQuestion
        GameDataService.addWrongQuestion(question.id.toIntOrNull() ?: 0)
        if (lives <= 0) {
            isGameOver = true
        }

        if (!wronglyAnsweredQuestions.any { it.id == question.id }) {
            wronglyAnsweredQuestions.add(question)
        }
    }

    fun moveToNextState() {
        if (isGameOver) {
            saveGameResult()
            return
        }

        if (isReviewingWrongQuestions) {
            if (wronglyAnsweredQuestions.isEmpty()) {
                isQuizComplete = true
                saveGameResult()
            }
        } else {
            if (currentQuestionIndex < quizQuestions.size - 1) {
                currentQuestionIndex++
            } else {
                if (wronglyAnsweredQuestions.isNotEmpty()) {
                    isReviewingWrongQuestions = true
                } else {
                    isQuizComplete = true
                    saveGameResult()
                }
            }
        }
        questionRefreshId = UUID.randomUUID()
    }

    private fun saveGameResult() {
        // TODO: 之後會在這裡加入儲存遊戲結果到 GameDataService 的邏輯
    }
}