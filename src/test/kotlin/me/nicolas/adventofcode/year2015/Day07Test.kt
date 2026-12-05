package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day07Test {
    private val day = Day07(2015, 7)

    @Test
    fun circuitExample() {
        val instructions = """
            123 -> x
            456 -> y
            x AND y -> d
            x OR y -> e
            x LSHIFT 2 -> f
            y RSHIFT 2 -> g
            NOT x -> h
            NOT y -> i
        """.trimIndent().lines()
        assertEquals(
            mapOf("d" to 72, "e" to 507, "f" to 492, "g" to 114, "h" to 65412, "i" to 65079, "x" to 123, "y" to 456),
            day.evaluateCircuit(instructions)
        )
    }
}
