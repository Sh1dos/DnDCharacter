package com.example.dndcharacter.domain.model

object MasterActions {
    val labels = linkedMapOf("heal" to "Лечение", "damage" to "Урон", "xp" to "Опыт", "gold" to "Золотые монеты", "coins" to "Монеты", "item" to "Предмет", "inspiration" to "Вдохновение")
    val currencies = listOf(CoinRules.Coin.PLATINUM, CoinRules.Coin.GOLD, CoinRules.Coin.SILVER, CoinRules.Coin.COPPER)
    fun amounts(value: String): List<Long>? {
        val parts = value.split(',')
        if (parts.size != 4 || parts.any { !it.matches(Regex("0|[1-9][0-9]{0,5}|1000000")) }) return null
        return parts.map { it.toLong() }.takeIf { it.any { n -> n > 0 } }
    }
    fun describe(kind: String, value: String): String = when(kind) {
        "coins" -> amounts(value)?.zip(currencies)?.filter { it.first > 0 }?.joinToString(", ") { "${it.first} ${it.second.label}" } ?: value
        "inspiration" -> "Выдано"
        "heal", "damage" -> "$value HP"
        "xp" -> "$value XP"
        else -> value
    }
    fun valid(kind: String, value: String): Boolean = if (kind == "coins") amounts(value) != null else if (kind == "item") value.isNotBlank() && value.length <= 200 && !value.contains('\n') && !value.contains('\r') else kind in labels && (value.toIntOrNull() ?: 0) in 1..1000000
    fun apply(c: Character, kind: String, value: String): Character {
        require(valid(kind, value))
        val s = PlayState.decode(c.playState)
        val n = value.toIntOrNull() ?: 0
        return when(kind) {
            "heal" -> c.copy(currentHp = PlayActions.heal(c.currentHp,c.maxHp,n))
            "damage" -> PlayActions.damage(c.currentHp,s.temporaryHp,n).let { c.copy(currentHp=it.hp,playState=s.copy(temporaryHp=it.temporary).encode()) }
            "xp" -> PlayActions.advance(c,n)
            "coins" -> c.copy(playState=amounts(value)!!.zip(currencies).fold(s) { state, (amount, coin) -> CoinRules.receive(state,coin,amount,false) }.let { CoinRules.normalize(it, platinum = true) }.encode())
            "gold" -> c.copy(playState=CoinRules.receive(s,CoinRules.Coin.GOLD,n.toLong(),true).let { CoinRules.normalize(it, platinum = true) }.encode())
            "item" -> c.copy(playState=s.copy(inventory=listOf(s.inventory,value).filter { it.isNotBlank() }.joinToString("\n")).encode())
            "inspiration" -> c.copy(playState=s.copy(inspiration=(s.inspiration.toLong()+n).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()).encode())
            else -> error("Unknown action")
        }
    }
}
