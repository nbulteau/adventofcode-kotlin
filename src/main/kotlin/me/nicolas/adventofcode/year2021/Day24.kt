package me.nicolas.adventofcode.year2021

import me.nicolas.adventofcode.utils.AdventOfCodeDay
import me.nicolas.adventofcode.utils.prettyPrintPartOne
import me.nicolas.adventofcode.utils.prettyPrintPartTwo
import me.nicolas.adventofcode.utils.readFileDirectlyAsText
import kotlin.math.pow

/**
 *
 * It repeats the same instruction block (pattern of 18 lines) 14 times with each input.
 *
 * inp w
 * ---
 * w = input[index]
 * ---
 * mul x 0
 * add x z
 * mod x 26
 * ---
 * x = z % 26
 * ---
 * div z 1
 * ---
 * z /= {a=1}
 * ---
 * add x 15
 * eql x w
 * eql x 0
 * ---
 * x = if ((x + {b=15}) == w) 0 else 1
 * ---
 * mul y 0
 * add y 25
 * mul y x
 * add y 1
 * mul z y
 * ---
 * z *= (25 * x + 1)
 * ---
 * mul y 0
 * add y w
 * add y 9
 * mul y x
 * add z y
 * ---
 * z += (w + {c=9}) * x
 * ---
 *
 * If we group instructions
 * ---
 * x = if ((z % 26 + {b}) == w) 0 else 1
 * z /= {a}
 * z *= (25 * x + 1)
 * z += (w + {c}) * x
 * ---
 */

// https://adventofcode.com/2021/day/24
fun main() {
    val data = readFileDirectlyAsText("/year2021/day24/data.txt")
    val day = Day24(2021, 24)
    prettyPrintPartOne { day.partOne(data) }
    prettyPrintPartTwo { day.partTwo(data) }
}

class Day24(year: Int, day: Int, title: String = "Arithmetic Logic Unit") : AdventOfCodeDay(year, day, title) {
    companion object {
        private const val blockSize = 18
        private const val nbDigits = 14
    }

    fun partOne(data: String): Long {
        val inputs = data.split("\n")

        val blocks = parseInput(inputs)
        val nomad = Nomad(blocks)

        return nomad.search(9 downTo 1)
    }

    fun partTwo(data: String): Long {
        val inputs = data.split("\n")

        val blocks = parseInput(inputs)
        val nomad = Nomad(blocks)

        return nomad.search(1..9)
    }

    internal fun executeProgram(program: String, input: List<Long>): Map<Char, Long> {
        val registers = mutableMapOf('w' to 0L, 'x' to 0L, 'y' to 0L, 'z' to 0L)
        val inputValues = input.iterator()

        fun valueOf(operand: String): Long =
            operand.singleOrNull()?.let { registers[it] } ?: operand.toLong()

        for (line in program.lineSequence().filter { it.isNotBlank() }) {
            val instruction = line.trim().split(Regex("\\s+"))
            val operation = instruction[0]
            val register = instruction[1].single()
            val operand = instruction.getOrNull(2)

            if (operation == "inp") {
                registers[register] = inputValues.next()
                continue
            }

            val left = registers.getValue(register)
            val right = valueOf(checkNotNull(operand))
            registers[register] = when (operation) {
                "add" -> left + right
                "mul" -> left * right
                "div" -> left / right
                "mod" -> left % right
                "eql" -> if (left == right) 1L else 0L
                else -> throw IllegalArgumentException("Unsupported ALU operation: $operation")
            }
        }

        return registers
    }

    data class Block(private val a: Int, private val b: Int, private val c: Int) {

        /**
         * x = if ((z % 26 + {b}) == w) 0 else 1
         * z /= {a}
         * z *= (25 * x + 1)
         * z += (w + {c}) * x
         */
        fun processBlock(w: Long, z: Long): Long {
            val x = if ((z % 26 + this.b) == w) 0 else 1
            var toReturn = z / this.a
            toReturn *= (25 * x + 1)
            toReturn += (w + this.c) * x

            return toReturn
        }

        fun processBlockV2(w: Long, z: Long): Long =
            if (z % 26 + this.b == w) {
                z / this.a
            } else {
                ((z / this.a) * 26) + w + this.c
            }
    }

    fun parseInput(input: List<String>): List<Block> {

        return input.windowed(blockSize, blockSize).map { lines ->
            Block(
                lines[4].split(" ").last().toInt(),
                lines[5].split(" ").last().toInt(),
                lines[15].split(" ").last().toInt()
            )
        }
    }

    class Nomad(private val blocks: List<Block>) {

        private val cache: Array<MutableSet<Long>> = Array(nbDigits) { mutableSetOf() }

        fun search(digits: IntProgression, index: Int = 0, z: Long = 0): Long {
            if (index == blocks.size) {
                return if (z == 0L) 0L else -1L
            }
            if (cache[index].contains(z)) {
                return -1L
            }
            for (w in digits) {
                val newZ = blocks[index].processBlockV2(w.toLong(), z)
                val output = search(digits, index + 1, newZ)
                if (output != -1L) {
                    return w * 10.toDouble().pow(nbDigits - index - 1).toLong() + output
                }
            }

            cache[index].add(z)
            return -1L
        }
    }
}