package com.example.dndcharacter.domain.model

enum class FeatureSource(val title: String) {
    RACE("Раса"),
    SUBRACE("Подраса"),
    CLASS("Класс"),
    SUBCLASS("Подкласс"),
    BACKGROUND("Предыстория"),
    FEAT("Черта")
}

enum class FeatureType(val title: String) {
    PASSIVE("Пассивная"),
    ACTIVE("Активная"),
    SPELL("Магическая"),
    PROFICIENCY("Владение")
}

data class Feature(
    val id: String,
    val name: String,
    val description: String,
    val source: FeatureSource,
    val type: FeatureType = FeatureType.PASSIVE,
    val requiredLevel: Int = 1,
    val replaces: Set<String> = emptySet()
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
        require(requiredLevel in 1..20)
    }
}
