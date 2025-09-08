package com.top.fullscore.data

// 用於定義地圖上每個章節的座標和尺寸
data class ChapterConfig(
    val chapter: Int,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
)

// ✅ 最終修正版：確保 Question data class 包含 stage 屬性
data class Question(
    val id: String,
    val chapter: Int,
    val text: String,
    val imageName: String?,
    val options: List<String>,
    val correctAnswer: String,
    val stage: Int // 👈 確保這一行存在
)