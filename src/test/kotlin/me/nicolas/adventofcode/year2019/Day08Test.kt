package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.assertEquals

class Day08Test {
    @Test
    fun partOneExample() {
        val day = Day08(2019, 8, "Space Image Format", width = 3, height = 2)
        assertEquals(1, day.partOne("123456789012"))
    }

    @Test
    fun partTwoExample() {
        val day = Day08(2019, 8, "Space Image Format", width = 2, height = 2)
        val originalOut = System.out
        val output = ByteArrayOutputStream()
        try {
            PrintStream(output).use { captured ->
                System.setOut(captured)
                day.partTwo("0222112222120000")
            }
        } finally {
            System.setOut(originalOut)
        }
        assertEquals(" X\nX \n", output.toString().replace("\r\n", "\n"))
    }
}
