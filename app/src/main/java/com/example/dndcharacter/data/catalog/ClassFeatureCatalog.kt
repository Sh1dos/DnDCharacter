package com.example.dndcharacter.data.catalog

import com.example.dndcharacter.domain.model.Feature
import com.example.dndcharacter.domain.model.FeatureSource

data class Subclass(val id: String, val classId: String, val name: String)

object ClassFeatureCatalog {
    private fun feature(id: String, name: String, description: String) = Feature(id, name, description, FeatureSource.CLASS)
    private val features = mapOf(
        "barbarian" to listOf(feature("barbarian_0", "Ярость", "В бою можно войти в ярость; она даёт бонус к урону силой и сопротивление физическому урону."), feature("barbarian_1", "Защита без доспехов", "Без доспехов КД равен 10 + модификаторы Ловкости и Телосложения.")),
        "bard" to listOf(feature("bard_0", "Вдохновение барда", "Можно дать союзнику кость вдохновения d6 для проверки, атаки или спасброска."), feature("bard_1", "Использование заклинаний", "Магия барда опирается на Харизму.")),
        "cleric" to listOf(feature("cleric_0", "Использование заклинаний", "Магия жреца опирается на Мудрость.")),
        "druid" to listOf(feature("druid_0", "Друидический язык", "Друид знает тайный язык своего круга."), feature("druid_1", "Использование заклинаний", "Магия друида опирается на Мудрость.")),
        "fighter" to listOf(feature("fighter_0", "Боевой стиль", "Выбор специализации боя; конкретный стиль будет назначаться отдельно."), feature("fighter_1", "Второе дыхание", "Бонусным действием можно восстановить 1d10 + уровень воина хитов.")),
        "monk" to listOf(feature("monk_0", "Защита без доспехов", "Без доспехов и щита КД равен 10 + модификаторы Ловкости и Мудрости."), feature("monk_1", "Боевые искусства", "Особые правила безоружных атак и монашеского оружия.")),
        "paladin" to listOf(feature("paladin_0", "Божественное чувство", "Позволяет обнаруживать определённых сверхъестественных существ."), feature("paladin_1", "Наложение рук", "Запас исцеления равен пяти хитам за уровень паладина.")),
        "ranger" to listOf(feature("ranger_0", "Избранный враг", "Специализация на определённых существах, их поиске и изучении."), feature("ranger_1", "Исследователь природы", "Преимущества путешествия в избранной местности.")),
        "rogue" to listOf(feature("rogue_0", "Компетентность", "Удваивает бонус мастерства для выбранных владений."), feature("rogue_1", "Скрытая атака", "При выполнении условий добавляет 1d6 урона один раз за ход."), feature("rogue_2", "Воровской жаргон", "Тайный способ общения плутов.")),
        "sorcerer" to listOf(feature("sorcerer_0", "Использование заклинаний", "Врождённая магия опирается на Харизму.")),
        "warlock" to listOf(feature("warlock_0", "Магия договора", "Заклинания используют Харизму; ячейки договора восстанавливаются после отдыха.")),
        "wizard" to listOf(feature("wizard_0", "Использование заклинаний", "Магия волшебника опирается на Интеллект и книгу заклинаний."), feature("wizard_1", "Магическое восстановление", "После короткого отдыха можно восстановить часть ячеек один раз в день."))
    )
    val subclasses = listOf(
        Subclass("barbarian_berserker", "barbarian", "Путь берсерка"),
        Subclass("barbarian_totem", "barbarian", "Путь тотемного воина"),
        Subclass("bard_lore", "bard", "Коллегия знаний"),
        Subclass("bard_valor", "bard", "Коллегия доблести"),
        Subclass("cleric_knowledge", "cleric", "Домен знаний"),
        Subclass("cleric_life", "cleric", "Домен жизни"),
        Subclass("cleric_light", "cleric", "Домен света"),
        Subclass("cleric_nature", "cleric", "Домен природы"),
        Subclass("cleric_tempest", "cleric", "Домен бури"),
        Subclass("cleric_trickery", "cleric", "Домен обмана"),
        Subclass("cleric_war", "cleric", "Домен войны"),
        Subclass("druid_land", "druid", "Круг земли"),
        Subclass("druid_moon", "druid", "Круг луны"),
        Subclass("fighter_champion", "fighter", "Чемпион"),
        Subclass("fighter_battle_master", "fighter", "Мастер боевых искусств"),
        Subclass("fighter_eldritch_knight", "fighter", "Мистический рыцарь"),
        Subclass("monk_open_hand", "monk", "Путь открытой ладони"),
        Subclass("monk_shadow", "monk", "Путь тени"),
        Subclass("monk_four_elements", "monk", "Путь четырёх стихий"),
        Subclass("paladin_devotion", "paladin", "Клятва преданности"),
        Subclass("paladin_ancients", "paladin", "Клятва древних"),
        Subclass("paladin_vengeance", "paladin", "Клятва мести"),
        Subclass("ranger_hunter", "ranger", "Охотник"),
        Subclass("ranger_beast_master", "ranger", "Повелитель зверей"),
        Subclass("rogue_thief", "rogue", "Вор"),
        Subclass("rogue_assassin", "rogue", "Убийца"),
        Subclass("rogue_arcane_trickster", "rogue", "Мистический ловкач"),
        Subclass("sorcerer_draconic", "sorcerer", "Драконья кровь"),
        Subclass("sorcerer_wild", "sorcerer", "Дикая магия"),
        Subclass("warlock_fiend", "warlock", "Исчадие"),
        Subclass("warlock_archfey", "warlock", "Архифея"),
        Subclass("warlock_great_old_one", "warlock", "Великий Древний"),
        Subclass("wizard_abjuration", "wizard", "Ограждение"),
        Subclass("wizard_conjuration", "wizard", "Вызов"),
        Subclass("wizard_divination", "wizard", "Прорицание"),
        Subclass("wizard_enchantment", "wizard", "Очарование"),
        Subclass("wizard_evocation", "wizard", "Воплощение"),
        Subclass("wizard_illusion", "wizard", "Иллюзия"),
        Subclass("wizard_necromancy", "wizard", "Некромантия"),
        Subclass("wizard_transmutation", "wizard", "Преобразование")
    )
    fun options(classId: String?) = subclasses.filter { it.classId == classId }
    fun find(classId: String?, id: String?) = options(classId).firstOrNull { it.id == id }
    fun features(classId: String?) = features[classId].orEmpty() + ClassProgressionCatalog.classFeatures(classId)
    fun allFeatures(classId: String?, subclassId: String?) =
        (features(classId) + ClassProgressionCatalog.subclassFeatures(classId, subclassId)).sortedBy { it.requiredLevel }
    fun valid(classId: String?, id: String?, level: Int): Boolean {
        val cls = classId?.let { GameCatalog.findClass(it) } ?: return false
        return if (level >= cls.subclassSelectionLevel) find(classId, id) != null else id == null
    }
}
