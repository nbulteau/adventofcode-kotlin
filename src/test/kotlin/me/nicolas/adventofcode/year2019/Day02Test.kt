package me.nicolas.adventofcode.year2019

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day02Test {
    private val day = Day02(2019, 2)
    private val training = "1,9,10,3,2,3,11,0,99,30,40,50"

    @Test
    fun partOneRunsTheTrainingProgramWithItsExampleNounAndVerb() {
        assertEquals(3500, day.partOne(training, noun = 9, verb = 10))
    }
}
