package com.chargetime.ocpp

/*
ChargeTime.eu - Java-OCA-OCPP
Copyright (C) 2015-2016 Thomas Volden <tv@chargetime.eu>
Copyright (C) 2022 Emil Melar <emil@iconsultable.no>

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

import com.chargetime.ocpp.model.CallErrorMessage
import com.chargetime.ocpp.model.CallMessage
import com.chargetime.ocpp.model.CallResultErrorMessage
import com.chargetime.ocpp.model.CallResultMessage
import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.ConfirmationCompletedHandler
import com.chargetime.ocpp.model.Message
import com.chargetime.ocpp.model.Request
import com.chargetime.ocpp.model.SendMessage
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.ArrayDeque

/**
 * Abstract class. Handles basic communication: Pack and send messages. Receive and unpack messages.
 * 
 * 
 * Requires a [Transmitter] to send and receive messages. Must be overloaded to implement a
 * specific format.
 */
abstract class Communicator @JvmOverloads constructor(
    protected var radio: Radio,
    enableTransactionQueue: Boolean = true
) {
    private val transactionQueue: ArrayDeque<Any?>?
    private var retryRunner: RetryRunner?
    private var events: CommunicatorEvents? = null
    private var failedFlag = false

    /**
     * Convert a formatted string into a [Request]/[Confirmation]. This is useful for call
     * results, where the confirmation type isn't given.
     * 
     * @param payload the raw formatted payload.
     * @param type the expected return type.
     * @return the unpacked payload.
     * @param <T> the type of the unpacked payload.
     * @throws Exception error occurred while converting.
    </T> */
    @Throws(Exception::class)
    abstract fun <T> unpackPayload(payload: Any?, type: Class<T>?): T

    /**
     * Convert a [Request]/[Confirmation] into a formatted string.
     * 
     * @param payload the payload model.
     * @return the payload in the form of a formatted string.
     */
    abstract fun packPayload(payload: Any?): Any?

    /**
     * Create a call result envelope to transmit.
     * 
     * @param uniqueId the id the receiver expects.
     * @param action action name of the [Feature].
     * @param payload packed payload.
     * @return a fully packed message ready to send.
     */
    protected abstract fun makeCallResult(uniqueId: String?, action: String?, payload: Any?): Any?

    /**
     * Create a call envelope to transmit to the server.
     * 
     * @param uniqueId the id the receiver must reply with.
     * @param action action name of the [Feature].
     * @param payload packed payload.
     * @return a fully packed message ready to send.
     */
    protected abstract fun makeCall(uniqueId: String?, action: String?, payload: Any?): Any?

    /**
     * Create a call error envelope to transmit.
     * 
     * @param uniqueId the id the receiver expects.
     * @param action action name of the [Feature].
     * @param errorCode an OCPP error code.
     * @param errorDescription an associated error description.
     * @return a fully packed message ready to send.
     */
    protected abstract fun makeCallError(
        uniqueId: String?, action: String?, errorCode: String?, errorDescription: String?
    ): Any?

    /**
     * Create a call result error envelope to transmit.
     * 
     * @param uniqueId the id the receiver expects.
     * @param action action name of the [Feature].
     * @param errorCode an OCPP error code.
     * @param errorDescription an associated error description.
     * @return a fully packed message ready to send.
     */
    protected abstract fun makeCallResultError(
        uniqueId: String?, action: String?, errorCode: String?, errorDescription: String?
    ): Any?

    /**
     * Create a send envelope to transmit to the server.
     * 
     * @param uniqueId the id of the message.
     * @param action action name of the [Feature].
     * @param payload packed payload.
     * @return a fully packed message ready to send.
     */
    protected abstract fun makeSend(uniqueId: String?, action: String?, payload: Any?): Any?

    /**
     * Identify an incoming call and parse it into one of the following: [CallMessage] a
     * request. [CallResultMessage] a response.
     * 
     * @param message the raw message
     * @return CallMessage or [CallResultMessage]
     */
    protected abstract fun parse(message: Any?): Message

    /**
     * Handle required injections.
     * 
     * @param transmitter Injected [Transmitter]
     * @param enableTransactionQueue flag to enable/disable the transaction queue and associated
     * processing
     */
    /**
     * Handle required injections.
     * 
     * @param transmitter Injected [Transmitter]
     */
    init {
        this.transactionQueue = if (enableTransactionQueue) ArrayDeque<Any?>() else null
        this.retryRunner = if (enableTransactionQueue) RetryRunner() else null
    }

    /**
     * Use the injected [Transmitter] to connect to server.
     * 
     * @param uri the url and port of the server.
     * @param events handler for call back events.
     */
    fun connect(uri: String?, events: CommunicatorEvents) {
        this.events = events
        if (radio is Transmitter) (radio as Transmitter).connect(
            uri,
            EventHandler(events)
        )
    }

    /**
     * Use the injected [Transmitter] to accept a client.
     * 
     * @param events handler for call back events.
     */
    fun accept(events: CommunicatorEvents) {
        this.events = events
        if (radio is Receiver) (radio as Receiver).accept(EventHandler(events))
    }

    /**
     * Send a new [Request]. Stores transaction-related [Request]s if offline. New
     * transaction-related [Request]s will be placed behind the queue of stored [ ]s.
     * 
     * @param uniqueId the id the receiver should use to reply.
     * @param action action name of the [Feature].
     * @param request the outgoing [Request]
     */
    @Synchronized
    fun sendCall(uniqueId: String, action: String, request: Request) {
        val call = makeCall(uniqueId, action, packPayload(request))

        try {
            if (radio.isClosed) {
                if (request.transactionRelated() && transactionQueue != null) {
                    logger.warn("Not connected: storing request to queue: {}", request)
                    transactionQueue.add(call)
                } else {
                    logger.warn("Not connected: can't send request: {}", request)
                    events!!.onError(
                        uniqueId,
                        "Not connected",
                        "The request can't be sent due to the lack of connection",
                        request
                    )
                }
            } else if (request.transactionRelated()
                && transactionQueue != null && !transactionQueue.isEmpty()
            ) {
                transactionQueue.add(call)
                processTransactionQueue()
            } else {
                radio.send(call)
            }
        } catch (ex: NotConnectedException) {
            logger.warn("sendCall() failed: not connected")
            if (request.transactionRelated() && transactionQueue != null) {
                transactionQueue.add(call)
            } else {
                events?.onError(
                    uniqueId,
                    "Not connected",
                    "The request can't be sent due to the lack of connection",
                    request
                )
            }
        }
    }

    /**
     * Send a [Confirmation] reply to a [Request].
     * 
     * @param uniqueId the id the receiver expects.
     * @param action action name of the [Feature].
     * @param confirmation the outgoing [Confirmation]
     */
    fun sendCallResult(uniqueId: String, action: String, confirmation: Confirmation) {
        try {
            radio.send(makeCallResult(uniqueId, action, packPayload(confirmation)))

            val completedHandler: ConfirmationCompletedHandler? = confirmation.completedHandler

            if (completedHandler != null) {
                try {
                    completedHandler.onConfirmationCompleted()
                } catch (e: Throwable) {
                    events!!.onError(
                        uniqueId,
                        "ConfirmationCompletedHandlerFailed",
                        "The confirmation completed callback handler failed with exception " + e,
                        confirmation
                    )
                }
            }
        } catch (ex: NotConnectedException) {
            logger.warn("sendCallResult() failed", ex)
            events!!.onError(
                uniqueId,
                "Not connected",
                "The confirmation couldn't be send due to the lack of connection",
                confirmation
            )
        }
    }

    /**
     * Send an error. If offline, the message is thrown away.
     * 
     * @param uniqueId the id the receiver expects a response to.
     * @param action action name of the [Feature].
     * @param errorCode an OCPP error Code.
     * @param errorDescription a associated error description.
     */
    fun sendCallError(
        uniqueId: String, action: String, errorCode: String, errorDescription: String
    ) {
        logger.error(
            "An error occurred. Sending this information: uniqueId {}: action: {}, errorCode: {}, errorDescription: {}",
            uniqueId,
            action,
            errorCode,
            errorDescription
        )
        try {
            radio.send(makeCallError(uniqueId, action, errorCode, errorDescription))
        } catch (ex: NotConnectedException) {
            logger.warn("sendCallError() failed", ex)
            events!!.onError(
                uniqueId,
                "Not connected",
                "The error couldn't be send due to the lack of connection",
                errorCode
            )
        }
    }

    /**
     * Send a call result error. If offline, the message is thrown away.
     * 
     * @param uniqueId the id the receiver expects a response to.
     * @param action action name of the [Feature].
     * @param errorCode an OCPP error Code.
     * @param errorDescription a associated error description.
     */
    fun sendCallResultError(
        uniqueId: String, action: String, errorCode: String, errorDescription: String
    ) {
        logger.error(
            "An error occurred while processing a call result. Sending this information: "
                    + "uniqueId {}: action: {}, errorCode: {}, errorDescription: {}",
            uniqueId,
            action,
            errorCode,
            errorDescription
        )
        try {
            radio.send(makeCallResultError(uniqueId, action, errorCode, errorDescription))
        } catch (ex: NotConnectedException) {
            logger.warn("sendCallResultError() failed", ex)
            events!!.onError(
                uniqueId,
                "Not connected",
                "The call result error couldn't be sent due to the lack of connection",
                errorCode
            )
        }
    }

    /**
     * Send a [Request] which has no confirmation.
     * 
     * @param uniqueId the id of the [Request].
     * @param action action name of the [Feature].
     * @param request the outgoing [Request]
     */
    @Synchronized
    fun send(uniqueId: String, action: String, request: Request) {
        val call = makeSend(uniqueId, action, packPayload(request))

        try {
            if (radio.isClosed) {
                logger.warn("Not connected: can't send request: {}", request)
                events?.onError(
                    uniqueId,
                    "Not connected",
                    "The request can't be sent due to the lack of connection",
                    request
                )
            } else {
                radio.send(call)
            }
        } catch (ex: NotConnectedException) {
            logger.warn("sendCall() failed: not connected")
            events?.onError(
                uniqueId,
                "Not connected",
                "The request can't be sent due to the lack of connection",
                request
            )
        }
    }

    /** Close down the connection. Uses the [Transmitter].  */
    fun disconnect() {
        radio.disconnect()
    }

    @Synchronized
    private fun processTransactionQueue() {
        if (retryRunner != null && !retryRunner!!.isAlive()) {
            if (retryRunner!!.getState() != Thread.State.NEW) {
                retryRunner = RetryRunner()
            }
            retryRunner!!.start()
        }
    }

    private inner class EventHandler(private val events: CommunicatorEvents) : RadioEvents {
        override fun connected() {
            events.onConnected()
            processTransactionQueue()
        }

        override fun receivedMessage(input: Any) {
            val message: Message = parse(input)
            if (message is CallResultMessage) {
                events.onCallResult(message.id, message.action, message.payload)
            } else if (message is CallResultErrorMessage) {
                val call: CallResultErrorMessage = message as CallResultErrorMessage
                events.onCallResultError(
                    call.id,
                    call.errorCode,
                    call.errorDescription,
                    call.rawPayload
                )
            } else if (message is CallErrorMessage) {
                failedFlag = true
                val call: CallErrorMessage = message as CallErrorMessage
                events.onError(
                    call.id,
                    call.errorCode,
                    call.errorDescription,
                    call.rawPayload
                )
            } else if (message is CallMessage) {
                val call: CallMessage = message as CallMessage
                events.onCall(call.id, call.action, call.payload)
            } else if (message is SendMessage) {
                val send: SendMessage = message as SendMessage
                events.onSend(send.id, send.action, send.payload)
            }
        }

        override fun disconnected() {
            events.onDisconnected()
        }
    }

    private val retryMessage: Any?
        /**
         * Get queued transaction related request.
         * 
         * @return request or null if queue is empty.
         */
        get() {
            var result: Any? = null
            if (transactionQueue != null && !transactionQueue.isEmpty()) result =
                transactionQueue.peek()
            return result
        }

    /**
     * Check if an error message was received.
     * 
     * @return whether a fail flag has been raised.
     */
    private fun hasFailed(): Boolean {
        return failedFlag
    }

    private fun popRetryMessage() {
        if (transactionQueue != null && !transactionQueue.isEmpty()) transactionQueue.pop()
    }

    /** Will resend transaction related requests.  */
    private inner class RetryRunner : Thread() {
        private val DELAY_IN_MILLISECONDS: Long = 1000

        override fun run() {
            var call: Any?
            try {
                while ((retryMessage.also { call = it }) != null) {
                    failedFlag = false
                    radio.send(call)
                    sleep(DELAY_IN_MILLISECONDS)
                    if (!hasFailed()) popRetryMessage()
                }
            } catch (ex: InterruptedException) {
                logger.warn("RetryRunner::run() interrupted", ex)
                // restore thread interrupted state
                currentThread().interrupt()
            } catch (ex: Exception) {
                logger.warn("RetryRunner::run() failed", ex)
            }
        }
    }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(Communicator::class.java)
    }
}
