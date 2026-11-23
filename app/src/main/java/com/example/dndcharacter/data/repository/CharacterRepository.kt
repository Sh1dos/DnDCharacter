
package com.example.dndcharacter.data.repository

import com.example.dndcharacter.data.local.dao.CharacterDao
import com.example.dndcharacter.data.local.entity.CharacterEntity
import com.example.dndcharacter.domain.model.Character
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CharacterRepository(
    private val dao: CharacterDao
) {

    val characters: Flow<List<Character>> =
        dao.getAllCharacters().map { entities ->
            entities.map { it.toModel() }
        }

    suspend fun save(character: Character) {
        val entity = character.toEntity()

        if (character.id == 0L) {
            dao.insertCharacter(entity)
        } else {
            dao.updateCharacter(entity)
        }
    }

    suspend fun delete(character: Character) {
        dao.deleteCharacter(character.toEntity())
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
    maxHp = maxHp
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
    maxHp = maxHp
)
