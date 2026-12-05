package me.nicolas.adventofcode.year2015

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day10Test {
    private val day = Day10(2015, 10)

    @Test
    fun lookAndSayExamples() {
        assertEquals("11", day.lookAndSay("1"))
        assertEquals("21", day.lookAndSay("11"))
        assertEquals("1211", day.lookAndSay("21"))
        assertEquals("111221", day.lookAndSay("1211"))
        assertEquals("312211", day.lookAndSay("111221"))
        assertEquals("1221", day.lookAndSay("211"))
    }
}
