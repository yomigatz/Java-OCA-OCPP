package com.chargetime.ocpp

import androidx.annotation.Nullable
import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.Request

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
/** Call back handler for [Session] events.  */
interface SessionEvents {
    /**
     * Handle a [Confirmation] to a [Request].
     * 
     * @param uniqueId the unique id used for the [Request].
     * @param confirmation the [Confirmation] to the [Request] or `null` if none.
     */
    fun handleConfirmation(uniqueId: String, confirmation: Confirmation?)

    /**
     * Handle an incoming [Request].
     * 
     * @param request the [Request].
     * @return a [Confirmation] to send as a response or `null` if none to send.
     * @throws UnsupportedFeatureException Thrown if the feature isn't among the list of supported
     * features.
     */
    @Throws(UnsupportedFeatureException::class)
    fun handleRequest(request: Request): Confirmation?

    /**
     * Completes a pending request [Request].
     * 
     * @param uniqueId the unique id used for the [Request].
     * @param confirmation the [Confirmation] to the [Request].
     * @return a boolean indicating if pending request was found.
     * @throws UnsupportedFeatureException Thrown if the feature isn't among the list of supported
     * features.
     * @throws OccurenceConstraintException Thrown if the request isn't valid.
     */
    @Throws(UnsupportedFeatureException::class, OccurenceConstraintException::class)
    fun asyncCompleteRequest(uniqueId: String, confirmation: Confirmation): Boolean

    /**
     * Handle an error to a [Request].
     * 
     * @param uniqueId the unique identifier of the [Request].
     * @param errorCode string to indicate the error.
     * @param errorDescription description of the error.
     * @param payload a raw payload.
     */
    fun handleError(uniqueId: String, errorCode: String?, errorDescription: String?, payload: Any?)

    /**
     * Handle an error to a [Confirmation].
     * 
     * @param uniqueId the unique identifier of the [Confirmation].
     * @param errorCode string to indicate the error.
     * @param errorDescription description of the error.
     * @param payload a raw payload.
     */
    fun handleConfirmationError(
        uniqueId: String, errorCode: String?, errorDescription: String?, payload: Any?
    )

    /** Handle a closed connection.  */
    fun handleConnectionClosed()

    /** Handle an opened connection.  */
    fun handleConnectionOpened()
}
