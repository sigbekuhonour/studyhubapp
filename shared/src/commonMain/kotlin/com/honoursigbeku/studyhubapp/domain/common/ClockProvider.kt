package com.honoursigbeku.studyhubapp.domain.common

import kotlin.time.Clock
import kotlin.time.Instant

interface ClockProvider {
    fun now(): Instant
}

class SystemClockProvider : ClockProvider {
    override fun now(): Instant = Clock.System.now()
}
