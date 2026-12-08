
package com.example.dndcharacter

import android.os.Bundle
import com.example.dndcharacter.data.remote.rememberSheetSync
import com.example.dndcharacter.data.remote.SyncSheets
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.dndcharacter.data.local.DatabaseProvider
import com.example.dndcharacter.data.repository.CharacterRepository
import com.example.dndcharacter.ui.screens.*
import com.example.dndcharacter.ui.theme.*
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dndcharacter.ui.creation.CharacterCreationScreen
import com.example.dndcharacter.ui.creation.CharacterCreationViewModel
import com.example.dndcharacter.ui.generator.GeneratorViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = DatabaseProvider.getDatabase(this)
        val repository = CharacterRepository(
            database.characterDao()
        )

        setContent {
            val view = LocalView.current

            val creationViewModel: CharacterCreationViewModel =
                viewModel()

            val creationGeneratorViewModel: GeneratorViewModel =
                viewModel(key = "character_creation_generator")

            val standaloneGenerator: GeneratorViewModel = viewModel()

            SideEffect {
                val controller =
                    WindowCompat.getInsetsController(window, view)

                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }

            DnDCharacterTheme {
                val scope = rememberCoroutineScope()

                val characters by repository.characters
                    .collectAsState(initial = emptyList())

                val sheetSync = rememberSheetSync()
                var syncStatus by remember { mutableStateOf("") }
                SyncSheets(sheetSync, characters, repository) { syncStatus = it }

                val recentlyViewed by repository.recentlyViewed.collectAsState(
                    initial = emptyList()
                )

                var selectedTab by rememberSaveable {
                    mutableIntStateOf(0)
                }

                var page by rememberSaveable {
                    mutableStateOf("tabs")
                }

                var selectedCharacterId by rememberSaveable {
                    mutableLongStateOf(0L)
                }

                val selectedCharacter = characters.find {
                    it.id == selectedCharacterId
                }

                fun openEditor(id: Long) {
                    selectedCharacterId = id
                    page = "editor"
                }

                fun openDetail(id: Long) {
                    selectedCharacterId = id
                    page = "detail"
                    scope.launch {
                        repository.markAsViewed(id)
                    }
                }

                fun openLibrary() {
                    selectedTab = 1
                    page = "tabs"
                }

                fun openCreation() {
                    creationViewModel.reset()
                    creationGeneratorViewModel.reset()
                    page = "creation"
                }

                Scaffold(
                    containerColor = Background,
                    bottomBar = {
                        if (page == "tabs") {
                            AppBottomBar(
                                selectedTab = selectedTab,
                                onTabSelected = {
                                    selectedTab = it
                                }
                            )
                        }
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier.padding(padding)
                    ) {
                        when (page) {
                            "editor" -> {
                                if (selectedCharacter != null) CharacterEditorScreen(
                                    character = selectedCharacter,
                                    onBack = {
                                        if (selectedCharacterId == 0L) {
                                            openLibrary()
                                        } else {
                                            page = "detail"
                                        }
                                    },

                                    onSave = { character ->
                                        scope.launch {
                                            val savedId = repository.save(character)

                                            if (character.id == 0L) {
                                                repository.markAsViewed(savedId)
                                            }

                                            openLibrary()
                                        }
                                    }

                                )
                            }

                            "creation" -> {
                                CharacterCreationScreen(
                                    creationViewModel = creationViewModel,

                                    generatorViewModel =
                                        creationGeneratorViewModel,

                                    onSave = { character ->
                                        scope.launch {

                                            val savedId =
                                                repository.save(character)

                                            repository.markAsViewed(savedId)

                                            creationViewModel.reset()
                                            creationGeneratorViewModel.reset()

                                            openLibrary()
                                        }
                                    },

                                    onBack = {
                                        page = "tabs"
                                    }
                                )
                            }

                            "detail" -> {
                                if (selectedCharacter != null) {
                                    CharacterDetailScreen(
                                        character = selectedCharacter,
                                        onBack = {
                                            openLibrary()
                                        },
                                        onEdit = {
                                            openEditor(
                                                selectedCharacterId
                                            )
                                        },
                                        onPlaySave = { updated ->
                                            scope.launch { repository.updatePlay(updated.id, updated.currentHp, updated.experience, updated.playState.orEmpty(), updated.level, updated.maxHp) }
                                        },
                                        onDelete = {
                                            val characterToDelete =
                                                selectedCharacter

                                            scope.launch {
                                                repository.delete(
                                                    characterToDelete
                                                )
                                                openLibrary()
                                            }
                                        }
                                    )
                                } else {
                                    LaunchedEffect(
                                        selectedCharacterId
                                    ) {
                                        openLibrary()
                                    }
                                }
                            }

                            else -> {
                                when (selectedTab) {
                                    0 -> HomeScreen(
                                        recentCharacters = recentlyViewed,
                                        onCreateClick = {
                                            openCreation()
                                        },
                                        onGenerateClick = {
                                            selectedTab = 2
                                        },
                                        onCharactersClick = {
                                            openLibrary()
                                        },
                                        latestCharacter = recentlyViewed.firstOrNull(),
                                        onCharacterClick = { id ->
                                            openDetail(id)
                                        }
                                    )

                                    1 -> CharacterListScreen(
                                        characters = characters,
                                        onCreateClick = {
                                            openCreation()
                                        },
                                        onCharacterClick = { id ->
                                            openDetail(id)
                                        }
                                    )

                                    3 -> MultiplayerScreen(characters, sheetSync, if (sheetSync.status == "Синхронизация…") sheetSync.status else syncStatus) { updated ->
                                        scope.launch { repository.updatePlay(updated.id, updated.currentHp, updated.experience, updated.playState.orEmpty(), updated.level, updated.maxHp) }
                                    }

                                    2 -> GeneratorScreen(
                                        generatorViewModel = standaloneGenerator,
                                        onContinue = {
                                            openCreation()
                                            creationGeneratorViewModel.importState(standaloneGenerator.uiState.value)
                                        }
                                    )
                                }
                            }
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
        "Генератор",
        "Сессии"
    )

    val symbols = listOf("⌂", "▣", "⚄", "♟")

    NavigationBar(
        containerColor = Surface
    ) {
        titles.forEachIndexed { index, title ->
            if (index == 2) return@forEachIndexed
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = {
                    onTabSelected(index)
                },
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
