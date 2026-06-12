package com.common.charge.data

import android.app.Application

/**
 * Time: 2026/6/1
 */
object DataManage {

    lateinit var serverRepository: ServerRepository

    /**
     * 初始化
     */
    fun init(context: Application){
        serverRepository = ServerRepository(context)
    }


}