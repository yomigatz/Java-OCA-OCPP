package com.chargetime.ocpp.utilities

import java.time.Duration
import java.util.Locale
import java.util.concurrent.TimeUnit

/*
* Copyright (C) 2014 The Guava Authors
*
* Modified by Evgeny Pakhomov <eugene.pakhomov@ubitricity.com>
*
* Changes:
*  * Cut Guava specific annotations
*  * Ticker dependency removed and abstraction and default implementation moved to this class
*  * Platform dependency removed and formatCompact4Digits method moved to this class
*  * Preconditions dependency removed and checkState method moved to this class
*  * References to Guava versions in methods JavaDoc are cut as it won't be relevant
*
* Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
* in compliance with the License. You may obtain a copy of the License at
*
* http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software distributed under the License
* is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
* or implied. See the License for the specific language governing permissions and limitations under
* the License.
*/

/**
 * Stopwatch implementation. Cut version from Guava (needed to minimize dependency tree for client).
 */
class Stopwatch(private val ticker: Ticker) {
    /**
     * Returns `true` if [.start] has been called on this stopwatch, and [.stop]
     * has not been called since the last call to `start()`.
     * 
     * @return `true` if [.start] has been called on this stopwatch, and [.stop]
     * has not been called since the last call to `start()`.
     */
    var isRunning: Boolean = false
        private set
    private var elapsedNanos: Long = 0
    private var startTick: Long = 0

    private constructor() : this(Ticker { System.nanoTime() })

    fun interface Ticker {
        fun read(): Long
    }

    /**
     * Starts the stopwatch.
     * 
     * @return this `Stopwatch` instance
     * @throws IllegalStateException if the stopwatch is already running.
     */
    fun start(): Stopwatch {
        checkState(false)

        isRunning = true
        startTick = ticker.read()
        return this
    }

    /**
     * Stops the stopwatch. Future reads will return the fixed duration that had elapsed up to this
     * point.
     * 
     * @return this `Stopwatch` instance
     * @throws IllegalStateException if the stopwatch is already stopped.
     */
    fun stop(): Stopwatch {
        checkState(true)

        val tick = ticker.read()
        isRunning = false
        elapsedNanos += tick - startTick
        return this
    }

    /**
     * Sets the elapsed time for this stopwatch to zero, and places it in a stopped state.
     * 
     * @return this `Stopwatch` instance
     */
    fun reset(): Stopwatch {
        elapsedNanos = 0
        isRunning = false
        return this
    }

    private fun elapsedNanos(): Long {
        return if (isRunning) ticker.read() - startTick + elapsedNanos else elapsedNanos
    }

    /**
     * Returns the current elapsed time shown on this stopwatch, expressed in the desired time unit,
     * with any fraction rounded down.
     * 
     * 
     * **Note:** the overhead of measurement can be more than a microsecond, so it is generally
     * not useful to specify [TimeUnit.NANOSECONDS] precision here.
     * 
     * 
     * It is generally not a good idea to use an ambiguous, unitless `long` to represent
     * elapsed time. Therefore, we recommend using [.elapsed] instead, which returns a
     * strongly-typed [Duration] instance.
     * 
     * @param desiredUnit the desired time unit
     * @return the current elapsed time shown on this stopwatch
     */
    fun elapsed(desiredUnit: TimeUnit): Long {
        return desiredUnit.convert(elapsedNanos(), TimeUnit.NANOSECONDS)
    }

    /**
     * Returns the current elapsed time shown on this stopwatch as a [Duration]. Unlike [ ][.elapsed], this method does not lose any precision due to rounding.
     * 
     * @return the current elapsed time shown on this stopwatch as a [Duration].
     */
    fun elapsed(): Duration? {
        return Duration.ofNanos(elapsedNanos())
    }

    /** Returns a string representation of the current elapsed time.  */
    override fun toString(): String {
        val nanos = elapsedNanos()

        val unit: TimeUnit = chooseUnit(nanos)
        val value = nanos.toDouble() / TimeUnit.NANOSECONDS.convert(1, unit)

        return formatCompact4Digits(value) + " " + abbreviate(unit)
    }

    private fun checkState(stateExpectation: Boolean) {
        check(isRunning == stateExpectation) { "This stopwatch is already " + (if (isRunning) "running" else "stopped") }
    }

    companion object {
        /**
         * Creates (but does not start) a new stopwatch using [System.nanoTime] as its time source.
         * 
         * @return the new stopwatch (not started)
         */
        fun createUnstarted(): Stopwatch {
            return Stopwatch()
        }

        /**
         * Creates (and starts) a new stopwatch using [System.nanoTime] as its time source.
         * 
         * @return the new stopwatch (started)
         */
        fun createStarted(): Stopwatch {
            return Stopwatch().start()
        }

        private fun chooseUnit(nanos: Long): TimeUnit {
            if (TimeUnit.DAYS.convert(nanos, TimeUnit.NANOSECONDS) > 0) {
                return TimeUnit.DAYS
            }
            if (TimeUnit.HOURS.convert(nanos, TimeUnit.NANOSECONDS) > 0) {
                return TimeUnit.HOURS
            }
            if (TimeUnit.MINUTES.convert(nanos, TimeUnit.NANOSECONDS) > 0) {
                return TimeUnit.MINUTES
            }
            if (TimeUnit.SECONDS.convert(nanos, TimeUnit.NANOSECONDS) > 0) {
                return TimeUnit.SECONDS
            }
            if (TimeUnit.MILLISECONDS.convert(nanos, TimeUnit.NANOSECONDS) > 0) {
                return TimeUnit.MILLISECONDS
            }
            if (TimeUnit.MICROSECONDS.convert(nanos, TimeUnit.NANOSECONDS) > 0) {
                return TimeUnit.MICROSECONDS
            }
            return TimeUnit.NANOSECONDS
        }

        private fun abbreviate(unit: TimeUnit): String {
            when (unit) {
                TimeUnit.NANOSECONDS -> return "ns"
                TimeUnit.MICROSECONDS -> return "\u03bcs" // μs
                TimeUnit.MILLISECONDS -> return "ms"
                TimeUnit.SECONDS -> return "s"
                TimeUnit.MINUTES -> return "min"
                TimeUnit.HOURS -> return "h"
                TimeUnit.DAYS -> return "d"
                else -> throw AssertionError()
            }
        }

        private fun formatCompact4Digits(value: Double): String {
            return String.format(Locale.ROOT, "%.4g", value)
        }
    }
}
