package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class Day21Test {
    private val day = Day21(2015, 21)

    @Test
    fun battleExample() {
        val player = Day21.Character(8, 5, 5)
        val boss = Day21.Character(12, 7, 2)

        assertTrue(day.simulateBattle(player, boss))
        assertEquals(2, player.hitPoints)
        assertEquals(0, boss.hitPoints)
    }
}
