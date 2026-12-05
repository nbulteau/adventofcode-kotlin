package me.nicolas.adventofcode.year2019

import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals

class Day09Test {
    private val testProgram = "1102,34915192,34915192,7,4,7,99,0"
    @Test
    fun partOneOutputsTheSixteenDigitDiagnosticCode() {
        assertEquals(1_219_070_632_396_864L, Day09(testProgram).partOne())
    }

    @Test
    fun partTwoOutputsTheSixteenDigitDiagnosticCode() {
        assertEquals(1_219_070_632_396_864L, Day09(testProgram).partTwo())
    }

    @Test
    fun `test quine program`() {
        val program = "109,1,204,-1,1001,100,1,100,1008,100,16,101,1006,101,0,99"
        val intCodeProgram = IntCodeProgram(program.split(",").map { it.toLong() })
        val output = intCodeProgram.execute(mutableListOf())

        assertEquals(program.split(",").map { it.toLong() }, output)
    }

    @Test
    fun `test 16-digit number`() {
        val intCodeProgram = IntCodeProgram(testProgram.split(",").map { it.toLong() })
        val output = intCodeProgram.execute(mutableListOf())

        assertTrue(output[0] >= 1_000_000_000_000_000L)
        assertTrue(output[0] < 10_000_000_000_000_000L)
    }

    @Test
    fun `test large number output`() {
        val program = "104,1125899906842624,99"
        val intCodeProgram = IntCodeProgram(program.split(",").map { it.toLong() })
        val output = intCodeProgram.execute(mutableListOf())

        assertEquals(1125899906842624L, output[0])
    }

    @Test
    fun `solve part 1`() {
        val day = Day09(readFileDirectlyAsText("/year2019/day09/data.txt"))
        assertTrue(day.partOne() > 0)
    }

    @Test
    fun `solve part 2`() {
        val day = Day09(readFileDirectlyAsText("/year2019/day09/data.txt"))
        assertTrue(day.partTwo() > 0)
    }
}
