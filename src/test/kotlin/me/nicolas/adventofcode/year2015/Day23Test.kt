package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day23Test {
    private val day = Day23(2015, 23)

    @Test
    fun programExample() {
        val instructions = """
            inc a
            jio a, +2
            tpl a
            inc a
        """.trimIndent().lines()
        val registers = mutableMapOf("a" to 0, "b" to 0)

        day.executeInstructions(instructions, registers)
        assertEquals(mapOf("a" to 2, "b" to 0), registers)
    }
}
