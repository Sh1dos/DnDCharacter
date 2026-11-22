package com.example.dndcharacter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.dndcharacter.ui.screens.HomeScreen
import com.example.dndcharacter.ui.theme.*
import com.example.dndcharacter.ui.screens.*
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.runtime.saveable.rememberSaveable

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val view = LocalView.current

            SideEffect {
                val controller =
                    WindowCompat.getInsetsController(window, view)

                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }

            DnDCharacterTheme {
                var selectedTab by rememberSaveable {
                    mutableIntStateOf(0)
                }

                Scaffold(
                    containerColor = Background,
                    bottomBar = {
                        AppBottomBar(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                ) { padding ->
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.padding(padding)
                    ) {
                        when (selectedTab) {
                            0 -> HomeScreen(
                                onCreateClick = {
                                    selectedTab = 1
                                },
                                onGenerateClick = {
                                    selectedTab = 2
                                },
                                onCharactersClick = {
                                    selectedTab = 1
                                }
                            )
                            1 -> CharacterListScreen()
                            2 -> GeneratorScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val titles = listOf(
        "Главная",
        "Герои",
        "Генератор"
    )

    val symbols = listOf("⌂", "▣", "⚄")

    NavigationBar(
        containerColor = Surface
    ) {
        titles.forEachIndexed { index, title ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Text(symbols[index])
                },
                label = {
                    Text(title)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Gold,
                    selectedTextColor = Gold,
                    indicatorColor = SurfaceLight,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}
