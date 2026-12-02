package com.example.dndcharacter.domain.model

// Length-prefixed fields preserve arbitrary text, including newlines and delimiters.
data class PlayState(
    val armorClass: Int? = null,
    val temporaryHp: Int = 0,
    val inspiration: Int = 0,
    val gold: Long = 0,
    val inventory: String = "",
    val spells: String = "",
    val notes: String = "",
    val background: String = "",
    val initiative: Int? = null,
    val copper: Long = 0,
    val silver: Long = 0,
    val electrum: Long = 0,
    val platinum: Long = 0
) {
    fun encode(): String = listOf(armorClass?.toString().orEmpty(), temporaryHp.toString(),
        inspiration.toString(), gold.toString(), inventory, spells, notes, background, initiative?.toString().orEmpty(),
        copper.toString(), silver.toString(), electrum.toString(), platinum.toString())
        .joinToString("") { "${it.length}:$it" }
    companion object {
        fun decode(raw: String?): PlayState {
            if (raw.isNullOrEmpty()) return PlayState()
            return runCatching {
                var pos = 0
                val fields = buildList {
                    while (pos < raw.length) {
                    val end = raw.indexOf(':', pos)
                    require(end >= pos)
                    val length = raw.substring(pos, end).toInt()
                    pos = end + 1
                    require(length >= 0 && length <= raw.length - pos)
                    add(raw.substring(pos, pos + length)); pos += length
                    }
                }
                require(fields.size == 8 || fields.size == 13)
                PlayState(fields[0].toIntOrNull()?.coerceAtLeast(0), fields[1].toInt().coerceAtLeast(0),
                    fields[2].toIntOrNull()?.coerceAtLeast(0) ?: if (fields[2] == "true") 1 else 0,
                    fields[3].toLong().coerceAtLeast(0), fields[4], fields[5], fields[6], fields[7],
                    fields.getOrNull(8)?.toIntOrNull(),
                    fields.getOrNull(9)?.toLongOrNull()?.coerceAtLeast(0) ?: 0,
                    fields.getOrNull(10)?.toLongOrNull()?.coerceAtLeast(0) ?: 0,
                    fields.getOrNull(11)?.toLongOrNull()?.coerceAtLeast(0) ?: 0,
                    fields.getOrNull(12)?.toLongOrNull()?.coerceAtLeast(0) ?: 0)
            }.getOrDefault(PlayState())
        }
    }
}
