package com.chargetime.ocpp

import java.io.Serializable

class AuthenticationException : Exception, Serializable {
    val errorCode: Int

    constructor(errorcode: Int) {
        this.errorCode = errorcode
    }

    constructor(errorcode: Int, s: String?) : super(s) {
        this.errorCode = errorcode
    }

    constructor(errorcode: Int, t: Throwable?) : super(t) {
        this.errorCode = errorcode
    }

    constructor(errorcode: Int, s: String?, t: Throwable?) : super(s, t) {
        this.errorCode = errorcode
    }

    companion object {
        private val serialVersionUID = -2323276402779073385L
    }
}
