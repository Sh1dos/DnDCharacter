package com.example.dndcharacter.domain.model

object PlayActions {
    data class Health(val hp: Int, val temporary: Int)
    fun damage(hp: Int, temporary: Int, amount: Int): Health {
        require(hp >= 0 && temporary >= 0 && amount >= 0)
        val absorbed = minOf(temporary, amount)
        return Health((hp - (amount - absorbed)).coerceAtLeast(0), temporary - absorbed)
    }
    fun heal(hp: Int, maximum: Int, amount: Int): Int {
        require(maximum >= 0 && amount >= 0)
        return (hp.coerceIn(0, maximum).toLong() + amount).coerceAtMost(maximum.toLong()).toInt()
    }
    fun addExperience(current: Int, amount: Int): Int {
        require(current >= 0 && amount >= 0)
        return (current.toLong() + amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }
    private val thresholds = intArrayOf(0,300,900,2700,6500,14000,23000,34000,48000,64000,85000,100000,120000,140000,165000,195000,225000,265000,305000,355000)
    fun levelFor(xp: Int): Int = thresholds.count { xp >= it }.coerceAtLeast(1)
    fun nextThreshold(level: Int): Int? = thresholds.getOrNull(level)
    fun advance(character: Character, amount: Int): Character {
        val xp = addExperience(character.experience, amount)
        val level = maxOf(character.level, levelFor(xp))
        val die = com.example.dndcharacter.data.catalog.GameCatalog.findClass(character.classId)?.hitDie ?: return character.copy(experience = xp)
        val bonus = (if (character.subraceId == "hill_dwarf") 1 else 0) + (if (character.featId == "tough") 2 else 0) + (if (character.subclassId == "sorcerer_draconic") 1 else 0)
        val increase = (level - character.level) * (com.example.dndcharacter.domain.rules.HealthRules.fixedLevelIncrease(die, character.constitution) + bonus)
        val maximum = (character.maxHp.toLong() + increase).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        return character.copy(experience = xp, level = level, maxHp = maximum, currentHp = if (level > character.level) maximum else character.currentHp)
    }
}
