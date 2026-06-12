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

import com.chargetime.ocpp.model.SessionInformation
import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.Request
import com.chargetime.ocpp.NotConnectedException
import com.chargetime.ocpp.feature.Feature
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.Optional
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.ConcurrentHashMap
import java.util.function.BiConsumer

/**
 * Handles basic server logic: Holds a list of supported features. Keeps track of outgoing requests.
 * Calls back when a confirmation is received.
 */
class Server(private val listener: Listener, private val promiseRepository: IPromiseRepository) {
    private val sessions: MutableMap<UUID, ISession>

    /**
     * Constructor. Handles the required injections.
     *
     * @param listener injected listener.
     * @param promiseRepository injected promise repository.
     */
    init {
        this.sessions = ConcurrentHashMap<UUID, ISession>(INITIAL_SESSIONS_NUMBER)
    }

    /**
     * Start listening for clients.
     * 
     * @param hostname Url or IP of the server as String.
     * @param port the port number of the server.
     * @param serverEvents Callback handler for server specific events.
     */
    fun open(hostname: String?, port: Int, serverEvents: ServerEvents) {
        listener.open(
            hostname,
            port,
            object : ListenerEvents {
                @Throws(AuthenticationException::class)
                override fun authenticateSession(
                    information: SessionInformation, username: String, password: ByteArray
                ) {
                    serverEvents.authenticateSession(information, username, password)
                }

                override fun newSession(session: ISession, information: SessionInformation) {
                    session.accept(
                        object : SessionEvents {
                            override fun handleConfirmation(
                                uniqueId: String, confirmation: Confirmation?
                            ) {
                                val promiseOptional = promiseRepository.getPromise(uniqueId)
                                if (promiseOptional.isPresent) {
                                    promiseOptional.get().complete(confirmation)
                                    // join completion to catch and rethrow any exceptions thrown in the last
                                    // added completion action, so that a CALLRESULTERROR may be produced from it.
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
                                    logger.debug(
                                        "Promise not found for confirmation {}",
                                        confirmation
                                    )
                                }
                            }

                            @Throws(UnsupportedFeatureException::class)
                            override fun handleRequest(request: Request): Confirmation {
                                val featureOptional =
                                    session.getFeatureRepository().findFeature(request)
                                if (featureOptional.isPresent) {
                                    val sessionIdOptional = getSessionID(session)
                                    if (sessionIdOptional.isPresent) {
                                        return featureOptional
                                            .get()
                                            .handleRequest(sessionIdOptional.get(), request)
                                    } else {
                                        logger.error(
                                            "Unable to handle request ({}), the active session was not found for {}.",
                                            request,
                                            session.getSessionId()
                                        )
                                        throw IllegalStateException("Active session not found")
                                    }
                                } else {
                                    throw UnsupportedFeatureException()
                                }
                            }

                            @Throws(
                                UnsupportedFeatureException::class,
                                OccurenceConstraintException::class
                            )
                            override fun asyncCompleteRequest(
                                uniqueId: String,
                                confirmation: Confirmation
                            ): Boolean {
                                return session.completePendingPromise(uniqueId, confirmation)
                            }

                            override fun handleError(
                                uniqueId: String,
                                errorCode: String?,
                                errorDescription: String?,
                                payload: Any?
                            ) {
                                val promiseOptional = promiseRepository.getPromise(uniqueId)
                                if (promiseOptional.isPresent) {
                                    promiseOptional.get().completeExceptionally(
                                        CallErrorException(
                                            errorCode,
                                            errorDescription,
                                            payload
                                        )
                                    )
                                } else {
                                    logger.debug("Promise not found for error {}", errorDescription)
                                }
                            }

                            override fun handleConfirmationError(
                                uniqueId: String,
                                errorCode: String?,
                                errorDescription: String?,
                                payload: Any?
                            ) {
                                logger.error(
                                    "Received an error which occurred while processing a call result: "
                                            + "uniqueId {}: errorCode: {}, errorDescription: {}",
                                    uniqueId,
                                    errorCode,
                                    errorDescription
                                )
                                val sessionIdOptional = getSessionID(session)
                                if (sessionIdOptional.isPresent()) {
                                    serverEvents.confirmationError(
                                        sessionIdOptional.get(),
                                        uniqueId,
                                        errorCode,
                                        errorDescription,
                                        payload
                                    )
                                } else {
                                    logger.warn(
                                        "Active session not found for {}",
                                        session.getSessionId()
                                    )
                                }
                            }

                            override fun handleConnectionClosed() {
                                val sessionIdOptional = getSessionID(session)
                                if (sessionIdOptional.isPresent()) {
                                    serverEvents.lostSession(sessionIdOptional.get())
                                    sessions.remove(sessionIdOptional.get())
                                } else {
                                    logger.warn(
                                        "Active session not found for {}",
                                        session.getSessionId()
                                    )
                                }
                            }

                            override fun handleConnectionOpened() {}
                        })

                    sessions.put(session.getSessionId(), session)

                    val sessionIdOptional = getSessionID(session)
                    if (sessionIdOptional.isPresent()) {
                        serverEvents.newSession(sessionIdOptional.get(), information)
                        logger.debug("Session created: {}", session.getSessionId())
                    } else {
                        throw IllegalStateException("Failed to create a session")
                    }
                }
            })
    }

    private fun getSessionID(session: ISession): Optional<UUID> {
        if (!sessions.containsKey(session.getSessionId())) {
            return Optional.empty<UUID>()
        }
        return Optional.of<UUID>(session.getSessionId())
    }

    /** Close all connections and stop listening for clients.  */
    fun close() {
        listener.close()
    }

    /**
     * Send a message to a client.
     * 
     * @param sessionIndex Session index of the client.
     * @param request Request for the client.
     * @return call back object, will be fulfilled with confirmation when received or `null` if
     * the request has no confirmation, or exceptionally if a local or remote error occurred.
     * @throws UnsupportedFeatureException Thrown if the feature isn't among the list of supported
     * features.
     * @throws OccurenceConstraintException Thrown if the request isn't valid.
     * @throws NotConnectedException Thrown if session with passed sessionIndex is not found
     */
    @Throws(
        UnsupportedFeatureException::class,
        OccurenceConstraintException::class,
        NotConnectedException::class
    )
    fun send(sessionIndex: UUID, request: Request): CompletableFuture<Confirmation> {
        val session = sessions[sessionIndex]

        if (session == null) {
            logger.warn("Session not found by index: {}", sessionIndex)

            // No session found means client disconnected and request should be cancelled
            throw NotConnectedException()
        }

        val featureOptional: Optional<Feature> =
            session.getFeatureRepository().findFeature(request)
        if (!featureOptional.isPresent()) {
            throw UnsupportedFeatureException()
        }

        if (!request.validate()) {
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

    /**
     * Indicate completion of a pending request.
     * 
     * @param sessionIndex Session index of the client.
     * @param uniqueId the unique id used for the original [Request].
     * @param confirmation the [Confirmation] to the original [Request].
     * @return a boolean indicating if pending request was found.
     * @throws NotConnectedException Thrown if session with passed sessionIndex is not found
     * @throws UnsupportedFeatureException Thrown if the feature isn't among the list of supported
     * features.
     * @throws OccurenceConstraintException Thrown if the request isn't valid.
     */
    @Throws(
        NotConnectedException::class,
        UnsupportedFeatureException::class,
        OccurenceConstraintException::class
    )
    fun asyncCompleteRequest(
        sessionIndex: UUID?,
        uniqueId: String?,
        confirmation: Confirmation?
    ): Boolean {
        val session = sessions.get(sessionIndex)

        if (session == null) {
            logger.warn("Session not found by index: {}", sessionIndex)

            // No session found means client disconnected and request should be cancelled
            throw NotConnectedException()
        }

        return session.completePendingPromise(uniqueId, confirmation)
    }

    fun isSessionOpen(sessionIndex: UUID?): Boolean {
        return sessions.containsKey(sessionIndex)
    }

    /**
     * Close connection to a client
     * 
     * @param sessionIndex Session index of the client.
     */
    fun closeSession(sessionIndex: UUID?) {
        val session = sessions.get(sessionIndex)
        if (session != null) {
            session.close()
        }
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(Server::class.java)

        const val INITIAL_SESSIONS_NUMBER: Int = 1000
    }
}
