package me.nicolas.adventofcode.year2019

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class Day23Test {
    @Test
    fun packetRoutingExample() = runBlocking {
        val day = Day23(2019, 23)
        val droids = Array(50) { NIC(mutableMapOf()) }
        val nat = Channel<Pair<Long, Long>>(Channel.UNLIMITED)
        val scope = CoroutineScope(coroutineContext + Job())
        try {
            val router = with(day) { scope.router(droids, nat) }
            router.send(Triple(10L, 20L, 30L))
            withTimeout(1_000.milliseconds) {
                assertEquals(20L, droids[10].input.receive())
                assertEquals(30L, droids[10].input.receive())
            }
            assertTrue(droids[0].input.tryReceive().isFailure)
        } finally {
            scope.cancel()
        }
    }
}
