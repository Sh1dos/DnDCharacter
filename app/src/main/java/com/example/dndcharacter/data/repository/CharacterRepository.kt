
package com.example.dndcharacter.data.repository

import com.example.dndcharacter.data.local.dao.CharacterDao
import com.example.dndcharacter.data.local.entity.CharacterEntity
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.data.local.entity.CharacterUpdate
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CharacterRepository(
    private val dao: CharacterDao
) {

    private val playLock = kotlinx.coroutines.sync.Mutex()
    val characters: Flow<List<Character>> =
        dao.getAllCharacters().map { entities ->
            entities.map { it.toModel() }
        }


    suspend fun save(character: Character): Long {
        return if (character.id == 0L) {
            dao.insertCharacter(character.toEntity())
        } else {
            dao.updateCharacter(character.toUpdate())
            character.id
        }
    }


    suspend fun updatePlay(id: Long, hp: Int, xp: Int, state: String, level: Int, maximum: Int) {
        playLock.withLock { dao.updatePlay(id, hp, xp, state, level, maximum) }
    }

    suspend fun updateJournal(id: Long, text: String) = dao.updateJournal(id, text)

    suspend fun applyMasterAction(id: Long, receipt: String, kind: String, value: String): Boolean = playLock.withLock {
        val row = dao.getCharacterById(id) ?: return@withLock false
        if (receipt in row.appliedActions.lineSequence()) return@withLock false
        val next = com.example.dndcharacter.domain.model.MasterActions.apply(row.toModel(), kind, value)
        dao.applyAction(id, next.currentHp, next.maxHp, next.level, next.experience, next.playState.orEmpty(), row.appliedActions + receipt + "\n")
        true
    }

    suspend fun delete(character: Character) {
        dao.deleteCharacter(character.toEntity())
    }

    val recentlyViewed: Flow<List<Character>> =
        dao.getRecentlyViewed().map { entities ->
            entities.map { it.toModel() }
        }

    suspend fun markAsViewed(id: Long) {
        dao.markAsViewed(id, System.currentTimeMillis())
    }
}

private fun CharacterEntity.toModel() = Character(
    id = id,
    name = name,
    raceId = raceId,
    classId = classId,
    level = level,
    experience = experience,
    strength = strength,
    dexterity = dexterity,
    constitution = constitution,
    intelligence = intelligence,
    wisdom = wisdom,
    charisma = charisma,
    currentHp = currentHp,
    maxHp = maxHp,

    subraceId = subraceId,

    racialStrengthBonus = racialStrengthBonus,
    racialDexterityBonus = racialDexterityBonus,
    racialConstitutionBonus = racialConstitutionBonus,
    racialIntelligenceBonus = racialIntelligenceBonus,
    racialWisdomBonus = racialWisdomBonus,
    racialCharismaBonus = racialCharismaBonus,
    extraLanguageIds = extraLanguageIds,
    dragonAncestryId = dragonAncestryId,
    subclassId = subclassId,
    fightingStyleId = fightingStyleId,
    classChoiceIds = classChoiceIds,
    skillIds = skillIds,
    featId = featId,
    playState = playState, journal = journal
)

private fun Character.toEntity() = CharacterEntity(
    id = id,
    name = name,
    raceId = raceId,
    classId = classId,
    level = level,
    experience = experience,
    strength = strength,
    dexterity = dexterity,
    constitution = constitution,
    intelligence = intelligence,
    wisdom = wisdom,
    charisma = charisma,
    currentHp = currentHp,
    maxHp = maxHp,

    subraceId = subraceId,

    racialStrengthBonus = racialStrengthBonus,
    racialDexterityBonus = racialDexterityBonus,
    racialConstitutionBonus = racialConstitutionBonus,
    racialIntelligenceBonus = racialIntelligenceBonus,
    racialWisdomBonus = racialWisdomBonus,
    racialCharismaBonus = racialCharismaBonus,
    extraLanguageIds = extraLanguageIds,
    dragonAncestryId = dragonAncestryId,
    subclassId = subclassId,
    fightingStyleId = fightingStyleId,
    classChoiceIds = classChoiceIds,
    skillIds = skillIds,
    featId = featId,
    playState = playState
)

private fun Character.toUpdate() = CharacterUpdate(
    id = id,
    name = name,
    raceId = raceId,
    classId = classId,
    level = level,
    experience = experience,
    strength = strength,
    dexterity = dexterity,
    constitution = constitution,
    intelligence = intelligence,
    wisdom = wisdom,
    charisma = charisma,
    currentHp = currentHp,
    maxHp = maxHp,

    subraceId = subraceId,

    racialStrengthBonus = racialStrengthBonus,
    racialDexterityBonus = racialDexterityBonus,
    racialConstitutionBonus = racialConstitutionBonus,
    racialIntelligenceBonus = racialIntelligenceBonus,
    racialWisdomBonus = racialWisdomBonus,
    racialCharismaBonus = racialCharismaBonus,
    extraLanguageIds = extraLanguageIds,
    dragonAncestryId = dragonAncestryId,
    subclassId = subclassId,
    fightingStyleId = fightingStyleId,
    classChoiceIds = classChoiceIds,
    skillIds = skillIds,
    featId = featId,
    playState = playState
)
