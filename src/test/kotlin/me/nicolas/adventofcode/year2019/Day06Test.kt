package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day06Test {
    private val day = Day06(2019, 6)
    private val test = """
COM)B
B)C
C)D
D)E
E)F
B)G
G)H
D)I
E)J
J)K
K)L
    """.trimIndent()

    @Test
    fun partOneCountsDirectAndIndirectOrbits() {
        assertEquals(42, day.partOne(test))
        assertEquals(42, day.partOneBis(test))
    }

    @Test
    fun partTwoCountsOrbitalTransfers() {
        assertEquals(4, day.partTwo(transferExample))
    }

    private val transferExample = """
        COM)B
        B)C
        C)D
        D)E
        E)F
        B)G
        G)H
        D)I
        E)J
        J)K
        K)L
        K)YOU
        I)SAN
    """.trimIndent()
}
