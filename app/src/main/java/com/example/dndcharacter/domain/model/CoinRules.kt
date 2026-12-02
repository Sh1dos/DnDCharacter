package com.example.dndcharacter.domain.model

object CoinRules {
    enum class Coin(val label: String, val copperValue: Long) {
        COPPER("мм", 1),
        SILVER("см", 100),
        GOLD("зм", 10000),
        PLATINUM("пм", 1000000)
    }
    fun balance(s: PlayState, coin: Coin): Long = when (coin) {
        Coin.COPPER -> s.copper; Coin.SILVER -> s.silver
        Coin.GOLD -> s.gold; Coin.PLATINUM -> s.platinum
    }
    fun set(s: PlayState, coin: Coin, n: Long): PlayState = when (coin) {
        Coin.COPPER -> s.copy(copper = n); Coin.SILVER -> s.copy(silver = n)
        Coin.GOLD -> s.copy(gold = n)
        Coin.PLATINUM -> s.copy(platinum = n)
    }
    fun withoutElectrum(s: PlayState): PlayState = s.copy(silver = Math.addExact(s.silver, Math.multiplyExact(s.electrum, 5L)), electrum = 0)
    // Convert copper to silver, silver/electrum to gold, gold to platinum only on request.
    fun normalize(s: PlayState, platinum: Boolean = false): PlayState {
        val silver = Math.addExact(
            withoutElectrum(s).silver, s.copper / 100
        )
        val gold = Math.addExact(s.gold, silver / 100)

        return s.copy(
            copper = s.copper % 100,
            silver = silver % 100,
            electrum = 0,
            gold = if (platinum) gold % 100 else gold,
            platinum = if (platinum)
                Math.addExact(s.platinum, gold / 100)
            else s.platinum
        )
    }
    fun receive(s: PlayState, coin: Coin, amount: Long, convert: Boolean): PlayState {
        require(amount >= 0)
        val next = set(s, coin, Math.addExact(balance(s, coin), amount))
        return if (convert) normalize(next) else next
    }
}
