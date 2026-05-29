package com.charge.ocpp.sample.ui.client

import androidx.lifecycle.MutableLiveData
import com.charge.ocpp.sample.ui.base.BaseViewModel

class ClientViewModel : BaseViewModel() {

    /**
     * 连接状态
     */
    val lIsConnected = MutableLiveData<Boolean>(false)

    val lInputUrl = MutableLiveData("")
}