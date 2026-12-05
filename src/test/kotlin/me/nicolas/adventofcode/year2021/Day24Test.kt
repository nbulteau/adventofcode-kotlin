package me.nicolas.adventofcode.year2021

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day24Test {
    private val day = Day24(2021, 24)
    private val training = """
        inp w
        add z w
        mod z 2
        div w 2
        add y w
        mod y 2
        div w 2
        add x w
        mod x 2
        div w 2
        mod w 2
    """.trimIndent()

    @Test
    fun trainingProgramConvertsInputToBinaryDigits() {
        assertEquals(
            mapOf('w' to 1L, 'x' to 0L, 'y' to 0L, 'z' to 1L),
            day.executeProgram(training, listOf(9L)),
        )
    }
}
