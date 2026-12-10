package com.cprietop.portaldex.data.cache

fun interface MonotonicClock {
    fun nowMillis(): Long
}
