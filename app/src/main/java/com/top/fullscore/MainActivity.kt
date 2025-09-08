package com.top.fullscore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.top.fullscore.data.GameDataService
import com.top.fullscore.ui.AppNavHost
import com.top.fullscore.ui.AppRoutes
import com.top.fullscore.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        GameDataService.initialize(this)

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        if (currentRoute == AppRoutes.CHAPTER_SELECTION_SCREEN || currentRoute?.startsWith("level_selection") == true) {
                            AppBottomBar()
                        }
                    }
                ) { innerPadding ->
                    // ✅ 核心修正：在這裡，我們將 Scaffold 提供的 innerPadding
                    // 透過 Modifier.padding() 應用並傳遞給 AppNavHost
                    AppNavHost(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AppBottomBar() {
    NavigationBar(
        modifier = Modifier.height(72.dp),
        containerColor = Color.Black.copy(alpha = 0.4f),
        contentColor = Color.White
    ) {
        val selectedColor = Color.Yellow
        val unselectedColor = Color.White

        NavigationBarItem(
            // ✅ 核心修正：將 isSelected 改為 selected
            selected = true, // 假設「學習」被選中
            onClick = { /* TODO */ },
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.icon_1),
                    contentDescription = "學習",
                    modifier = Modifier.size(28.dp)
                )
            },
            label = { Text("學習", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = selectedColor,
                selectedTextColor = selectedColor,
                unselectedIconColor = unselectedColor,
                unselectedTextColor = unselectedColor,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            // ✅ 核心修正：將 isSelected 改為 selected
            selected = false,
            onClick = { /* TODO */ },
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.icon_2),
                    contentDescription = "複習",
                    modifier = Modifier.size(28.dp)
                )
            },
            label = { Text("複習", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = selectedColor,
                selectedTextColor = selectedColor,
                unselectedIconColor = unselectedColor,
                unselectedTextColor = unselectedColor,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            // ✅ 核心修正：將 isSelected 改為 selected
            selected = false,
            onClick = { /* TODO */ },
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.icon_3),
                    contentDescription = "聯絡",
                    modifier = Modifier.size(28.dp)
                )
            },
            label = { Text("聯絡", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = selectedColor,
                selectedTextColor = selectedColor,
                unselectedIconColor = unselectedColor,
                unselectedTextColor = unselectedColor,
                indicatorColor = Color.Transparent
            )
        )
    }
}