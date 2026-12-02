package com.example.dndcharacter.domain.model

import org.junit.Test
import org.junit.Assert.*

class CoinRulesTest {
    @Test fun oldStatePreserved() {
        val raw = listOf("15", "2", "true", "25", "bag", "spell", "note", "story").joinToString("") { "${it.length}:$it" }
        val s = PlayState.decode(raw)
        assertEquals(1, s.inspiration)
        assertEquals(25L, s.gold)
        assertEquals("bag", s.inventory)
        assertEquals(s, PlayState.decode(s.encode()))
    }
    @Test fun silverExchange() {
        val s = CoinRules.receive(PlayState(), CoinRules.Coin.SILVER, 137, true)
        assertEquals(13L, s.gold)
        assertEquals(7L, s.silver)
        assertEquals(0L, s.platinum)
        val p = CoinRules.normalize(s, true)
        assertEquals(1L, p.platinum)
        assertEquals(3L, p.gold)
    }
    @Test fun newStateRoundTrip() {
        val s = PlayState(inspiration = 12, initiative = -3, copper = 4, silver = 7, electrum = 1, gold = 33, platinum = 2)
        assertEquals(s, PlayState.decode(s.encode()))
    }
}
