package com.chargetime.ocpp.model

abstract class RequestWithId : Request {
    override fun getOcppMessageId(): String? {
        return ocppMessageId
    }

    override fun setOcppMessageId(requestId: String?) {
        this.ocppMessageId = requestId
    }

    @Exclude
    private var ocppMessageId: String? = null
}
