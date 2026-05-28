package com.charge.ocpp.sample.ui

import android.widget.Toast
import androidx.activity.viewModels
import com.charge.ocpp.sample.androidserver.LogProxyImpl
import com.charge.ocpp.sample.androidserver.startHttpServer
import com.charge.ocpp.sample.androidserver.startSocketServer
import com.charge.ocpp.sample.androidserver.startWebSocketServer
import com.charge.ocpp.sample.databinding.ActivityHomeBinding
import com.charge.ocpp.sample.socket.SocketConnectListener
import com.charge.ocpp.sample.ui.base.BaseVMActivity
import com.charge.ocpp.sample.utils.Logg
import com.charge.ocpp.sample.utils.SocketHelper
import com.safframework.kotlin.coroutines.runInBackground
import com.safframework.server.converter.gson.GsonConverter
import com.safframework.server.core.AndroidServer
import com.safframework.utils.localIPAddress

class HomeActivity :
    BaseVMActivity<ActivityHomeBinding, HomeViewModel>(ActivityHomeBinding::inflate) {

    override val mViewModel: HomeViewModel by viewModels()

    override fun initView() {
        super.initView()
        mBinding.apply {}
        // Server
        mBinding.text.text = "内网IP：${localIPAddress}:${mServerPort}提供服务"
        mBinding.startServer.setOnClickListener {
            startServer()
        }
        // Websocket
        mBinding.textWeb.text = "内网IP：${localIPAddress}:${mSocketServerPort}提供服务"
        mBinding.startWebsocket.setOnClickListener {
            startWebsocketServer()
        }
        // 客户端连接

        mBinding.connectWebsocket.setOnClickListener {
            val url = mBinding.socketClientEdt.text.toString().trim()
            if (url.isEmpty()){
                Toast.makeText(this, "url不能为null", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            connectWebSocket(url)
        }
    }

    private var androidServer: AndroidServer? = null

    private var mServerPort = 8080

    /**
     * 启动服务
     */
    private fun startServer() {
        runInBackground {
            // 关闭当前服务
            androidServer?.close()
            //  通过协程启动 AndroidServer
            androidServer = AndroidServer.Builder {
                converter {
                    GsonConverter()
                }
                logProxy {
                    LogProxyImpl
                }
                port {
                    mServerPort
                }
            }.build()
            // 启动服务
            androidServer?.let {
                // startWebSocketServer(it)
                startHttpServer(this@HomeActivity, it)
            }
        }
    }


    private var androidWebsocketServer: AndroidServer? = null

    private var mSocketServerPort = 18080

    /**
     * 启动服务
     */
    private fun startWebsocketServer() {
        runInBackground {
            // 关闭当前服务
            androidWebsocketServer?.close()
            //  通过协程启动 AndroidServer
            androidWebsocketServer = AndroidServer.Builder {
                converter {
                    GsonConverter()
                }
                logProxy {
                    LogProxyImpl
                }
                port {
                    mSocketServerPort
                }
            }.build()
            // 启动服务
            androidWebsocketServer?.let {
                // startWebSocketServer(it)
                startSocketServer(it)
            }
        }
    }

    private fun connectWebSocket(url: String) {
        SocketHelper.getInstance().connect(url, "", "", object : SocketConnectListener {
            override fun onConnected() {
                Logg.d("onConnected 已连接-> url =$url")
            }

            override fun onDisconnected() {
                Logg.d("onDisconnected 已断开-> url =$url")
            }
        })
    }


    override fun onDestroy() {
        super.onDestroy()
        androidServer?.close()
        androidWebsocketServer?.close()
    }
}