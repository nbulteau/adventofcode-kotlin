package me.nicolas.adventofcode.year2026

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class Day04Test {
    private val day = Day04(2026, 4, "Perilous Pier")


    @Test
    fun partOneSumsTheMinimumInstructionsForAllBarcodes() {
        val example = """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """.trimIndent()

        assertEquals(16, day.partOne(example))
    }

    @Test
    fun partOneFindsTheMinimumInstructionsForEachExampleBarcode() {
        val barcodes = listOf(
            "rgbrgbrgbr" to 3,
            "?rv" to 2,
            "o??v???y" to 5,
            "??bg?v??" to 4,
            "??b?????" to 1,
            "???" to 1,
        )

        for ((barcode, expected) in barcodes) {
            assertEquals(expected, day.partOne(barcode), barcode)
        }
    }

    @Test
    fun partTwo() {
        val example = """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
        """.trimIndent()

        assertEquals(16, day.partTwo(example))
    }
}
