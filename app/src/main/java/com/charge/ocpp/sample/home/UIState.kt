package com.charge.ocpp.sample.home

data class UIState(
    val serverPort: String = "",
    val ip: String = "",
    val port: String = "",
    val errorMessage: String? = null
)
