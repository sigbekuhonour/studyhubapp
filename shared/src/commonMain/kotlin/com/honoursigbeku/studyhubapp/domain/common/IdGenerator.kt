package com.honoursigbeku.studyhubapp.domain.common

import kotlin.uuid.Uuid

interface IdGenerator {
    fun generate(): String
}

class UuidIdGenerator : IdGenerator {
    override fun generate(): String = Uuid.random().toString()
}
