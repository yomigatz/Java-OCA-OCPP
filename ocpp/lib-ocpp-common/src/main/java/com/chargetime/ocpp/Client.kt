package com.chargetime.ocpp

/*
ChargeTime.eu - Java-OCA-OCPP
Copyright (C) 2015-2016 Thomas Volden <tv@chargetime.eu>

MIT License

Copyright (C) 2016-2018 Thomas Volden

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

import com.chargetime.ocpp.feature.Feature
import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.Request
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.Optional
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.function.BiConsumer

/**
 * Handles basic client logic: Holds a list of supported features. Keeps track of outgoing request.
 * Calls back when a confirmation is received.
 * 
 * 
 * Must be overloaded in order to support specific protocols and formats.
 */
class Client
/**
 * Handle required injections.
 * 
 * @param session Inject session object
 * @param promiseRepository Inject promise repository
 * @see Session
 */(private val session: ISession, private val promiseRepository: IPromiseRepository) {
    /**
     * Connect to server
     * 
     * @param uri url and port of the server
     * @param events client events for connect/disconnect
     */
    fun connect(uri: String, events: ClientEvents?) {
        session.open(
            uri,
            object : SessionEvents {
                override fun handleConfirmation(uniqueId: String, confirmation: Confirmation?) {
                    val promiseOptional: Optional<CompletableFuture<Confirmation>> =
                        promiseRepository.getPromise(uniqueId)
                    if (promiseOptional.isPresent) {
                        promiseOptional.get().complete(confirmation)
                        // join completion to catch and rethrow any exceptions thrown in the last added
                        // completion action, so that a CALLRESULTERROR may be produced from it.
                        try {
                            promiseOptional.get().join()
                        } catch (e: CompletionException) {
                            val cause = if (e.cause != null) e.cause else e
                            if (cause is RuntimeException) {
                                throw cause
                            } else {
                                throw RuntimeException(cause)
                            }
                        }
                    } else {
                        logger.debug("Promise not found for confirmation {}", confirmation)
                    }
                }

                @Throws(UnsupportedFeatureException::class)
                override fun handleRequest(request: Request): Confirmation {
                    val featureOptional: Optional<Feature> =
                        session.getFeatureRepository().findFeature(request)
                    if (featureOptional.isPresent) {
                        return featureOptional.get().handleRequest(getSessionId(), request)
                    } else {
                        throw UnsupportedFeatureException()
                    }
                }

                @Throws(UnsupportedFeatureException::class, OccurenceConstraintException::class)
                override fun asyncCompleteRequest(
                    uniqueId: String,
                    confirmation: Confirmation
                ): Boolean {
                    return session.completePendingPromise(uniqueId, confirmation)
                }

                override fun handleError(
                    uniqueId: String, errorCode: String?, errorDescription: String?, payload: Any?
                ) {
                    val promiseOptional: Optional<CompletableFuture<Confirmation>> =
                        promiseRepository.getPromise(uniqueId)
                    if (promiseOptional.isPresent()) {
                        promiseOptional
                            .get()
                            .completeExceptionally(
                                CallErrorException(errorCode, errorDescription, payload)
                            )
                    } else {
                        logger.debug("Promise not found for error {}", errorDescription)
                    }
                }

                override fun handleConfirmationError(
                    uniqueId: String, errorCode: String?, errorDescription: String?, payload: Any?
                ) {
                    logger.error(
                        "Received an error which occurred while processing a call result: "
                                + "uniqueId {}: errorCode: {}, errorDescription: {}",
                        uniqueId,
                        errorCode,
                        errorDescription
                    )
                    events!!.confirmationError(uniqueId, errorCode, errorDescription, payload)
                }

                override fun handleConnectionClosed() {
                    if (events != null) events.connectionClosed()
                }

                override fun handleConnectionOpened() {
                    if (events != null) events.connectionOpened()
                }
            })
    }

    /** Disconnect from server  */
    fun disconnect() {
        try {
            session.close()
        } catch (ex: Exception) {
            logger.info("session.close() failed", ex)
        }
    }

    /**
     * Send a [Request] to the server. Can only send [Request] that the client supports.
     * 
     * @param request outgoing request
     * @return call back object, will be fulfilled with confirmation when received or `null` if
     * the request has no confirmation, or exceptionally if a local or remote error occurred.
     * @throws UnsupportedFeatureException trying to send a request from an unsupported feature
     * @throws OccurenceConstraintException Thrown if the request isn't valid.
     * @see CompletableFuture
     */
    @Throws(UnsupportedFeatureException::class, OccurenceConstraintException::class)
    fun send(request: Request): CompletableFuture<Confirmation> {
        val featureOptional = session.getFeatureRepository().findFeature(request)
        if (!featureOptional.isPresent) {
            logger.error("Can't send request: unsupported feature. Payload: {}", request)
            throw UnsupportedFeatureException()
        }

        if (!request.validate()) {
            logger.error("Can't send request: not validated. Payload {}: ", request)
            throw OccurenceConstraintException()
        }

        val requestUuid = session.storeRequest(request)
        val promise = promiseRepository.createPromise(requestUuid)

        // Clean up after the promise has completed, no matter if it was successful or had an error or a
        // timeout.
        promise.whenComplete(
            BiConsumer { confirmation: Confirmation?, throwable: Throwable? ->
                session.removeRequest(requestUuid)
                promiseRepository.removePromise(requestUuid)
            })

        if (featureOptional.get().getConfirmationType() != null) {
            session.sendRequest(featureOptional.get().action, request, requestUuid)
        } else {
            session.sendMessage(featureOptional.get().action, request, requestUuid)
        }
        return promise
    }

    fun getSessionId(): UUID {
        return this.session.getSessionId()
    }

    @Throws(UnsupportedFeatureException::class, OccurenceConstraintException::class)
    fun asyncCompleteRequest(uniqueId: String?, confirmation: Confirmation?): Boolean {
        return session.completePendingPromise(uniqueId, confirmation)
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(Client::class.java)
    }
}
