package me.nicolas.adventofcode.year2022

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day21Test {
    private val test = """
root: pppw + sjmn
dbpl: 5
cczh: sllz + lgvd
zczc: 2
ptdq: humn - dvpt
dvpt: 3
lfqf: 4
humn: 5
ljgn: 2
sjmn: drzm * dbpl
sllz: 4
pppw: cczh / lfqf
lgvd: ljgn * ptdq
drzm: hmdt - zczc
hmdt: 32
    """.trimIndent()
    private val day = Day21(2022, 21, "Monkey Math", test.lines())

    @Test
    fun partOne() {
        assertEquals(152L, day.partOne())
    }

    @Test
    fun partTwo() {
        assertEquals(301L, day.partTwo())
    }
}
