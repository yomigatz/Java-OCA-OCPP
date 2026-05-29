package com.charge.ocpp.sample.ui.server

import androidx.lifecycle.MutableLiveData
import com.charge.ocpp.sample.ui.base.BaseViewModel

class ServerViewModel : BaseViewModel() {

    /**
     * 连接状态
     */
    val lIsConnected = MutableLiveData<Boolean>(false)

    /**
     * path
     */
    val lWsPath = MutableLiveData("/app")

    /**
     * ws 端口号
     */
    val lWsPort = MutableLiveData(10443)

    /**
     * http 端口号
     */
    val lHttpPort = MutableLiveData(8080)

    fun getHttpPort() = lHttpPort.value ?: 8080

    fun setHttpPort(port: Int) {
        lHttpPort.value = port
    }

    fun getWsPort() = lWsPort.value ?: 10443

    fun getWsPath() = lWsPath.value ?: "/app"

    fun setWsPort(port: Int) {
        lWsPort.value = port
    }

    fun setWsPath(path: String) {
        lWsPath.value = path
    }
}