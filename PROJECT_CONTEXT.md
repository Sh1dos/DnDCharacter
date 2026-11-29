# DnDCharacter — контекст передачи проекта

Дата: 29.11.2026. Это сводка переписки, а не результат аудита репозитория. Точные актуальные исходники агент должен прочитать сам. Пользователь подтвердил работу последнего этапа расовых особенностей. Не считать все предложенные изменения и Git-теги подтверждёнными.

## Проект и требования
Учебное Android-приложение — менеджер и генератор персонажей D&D 5e 2014. Преподавателю показаны Figma, GitHub и APK ранних версий; он одобрил проект и предложил сетевую кампанию с панелью мастера. Пользователь хочет качественную архитектуру без хардкода игровых данных в UI, без постоянной переделки одних и тех же файлов и без забытых временных решений.

Package: com.example.dndcharacter. Репозиторий DnDCharacter, ветка master по последним сведениям. V1-UI запушен, V2 и V2.5 сохранены, более поздние теги не подтверждены. Перед рефакторингом предложены commit `V3.3 - Racial features before architecture refactoring` и tag `V3.3-PreRefactor`, выполнение не подтверждено.

Исторические версии инструментов: Kotlin 2.2.10, AGP 9.5.1, Compose BOM 2026.02.01, Room 2.8.4, KSP 2.3.4, minSdk 26, compile/target SDK 37. Проверить Gradle, не менять версии автоматически. Тестирование на физическом телефоне через USB; эмулятор ранее зависал. Git через GUI Android Studio.

Тема: Background #151617, Surface #202326, SurfaceLight #292D31, Gold #C9AC72, TextPrimary #F2F2F2, TextSecondary #A5A9AF. Сохранять согласованный Figma-дизайн.

## Карта существующих компонентов
- MainActivity.kt: Scaffold, нижняя навигация (главная, библиотека, генератор), строковые page tabs/editor/detail/creation, selectedCharacterId; openCreation сбрасывает VM конструктора и генератора; openDetail отмечает просмотр; openLibrary возвращает в список.
- ui/screens/HomeScreen.kt: главная, продолжение приключения, создание, случайный герой, все герои, недавно открытые.
- CharacterListScreen.kt: список, поиск, создание, открытие героя.
- CharacterEditorScreen.kt: старый ручной редактор создания/редактирования. Нужен для сохранённых героев; не удалять без замены.
- CharacterDetailScreen.kt: характеристики, HP, уровень, XP, редактирование/удаление, расовые особенности.
- ui/generator: GeneratorUiState, GeneratorViewModel; ui/screens/GeneratorScreen.kt (embedded режим), ui/components/DiceFace.kt, DiceRollCard.kt.
- ui/creation: CreationStep, CharacterDraft, CharacterCreationViewModel, CharacterCreationScreen. Шаги BASIC_INFO, RACE_AND_CLASS, ABILITIES, HEALTH, REVIEW. Большой файл содержит private composable шагов и общие карточки.
- domain/model: Character, Race, Subrace, CharacterClass, DiceRoll, Feature.
- domain/rules: AbilityRules (Ability, RollMode), HealthRules (HealthMode), RaceRules, FeatureRules.
- data/catalog: GameCatalog, RacialFeatureCatalog.
- data/repository: CharacterRepository, FeatureRepository.
- data/local: AppDatabase, DatabaseProvider, Migrations, entity/CharacterEntity, dao/CharacterDao.

## Правила и состояние реализации
V3.1: DiceRoll хранит кубики и индекс отброшенного; классика и ультрахардкор 4d6 drop lowest, хардкор 3d6. Классика/хардкор свободное распределение шести результатов по индексам (равные значения допустимы); ультрахардкор фиксирован STR, DEX, CON, INT, WIS, CHA. Модификатор floorDiv(score-10,2). Переброс с подтверждением. Ручной ввод в wizard. Standard array отвергнут, point buy отложен.

V3.2: wizard создаёт героя 1 уровня, выбор расы/класса, характеристики, HP (стандарт, случайный homebrew, ручной итог), review, сохранение. GeneratorViewModel используется отдельно для wizard. Проверить сброс состояния, выход, поворот экрана, ошибки сохранения. Отдельная вкладка генератора ранее имела no-op продолжение.

V3.3: 9 рас, 12 классов, 9 обычных подрас PHB. RaceRules проверяет принадлежность подрасы, выбор бонусов, вычисляет бонусы, скорость и базовые языки. CharacterDraft хранит базовые abilities, вычисляет racialBonuses/finalAbilities; итог 1..20 при создании. Смена расы не меняет базовые броски, инвалидирует HP. HP учитывает итоговый CON и бонус холмового дварфа +1/уровень, кроме ручного итогового HP. Review показывает итоговые значения.

Каталог ID (сверить с кодом): human, elf (high_elf, wood_elf, drow), dwarf (hill_dwarf, mountain_dwarf), halfling (lightfoot_halfling, stout_halfling), gnome (forest_gnome, rock_gnome), half_elf, half_orc, tiefling, dragonborn. Полуэльф CHA+2 и два разных +1 кроме CHA. Человек +1 ко всем. Вариантный человек и драконье наследие ещё не реализованы. Дополнительный язык высшего эльфа отсутствовал в структурированных данных.

Классы: fighter d10 STR/CON подкласс 3; wizard d6 INT/WIS 2; rogue d8 DEX/INT 3; cleric d8 WIS/CHA 1; barbarian d12 STR/CON 3; ranger d10 STR/DEX 3; paladin d10 WIS/CHA 3; bard d8 DEX/CHA 3; druid d8 INT/WIS 2; monk d8 STR/DEX 3; warlock d8 WIS/CHA 1; sorcerer d6 CON/CHA 1. Подклассы и классовые особенности ещё предстоят.

Последний реализованный этап: Feature(id,name,description,source,type,requiredLevel), FeatureSource RACE/SUBRACE/CLASS/SUBCLASS/BACKGROUND/FEAT, FeatureType PASSIVE/ACTIVE/SPELL/PROFICIENCY. RacialFeatureCatalog содержит краткие описания всех базовых рас и подрас. FeatureRules фильтрует доступные/будущие по уровню, убирает дубликаты. FeatureRepository объединяет расу/подрасу и специальной проверкой заменяет elf_darkvision на drow_darkvision. FeatureCard раскрывается; FeatureSection используется в конструкторе и листе. Будущие способности показываются отдельно. Это пока описания, не исполняемые эффекты. Проверить точность сокращённых описаний и структурировать параметры по мере реализации механик. Не хранить копии статических описаний в Room.

## Хранение
Room database `dnd_character_database`, версия 3 по последним инструкциям. Character содержит id, name, raceId, classId, level, experience, шесть итоговых характеристик, currentHp/maxHp, nullable subraceId, шесть racial*Bonus. CharacterEntity также lastViewedAt. MIGRATION_1_2 добавляет lastViewedAt INTEGER NOT NULL DEFAULT 0; MIGRATION_2_3 добавляет subraceId TEXT и шесть бонусов INTEGER NOT NULL DEFAULT 0. Проверить регистрацию обеих миграций и ColumnInfo(defaultValue="0"). Старые герои не должны автоматически получать бонусы повторно. CharacterRepository маппит domain/entity, save возвращает ID, recentlyViewed Flow, markAsViewed. Возможная проблема: @Update через маппер сбрасывает lastViewedAt, если поле не переносится. Проверить, не утверждать без аудита. Редактор должен сохранять все новые поля и корректно обрабатывать изменение расы.

## Тесты
RaceRulesTest: 11 тестов подтверждены пользователем. Проверки каталога, бонусов, подрас, неизменности базы, HP холмового дварфа, ограничения 20. FeatureRulesTest: 10 новых тестов предложены и пользователь сообщил, что всё работает; точный лог не предоставлен. Ожидается минимум 21 тест в этих двух классах. Проверить полный набор. Локальные тесты app/src/test; androidTest ранее не запускался из-за USB permission. Не считать успешную сборку доказательством корректности миграций.

## Технический долг и первая задача для агента
Пользователь прямо указал: из меню героев всё ещё открывается старое окно ручного создания. Предложена замена CharacterListScreen onCreateClick с openEditor() на openCreation(), но применение не подтверждено. Проверить и исправить все точки входа. Старый редактор оставить для редактирования, отдельно согласовать добавление существующего героя.

Другие кандидаты на аудит: разросшийся CharacterCreationScreen, строковые маршруты, прямые зависимости черновика от data, жёсткая замена особенности дроу, разрозненные правила, сохранение при ошибках, поля Room и мапперы, заглушки кнопок. Предложенный рефакторинг V3.3-R не начат. Не заменять весь проект вслепую. Сначала дать отчёт по реальным исходникам и план, затем согласовать изменения. Цель — завершить V3.3 на устойчивом фундаменте, а не бесконечно заниматься архитектурой.
