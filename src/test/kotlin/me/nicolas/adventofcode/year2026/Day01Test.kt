package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day01Test {
    private val day = Day01(2026, 1)
    
    val test = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(186276, day.partOne(test))
    }

    @Test
    fun partTwo() {
        assertEquals(193050, day.partTwo(test))
    }
}