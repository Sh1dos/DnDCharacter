package com.example.dndcharacter.domain.rules

import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.data.catalog.GameCatalog

object ProficiencyRules {
    data class Skill(val id: String, val name: String, val ability: Ability)
    val skills = listOf(
        Skill("athletics", "Атлетика", Ability.STRENGTH), Skill("acrobatics", "Акробатика", Ability.DEXTERITY), Skill("sleight", "Ловкость рук", Ability.DEXTERITY), Skill("stealth", "Скрытность", Ability.DEXTERITY),
        Skill("arcana", "Магия", Ability.INTELLIGENCE), Skill("history", "История", Ability.INTELLIGENCE), Skill("investigation", "Расследование", Ability.INTELLIGENCE), Skill("nature", "Природа", Ability.INTELLIGENCE), Skill("religion", "Религия", Ability.INTELLIGENCE),
        Skill("animal", "Уход за животными", Ability.WISDOM), Skill("insight", "Проницательность", Ability.WISDOM), Skill("medicine", "Медицина", Ability.WISDOM), Skill("perception", "Внимательность", Ability.WISDOM), Skill("survival", "Выживание", Ability.WISDOM),
        Skill("deception", "Обман", Ability.CHARISMA), Skill("intimidation", "Запугивание", Ability.CHARISMA), Skill("performance", "Выступление", Ability.CHARISMA), Skill("persuasion", "Убеждение", Ability.CHARISMA))
    data class Choice(val count: Int, val ids: Set<String>)
    private fun choice(n: Int, ids: String) = Choice(n, ids.split(" ").toSet())
    fun classChoice(id: String?) = when(id) {
        "barbarian" -> choice(2,"animal athletics intimidation nature perception survival")
        "bard" -> Choice(3, skills.map { it.id }.toSet())
        "cleric" -> choice(2,"history insight medicine persuasion religion")
        "druid" -> choice(2,"arcana animal insight medicine nature perception religion survival")
        "fighter" -> choice(2,"acrobatics animal athletics history insight intimidation perception survival")
        "monk" -> choice(2,"acrobatics athletics history insight religion stealth")
        "paladin" -> choice(2,"athletics insight intimidation medicine persuasion religion")
        "ranger" -> choice(3,"animal athletics insight investigation nature perception stealth survival")
        "rogue" -> choice(4,"acrobatics athletics deception insight intimidation investigation perception performance persuasion sleight stealth")
        "sorcerer" -> choice(2,"arcana deception insight intimidation persuasion religion")
        "warlock" -> choice(2,"arcana deception history intimidation investigation nature religion")
        "wizard" -> choice(2,"arcana history insight investigation medicine religion")
        else -> Choice(0, emptySet())
    }
    fun racialFixed(id: String?) = when(id) { "elf" -> setOf("perception"); "half_orc" -> setOf("intimidation"); else -> emptySet() }
    fun racialCount(id: String?) = when(id) { "variant_human" -> 1; "half_elf" -> 2; else -> 0 }
    fun bonus(level: Int) = 2 + (level.coerceIn(1,20)-1)/4
    fun score(c: Character, a: Ability) = when(a) { Ability.STRENGTH -> c.strength; Ability.DEXTERITY -> c.dexterity; Ability.CONSTITUTION -> c.constitution; Ability.INTELLIGENCE -> c.intelligence; Ability.WISDOM -> c.wisdom; Ability.CHARISMA -> c.charisma }
    fun decode(raw: String?) = raw.orEmpty().split(",").filter { it.isNotBlank() }.toSet()
    fun encode(ids: Set<String>) = ids.sorted().joinToString(",")
    fun trained(c: Character) = racialFixed(c.raceId) + decode(c.skillIds)
    fun skillBonus(c: Character, skill: Skill): Int = AbilityRules.modifier(score(c, skill.ability)) + if(skill.id in trained(c)) bonus(c.level) else if(c.classId == "bard" && c.level >= 2) bonus(c.level)/2 else 0
    fun saveBonus(c: Character, a: Ability) = AbilityRules.modifier(score(c,a)) + if(a in GameCatalog.findClass(c.classId)?.savingThrows.orEmpty()) bonus(c.level) else 0
}
