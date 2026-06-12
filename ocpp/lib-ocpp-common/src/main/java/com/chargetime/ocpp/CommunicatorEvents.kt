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

/** Call back handler for communicator events.  */
interface CommunicatorEvents {
    /**
     * Handle call result.
     * 
     * 
     * Hint: Use the id to identify the confirmation type, you can then choose to use the [ ]s unpackPayload method.
     * 
     * @param id unique id used to identify the original request.
     * @param action Optional. The action.
     * @param payload raw payload.
     */
    fun onCallResult(id: String, action: String, payload: Any?)

    /**
     * Handle call.
     * 
     * 
     * Hint: Use the action name to identify the request, you can then choose to use [ ]s unpackPayload method.
     * 
     * @param id unique id used to reply to server.
     * @param action action name used to identify the feature.
     * @param payload raw payload.
     */
    fun onCall(id: String, action: String, payload: Any?)

    /**
     * Handle call error.
     * 
     * 
     * Hint: Use the id to identify the original call. You can use [Communicator]s
     * unpackPayload method.
     * 
     * @param id unique id used to identify the original request.
     * @param errorCode short text to categorize the error.
     * @param errorDescription a longer text to describe the error.
     * @param payload Object payload attached to the error.
     */
    fun onError(id: String, errorCode: String, errorDescription: String, payload: Any?)

    /**
     * Handle call result error.
     * 
     * 
     * Hint: Use the id to identify the original call result. You can use [Communicator]s
     * unpackPayload method.
     * 
     * @param id unique id used to identify the original call result.
     * @param errorCode short text to categorize the error.
     * @param errorDescription a longer text to describe the error.
     * @param payload Object payload attached to the error.
     */
    fun onCallResultError(id: String, errorCode: String, errorDescription: String, payload: Any?)

    /**
     * Handle send.
     * 
     * 
     * Hint: Use the action name to identify the feature, you can then choose to use [ ]s unpackPayload method.
     * 
     * @param id unique id.
     * @param action action name used to identify the feature.
     * @param payload raw payload.
     */
    fun onSend(id: String, action: String, payload: Any?)

    /** The connection was disconnected.  */
    fun onDisconnected()

    /** A connection was established.  */
    fun onConnected()
}
