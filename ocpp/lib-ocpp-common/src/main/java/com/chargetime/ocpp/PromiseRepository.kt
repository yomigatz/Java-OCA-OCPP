package com.chargetime.ocpp

/*
  ChargeTime.eu - Java-OCA-OCPP

  MIT License

  Copyright (C) 2016-2018 Thomas Volden <tv@chargetime.eu>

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

import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.Request
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

class PromiseRepository : IPromiseRepository {
    private val promises: MutableMap<String, CompletableFuture<Confirmation>> = ConcurrentHashMap()

    /**
     * Creates call back [CompletableFuture] for later use
     *
     * @param uniqueId identification for the [Request]
     * @return call back [CompletableFuture]
     */
    override fun createPromise(uniqueId: String): CompletableFuture<Confirmation> {
        val promise: CompletableFuture<Confirmation> = Promise()
        promises[uniqueId] = promise
        return promise
    }

    /**
     * Get stored call back [CompletableFuture].
     *
     * @param uniqueId identification for the [Request]
     * @return optional of call back [CompletableFuture]
     */
    override fun getPromise(uniqueId: String): Optional<CompletableFuture<Confirmation>> {
        return Optional.ofNullable(promises[uniqueId])
    }

    /**
     * Remove stored call back [CompletableFuture].
     *
     * @param uniqueId identification for the [Request]
     */
    override fun removePromise(uniqueId: String) {
        promises.remove(uniqueId)
    }
}
