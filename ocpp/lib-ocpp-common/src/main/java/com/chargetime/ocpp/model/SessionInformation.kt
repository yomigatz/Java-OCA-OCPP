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
package com.chargetime.ocpp.model

import com.chargetime.ocpp.ProtocolVersion
import java.net.InetSocketAddress

class SessionInformation {
    var identifier: String? = null
        private set
    var address: InetSocketAddress? = null
        private set
    var sOAPtoURL: String? = null
        private set
    var proxiedAddress: String? = null
        private set
    private var protocolVersion: ProtocolVersion? = null

    fun getProtocolVersion(): ProtocolVersion? {
        return protocolVersion
    }

    class Builder {
        private var identifier: String? = null
        private var address: InetSocketAddress? = null
        private var SOAPtoURL: String? = null
        private var proxiedAddress: String? = null
        private var protocolVersion: ProtocolVersion? = ProtocolVersion.OCPP1_6

        fun Identifier(identifier: String?): Builder {
            this.identifier = identifier
            return this
        }

        fun InternetAddress(address: InetSocketAddress?): Builder {
            this.address = address
            return this
        }

        fun ProxiedAddress(proxiedAddress: String?): Builder {
            this.proxiedAddress = proxiedAddress
            return this
        }

        fun ProtocolVersion(protocolVersion: ProtocolVersion?): Builder {
            this.protocolVersion = protocolVersion
            return this
        }

        fun build(): SessionInformation {
            val sessionInformation = SessionInformation()
            sessionInformation.identifier = this.identifier
            sessionInformation.address = this.address
            sessionInformation.sOAPtoURL = this.SOAPtoURL
            sessionInformation.proxiedAddress = this.proxiedAddress
            sessionInformation.protocolVersion = protocolVersion
            return sessionInformation
        }

        fun SOAPtoURL(toUrl: String?): Builder {
            this.SOAPtoURL = toUrl
            return this
        }
    }
}
