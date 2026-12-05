package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day13Test {
    private val day = Day13(2022, 13, "Distress Signal")
    private val test = """
[1,1,3,1,1]
[1,1,5,1,1]

[[1],[2,3,4]]
[[1],4]

[9]
[[8,7,6]]

[[4,4],4,4]
[[4,4],4,4,4]

[7,7,7,7]
[7,7,7]

[]
[3]

[[[]]]
[[]]

[1,[2,[3,[4,[5,6,7]]]],8,9]
[1,[2,[3,[4,[5,6,0]]]],8,9]
    """.trimIndent()

    @Test
    fun partOne() {
        assertEquals(13, day.partOne(test.lines()))
    }

    @Test
    fun partTwo() {
        assertEquals(140, day.partTwo(test.lines()))
    }
}
