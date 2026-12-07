package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day07Test {
    private val day = Day07(2026, 7)

    @Test
    fun partOneFindsTheShovelInTheExample() {
        val instructions = """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """.trimIndent()

        assertEquals(10185 to 13797, day.partOne(instructions))
    }

    @Test
    fun partOneUsingZ3FindsTheShovelInTheExample() {
        val instructions = """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """.trimIndent()

        assertEquals(10185 to 13797, day.partOneUsingZ3(instructions))
    }

    @Test
    fun partTwoLocatesXByWorkingBackwardsFromKnownLocations() {
        val instructions = """
            P is +3,-2 from X
            P is at 13,8
        """.trimIndent()

        assertEquals(10 to 10, day.partTwo(instructions))
    }

    @Test
    fun partTwoSolvesInstructionsSimultaneously() {
        // Neither M's midpoint nor Y's offset alone determines X; together they do.
        val instructions = """
            M is between X and Y
            Y is +2,+4 from X
            M is at 10,10
        """.trimIndent()

        assertEquals(9 to 8, day.partTwo(instructions))
    }

    @Test
    fun partTwoToleratesUnrelatedHalfIntegerLocations() {
        val instructions = """
            P is +1,+1 from X
            P is at 5,5
            HALF is between P and Q
            Q is at 6,6
        """.trimIndent()

        assertEquals(4 to 4, day.partTwo(instructions))
    }
}
