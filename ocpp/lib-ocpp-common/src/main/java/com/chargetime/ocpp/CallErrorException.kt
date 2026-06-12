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

/** Exception returned to an outgoing request if an error is reported from the other end.  */
class CallErrorException
/**
 * Constructor.
 * 
 * @param errorCode send from the other end.
 * @param errorDescription describing the error.
 * @param payload raw payload send from the other end.
 */(
    /**
     * A String containing the error code, send by the other part.
     * 
     * @param errorCode the error code.
     */
    var errorCode: String?,
    /**
     * Description of the error.
     * 
     * @param errorDescription the error description.
     */
    var errorDescription: String?,
    /**
     * The raw payload send from the other end.
     * 
     * @param payload the raw payload.
     */
    var payload: Any?
) : Exception(
    ("errorCode='"
            + errorCode
            + '\''
            + ", errorDescription='"
            + errorDescription
            + '\''
            + ", payload="
            + payload)
) {
    /**
     * A String containing the error code, send by the other part.
     * 
     * @return the error code.
     */
    /**
     * Description of the error.
     * 
     * @return the error description.
     */
    /**
     * The raw payload send from the other end.
     * 
     * @return the raw payload.
     */

    companion object {
        private const val serialVersionUID = 2491636769263746241L
    }
}
