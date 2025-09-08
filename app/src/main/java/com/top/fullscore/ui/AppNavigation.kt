package com.top.fullscore.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.top.fullscore.ui.level.LevelScreen // ✅ 關鍵：導入我們新的 LevelScreen
import com.top.fullscore.ui.level.LevelSelectionScreen
import com.top.fullscore.ui.map.ChapterSelectionScreen
import com.top.fullscore.ui.splash.SplashScreen

object AppRoutes {
    const val SPLASH_SCREEN = "splash"
    const val CHAPTER_SELECTION_SCREEN = "map"
    const val LEVEL_SELECTION_SCREEN = "level_selection/{chapterId}"
    const val LEVEL_SCREEN = "level/{stageId}"
}

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH_SCREEN,
        modifier = modifier
    ) {
        composable(route = AppRoutes.SPLASH_SCREEN) {
            SplashScreen(onFinished = {
                navController.navigate(AppRoutes.CHAPTER_SELECTION_SCREEN) {
                    popUpTo(AppRoutes.SPLASH_SCREEN) { inclusive = true }
                }
            })
        }

        composable(route = AppRoutes.CHAPTER_SELECTION_SCREEN) {
            ChapterSelectionScreen(
                onChapterSelect = { chapterId ->
                    navController.navigate("level_selection/$chapterId")
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        composable(
            route = AppRoutes.LEVEL_SELECTION_SCREEN,
            arguments = listOf(navArgument("chapterId") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterId = backStackEntry.arguments?.getInt("chapterId") ?: 1
            LevelSelectionScreen(
                chapterId = chapterId,
                onNavigateBack = { navController.popBackStack() },
                onLevelSelect = { stageNumber ->
                    navController.navigate("level/$stageNumber")
                }
            )
        }

        composable(
            route = AppRoutes.LEVEL_SCREEN,
            arguments = listOf(navArgument("stageId") { type = NavType.IntType })
        ) { backStackEntry ->
            val stageId = backStackEntry.arguments?.getInt("stageId") ?: 1
            LevelScreen(
                stageId = stageId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}