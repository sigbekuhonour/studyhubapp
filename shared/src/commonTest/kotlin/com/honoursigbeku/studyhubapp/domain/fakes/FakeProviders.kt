package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import kotlin.time.Duration
import kotlin.time.Instant

class FixedClockProvider(var currentInstant: Instant = Instant.fromEpochMilliseconds(1_000_000)) : ClockProvider {
    override fun now(): Instant = currentInstant

    fun advanceBy(duration: Duration) {
        currentInstant += duration
    }
}

class SequentialIdGenerator(private val prefix: String = "id") : IdGenerator {
    private var counter = 0

    override fun generate(): String {
        counter += 1
        return "$prefix-$counter"
    }
}
