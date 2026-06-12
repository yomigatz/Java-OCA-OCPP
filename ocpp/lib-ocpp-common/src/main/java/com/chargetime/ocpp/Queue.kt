package com.chargetime.ocpp

import com.chargetime.ocpp.model.Request
import com.chargetime.ocpp.utilities.MoreObjects
import com.chargetime.ocpp.utilities.Stopwatch
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.Optional
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/*
ChargeTime.eu - Java-OCA-OCPP
Copyright (C) 2015-2016 Thomas Volden <tv@chargetime.eu>

MIT License

Copyright (c) 2016-2018 Thomas Volden

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
*/
/** Class to store and restore requests based on a unique id.  */
class Queue {
    private val requestQueue: MutableMap<String, Request>

    init {
        requestQueue = ConcurrentHashMap<String, Request>(REQUEST_QUEUE_INITIAL_CAPACITY)
    }
    /**
     * Store a [Request] and get a unique identifier to fetch it later on.
     *
     * @param request the [Request].
     * @return a unique identifier used to fetch the request.
     */
    fun store(request: Request): String {
        val stopwatch: Stopwatch = Stopwatch.createStarted()

        val ticket = UUID.randomUUID().toString()
        requestQueue.put(ticket, request)

        logger.debug("Queue size: {}, store time: {}", requestQueue.size, stopwatch.stop())

        return ticket

    }

    /**
     * Restore a [Request] using a unique identifier. The identifier can only be used once. If
     * no Request was found, null is returned.
     * 
     * @param ticket unique identifier returned when [Request] was initially stored.
     * @return the optional with stored [Request]
     */
    fun restoreRequest(ticket: String?): Optional<Request> {
        val stopwatch: Stopwatch = Stopwatch.createStarted()

        try {
            val request: Request? = requestQueue[ticket]
            requestQueue.remove(ticket)

            logger.debug("Queue size: {}, store time: {}", requestQueue.size, stopwatch.stop())

            return Optional.ofNullable<Request>(request)
        } catch (ex: Exception) {
            logger.warn("restoreRequest({}) failed", ticket, ex)
        }
        return Optional.empty<Request>()
    }

    /**
     * Remove a stored [Request] using a unique identifier. If no request is found for the
     * identifier this method has no effect.
     * 
     * @param ticket unique identifier returned when [Request] was initially stored.
     */
    fun removeRequest(ticket: String?) {
        requestQueue.remove(ticket)
    }

    override fun toString(): String {
        return MoreObjects.toStringHelper(this).add("requestQueue", requestQueue).toString()
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(Queue::class.java)

        const val REQUEST_QUEUE_INITIAL_CAPACITY: Int = 1000
    }
}
