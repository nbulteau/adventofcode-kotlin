package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day06Test {
    private val day = Day06(2022, 6, "Tuning Trouble")
    private val test = """
nznrnfrfntjfmvfwmzdfjlvtqnbhcprsg
    """.trimIndent()

    @Test
    fun findsThePacketAndMessageMarkers() {
        assertEquals(10, day.solve(4, test))
        assertEquals(29, day.solve(14, test))
    }
}
