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

import com.chargetime.ocpp.ProtocolVersion.OCPP1_6
import com.chargetime.ocpp.feature.Feature
import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.Request
import com.chargetime.ocpp.utilities.MoreObjects
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.AbstractMap
import java.util.Optional
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

/**
 * Unites outgoing [Request] with incoming [Confirmation]s or errors. Catches errors and
 * responds with error messages.
 */
class Session(
    private val communicator: Communicator,
    private val queue: Queue,
    fulfiller: PromiseFulfiller,
    featureRepository: IFeatureRepository
) : ISession {
    private val sessionId: UUID = UUID.randomUUID()
    private val dispatcher: RequestDispatcher
    private val featureRepository: IFeatureRepository
    private val pendingPromises: MutableMap<String, AbstractMap.SimpleImmutableEntry<String, CompletableFuture<Confirmation>>> =
        ConcurrentHashMap<String, AbstractMap.SimpleImmutableEntry<String, CompletableFuture<Confirmation>>>()
    private var events: SessionEvents? = null

    /**
     * Handles required injections.
     * 
     * @param communicator send and receive messages.
     * @param queue store and restore requests based on unique ids.
     * @param fulfiller the [PromiseFulfiller] to use
     * @param featureRepository the [IFeatureRepository] to use
     */
    init {
        this.dispatcher = RequestDispatcher(fulfiller)
        this.featureRepository = featureRepository
    }

    /**
     * Get the [FeatureRepository] used in this session
     * 
     * @return the [FeatureRepository] used in this session
     */
    override fun getFeatureRepository(): IFeatureRepository {
        return featureRepository
    }

    /**
     * Get a unique session [UUID] identifier.
     * 
     * @return the unique session [UUID] identifier
     */
    override fun getSessionId(): UUID {
        return sessionId
    }

    /**
     * Send a [Request].
     * 
     * @param action action name to identify the feature.
     * @param payload the [Request] payload to send
     * @param uuid unique identification to identify the request
     */
    override fun sendRequest(action: String, payload: Request, uuid: String) {
        communicator.sendCall(uuid, action, payload)
    }

    /**
     * Send a [Request] which has no confirmation.
     * 
     * @param action action name to identify the feature.
     * @param payload the [Request] payload to send
     * @param uuid unique identification to identify the request
     */
    override fun sendMessage(action: String, payload: Request, uuid: String) {
        if (isSendCapableRPC()) {
            communicator.send(uuid, action, payload)
            events!!.handleConfirmation(uuid, null)
        } else {
            events!!.handleError(
                uuid,
                "MessageTypeNotSupported",
                "SEND message type is not supported in " + featureRepository.getProtocolVersion(),
                payload
            )
        }
    }

    /**
     * Store a [Request] and get the unique id.
     * 
     * @param payload the [Request] payload to send
     * @return unique identification to identify the request.
     */
    override fun storeRequest(payload: Request): String {
        return queue.store(payload)
    }

    /**
     * Remove a stored [Request] using a unique identifier. If no request is found for the
     * identifier this method has no effect.
     * 
     * @param ticket unique identifier returned when [Request] was initially stored.
     */
    override fun removeRequest(ticket: String) {
        queue.removeRequest(ticket)
    }

    /**
     * Send a [Confirmation] to a [Request]
     * 
     * @param uniqueId the unique identification the receiver expects.
     * @param action action name to identify the feature.
     * @param confirmation the [Confirmation] payload to send.
     */
    fun sendConfirmation(uniqueId: String, action: String, confirmation: Confirmation) {
        communicator.sendCallResult(uniqueId, action, confirmation)
    }

    @Throws(UnsupportedFeatureException::class)
    private fun getConfirmationType(uniqueId: String): Optional<Class<out Confirmation>> {
        val requestOptional = queue.restoreRequest(uniqueId)

        if (requestOptional.isPresent) {
            val featureOptional = featureRepository.findFeature(requestOptional.get())
            if (featureOptional.isPresent) {
                return Optional.ofNullable(featureOptional.get().getConfirmationType())
            } else {
                logger.debug(
                    "Feature for request with id: {} not found in session: {}",
                    uniqueId,
                    this
                )
                throw UnsupportedFeatureException(
                    "Error with getting confirmation type by request id = " + uniqueId
                )
            }
        } else {
            logger.debug("Request with id: {} not found in session: {}", uniqueId, this)
        }

        return Optional.empty<Class<out Confirmation>>()
    }

    /**
     * Connect to a specific uri, provided a call back handler for connection related events.
     * 
     * @param uri url and port of the remote system.
     * @param eventHandler call back handler for connection related events.
     */
    override fun open(uri: String, eventHandler: SessionEvents) {
        this.events = eventHandler
        dispatcher.setEventHandler(eventHandler)
        communicator.connect(uri, CommunicatorEventHandler())
    }

    /** Close down the connection.  */
    override fun close() {
        communicator.disconnect()
    }

    override fun accept(eventHandler: SessionEvents) {
        this.events = eventHandler
        dispatcher.setEventHandler(eventHandler)
        communicator.accept(CommunicatorEventHandler())
    }

    private inner class CommunicatorEventHandler : CommunicatorEvents {
        override fun onCallResult(id: String, action: String, payload: Any?) {
            try {
                val confirmationTypeOptional = getConfirmationType(id)

                if (confirmationTypeOptional.isPresent) {
                    val confirmation =
                        communicator.unpackPayload(payload, confirmationTypeOptional.get())
                    if (confirmation.validate()) {
                        events!!.handleConfirmation(id, confirmation)
                    } else {
                        logger.warn(PROPERTY_CONSTRAINT_VIOLATION)
                        if (isCallResultErrorCapableRPC()) {
                            communicator.sendCallResultError(
                                id,
                                action,
                                "PropertyConstraintViolation",
                                PROPERTY_CONSTRAINT_VIOLATION
                            )
                        }
                    }
                } else {
                    logger.warn(INTERNAL_ERROR)
                    if (isCallResultErrorCapableRPC()) {
                        communicator.sendCallResultError(
                            id,
                            action,
                            "InternalError",
                            INTERNAL_ERROR
                        )
                    }
                }
            } catch (ex: OccurenceConstraintException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id, action, "OccurrenceConstraintViolation", ex.message
                    )
                }
            } catch (ex: PropertyConstraintException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id, action, "PropertyConstraintViolation", ex.message
                    )
                }
            } catch (ex: SecurityErrorException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(id, action, "SecurityError", ex.message)
                }
            } catch (ex: UnsupportedFeatureException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(id, action, "NotSupported", ex.message)
                }
            } catch (ex: Exception) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id,
                        action,
                        "InternalError",
                        ex.javaClass.getSimpleName() + ": " + ex.message
                    )
                }
            }
        }

        @Synchronized
        override fun onCall(id: String, action: String, payload: Any?) {
            try {
                val confirmationTypeOptional = getConfirmationType(id)
                if (confirmationTypeOptional.isPresent) {
                    val confirmation: Confirmation =
                        communicator.unpackPayload(payload, confirmationTypeOptional.get())
                    if (confirmation.validate()) {
                        events?.handleConfirmation(id, confirmation)
                    } else {
                        logger.warn(PROPERTY_CONSTRAINT_VIOLATION)
                        if (isCallResultErrorCapableRPC()) {
                            communicator.sendCallResultError(
                                id,
                                action,
                                "PropertyConstraintViolation",
                                PROPERTY_CONSTRAINT_VIOLATION
                            )
                        }
                    }
                } else {
                    logger.warn(INTERNAL_ERROR)
                    if (isCallResultErrorCapableRPC()) {
                        communicator.sendCallResultError(
                            id,
                            action,
                            "InternalError",
                            INTERNAL_ERROR
                        )
                    }
                }
            } catch (ex: OccurenceConstraintException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id,
                        action,
                        "OccurrenceConstraintViolation",
                        ex.message
                    )
                }
            } catch (ex: PropertyConstraintException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id,
                        action,
                        "PropertyConstraintViolation",
                        ex.message
                    )
                }
            } catch (ex: SecurityErrorException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id,
                        action,
                        "SecurityError",
                        ex.message
                    )
                }
            } catch (ex: UnsupportedFeatureException) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id,
                        action,
                        "NotSupported",
                        ex.message
                    )
                }
            } catch (ex: Exception) {
                logger.warn(ex.message, ex)
                if (isCallResultErrorCapableRPC()) {
                    communicator.sendCallResultError(
                        id,
                        action,
                        "InternalError",
                        ex.message
                    )
                }
            }
        }

        override fun onError(
            id: String,
            errorCode: String,
            errorDescription: String,
            payload: Any?
        ) {
            events?.handleError(id, errorCode, errorDescription, payload)
        }

        override fun onCallResultError(
            id: String, errorCode: String, errorDescription: String, payload: Any?
        ) {
            if (!isCallResultErrorCapableRPC()) {
                logger.warn(
                    "Received CALLRESULTERROR message type is not supported in {}",
                    featureRepository.getProtocolVersion()
                )
                return
            }
            events!!.handleConfirmationError(id, errorCode, errorDescription, payload)
        }

        override fun onSend(id: String, action: String, payload: Any?) {
            if (!isSendCapableRPC()) {
                logger.warn(
                    "Received SEND message type is not supported in {}",
                    featureRepository.getProtocolVersion()
                )
                return
            }
            val featureOptional = featureRepository.findFeature(action)
            if (!featureOptional.isPresent || featureOptional.get()
                    .getConfirmationType() != null
            ) {
                logger.warn("Requested Action {} is not known by receiver", action)
            } else {
                try {
                    val request: Request =
                        communicator.unpackPayload(
                            payload,
                            featureOptional.get().getRequestType()
                        )
                    request.setOcppMessageId(id)
                    if (request.validate()) {
                        dispatcher.handleRequest(null, request)
                    } else {
                        logger.warn("Received SEND message with id {} is invalid: {}", id, request)
                    }
                } catch (ex: PropertyConstraintException) {
                    logger.warn(ex.message, ex)
                } catch (ex: SecurityErrorException) {
                    logger.warn(ex.message, ex)
                } catch (ex: Exception) {
                    logger.warn(UNABLE_TO_PROCESS, ex)
                }
            }
        }

        override fun onDisconnected() {
            events?.handleConnectionClosed()
        }

        override fun onConnected() {
            events?.handleConnectionOpened()
        }

        val isLegacyRPC: Boolean
            get() {
                val protocolVersion =
                    featureRepository.getProtocolVersion()
                return protocolVersion == null || protocolVersion == OCPP1_6
            }

    }

    private fun isCallResultErrorCapableRPC(): Boolean {
        val protocolVersion = featureRepository.getProtocolVersion()
        return protocolVersion != null && protocolVersion != OCPP1_6 && protocolVersion != ProtocolVersion.OCPP2_0_1
    }

    private fun isSendCapableRPC(): Boolean {
        val protocolVersion = featureRepository.getProtocolVersion()
        return protocolVersion != null && protocolVersion != OCPP1_6 && protocolVersion != ProtocolVersion.OCPP2_0_1
    }

    private fun addPendingPromise(
        id: String, action: String, promise: CompletableFuture<Confirmation>
    ) {
        pendingPromises[id] =
            AbstractMap.SimpleImmutableEntry<String, CompletableFuture<Confirmation>>(
                action,
                promise
            )
    }

    @Throws(UnsupportedFeatureException::class, OccurenceConstraintException::class)
    override fun completePendingPromise(id: String?, confirmation: Confirmation?): Boolean {
        val promiseAction = pendingPromises.remove(id) ?: return false
        // check confirmation type, it has to correspond to original request type
        val featureOptional = featureRepository.findFeature(promiseAction.key)
        if (featureOptional.isPresent && featureOptional.get().getConfirmationType() != null) {
            if (featureOptional.get().getConfirmationType()?.isInstance(confirmation) != true) {
                throw OccurenceConstraintException()
            }
        } else {
            logger.debug("Feature for confirmation with id: {} not found in session: {}", id, this)
            throw UnsupportedFeatureException(
                "Error with getting confirmation type by request id = " + id
            )
        }
        promiseAction.value!!.complete(confirmation)
        return true
    }

    override fun equals(o: Any?): Boolean {
        if (this === o) return true
        if (o == null || javaClass != o.javaClass) return false
        val session = o as Session
        return MoreObjects.equals(sessionId, session.sessionId)
    }

    override fun hashCode(): Int {
        return MoreObjects.hash(sessionId)
    }

    override fun toString(): String {
        return MoreObjects.toStringHelper(this)
            .add("sessionId", sessionId)
            .add("communicator", communicator)
            .add("queue", queue)
            .add("dispatcher", dispatcher)
            .add("featureRepository", featureRepository)
            .add("events", events)
            .toString()
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(Session::class.java)

        private const val OCCURRENCE_CONSTRAINT_VIOLATION =
            "Payload for Action is syntactically correct but at least one of the fields violates occurrence constraints"
        private const val PROPERTY_CONSTRAINT_VIOLATION =
            "Payload is syntactically correct but at least one field contains an invalid value"
        private const val INTERNAL_ERROR =
            "An internal error occurred and the receiver was not able to process the requested Action successfully"
        private const val UNABLE_TO_PROCESS = "Unable to process action"
    }
}
