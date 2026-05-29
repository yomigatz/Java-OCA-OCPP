package com.charge.ocpp.sample.ui.server

import androidx.activity.viewModels
import com.charge.ocpp.sample.androidserver.LogProxyImpl
import com.charge.ocpp.sample.androidserver.startHttpServer
import com.charge.ocpp.sample.androidserver.startSocketServer
import com.charge.ocpp.sample.databinding.ActivityServerBinding
import com.charge.ocpp.sample.ui.base.BaseVMActivity
import com.charge.ocpp.sample.ui.popup.EditBottomPopup
import com.lxj.xpopup.XPopup
import com.safframework.kotlin.coroutines.runInBackground
import com.safframework.server.converter.gson.GsonConverter
import com.safframework.server.core.AndroidServer
import com.safframework.server.core.handler.socketAndWS.SocketListener
import com.safframework.server.core.log.LogManager
import com.safframework.utils.localIPAddress
import io.netty.channel.Channel
import java.net.InetSocketAddress

class ServerActivity :
    BaseVMActivity<ActivityServerBinding, ServerViewModel>(ActivityServerBinding::inflate) {

    override val mViewModel: ServerViewModel by viewModels()

    override fun initView() {
        super.initView()
        // 地址 内网IP
        mBinding.localAddress.text = "内网IP：${localIPAddress}"
        mBinding.httpPort.text = "http端口号：${mViewModel.getHttpPort()}"
        mBinding.wsPort.text = "ws端口号：${mViewModel.getWsPort()}"
        mBinding.wsPath.text = "ws Path：${mViewModel.getWsPath()}"
        // Server
        mBinding.startServer.setOnClickListener {
            startServer()
        }
        // Websocket
        mBinding.startWebsocket.setOnClickListener {
            startWebsocketServer()
        }
        // port
        mBinding.wsPort.setOnClickListener {
            // 输入port
            val port = mViewModel.getHttpPort().toString()
            XPopup.Builder(this).autoOpenSoftInput(true).moveUpToKeyboard(true)
                .isDestroyOnDismiss(true).asCustom(EditBottomPopup(this, port, {
                    mBinding.httpPort.text = "$it"
                    mViewModel.setHttpPort(it.toInt())
                })).show()
        }

        // ws port
        mBinding.wsPort.setOnClickListener {
            // 输入port
            val port = mViewModel.getWsPort().toString()
            XPopup.Builder(this).autoOpenSoftInput(true).moveUpToKeyboard(true)
                .isDestroyOnDismiss(true).asCustom(EditBottomPopup(this, port, {
                    mBinding.wsPort.text = "$it"
                    mViewModel.setWsPort(it.toInt())
                })).show()
        }
        // ws path
        mBinding.wsPath.setOnClickListener {
            // 输入path
            val path = mViewModel.getWsPath()
            XPopup.Builder(this).autoOpenSoftInput(true).moveUpToKeyboard(true)
                .isDestroyOnDismiss(true).asCustom(EditBottomPopup(this, path, {
                    mBinding.wsPath.text = it
                    mViewModel.setWsPath(it)
                })).show()
        }

        // 启动服务
        startServer()
        startWebsocketServer()
    }

    private var androidServer: AndroidServer? = null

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
                    mViewModel.getHttpPort()
                }
            }.build()
            // 启动服务
            androidServer?.let {
                // startWebSocketServer(it)
                startHttpServer(this@ServerActivity, it)
            }
        }
    }

    private var androidWebsocketServer: AndroidServer? = null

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
                    mViewModel.getWsPort()
                }
            }.build()
            // 启动服务
            androidWebsocketServer?.let {
                // startWebSocketServer(it)
                startSocketServer(it, mViewModel.getWsPath(), socketListener)
            }
        }
    }

    private val socketListener = object : SocketListener<String> {
        override fun onMessageResponseServer(msg: String, ChannelId: String) {
            runOnUiThread {
                LogManager.d("SocketService", "ChannelId = $ChannelId msg = $msg")
                mBinding.content.append("\n")
                mBinding.content.append("ChannelId[$ChannelId] -> msg = $msg")
            }
        }

        override fun onChannelConnect(channel: Channel) {
            runOnUiThread {
                val insocket = channel.remoteAddress() as InetSocketAddress
                val clientIP = insocket.address.hostAddress
                val channelId = channel.id()
                LogManager.d("SocketService", "client = $clientIP,  channelId = $channelId")
                mBinding.content.append("\n")
                mBinding.content.append("Connected -> client = $clientIP,  channelId = $channelId")
            }
        }

        override fun onChannelDisConnect(channel: Channel) {
            val ip = channel.remoteAddress().toString()
            runOnUiThread {
                LogManager.d("SocketService", "disconnect client: $ip")
                mBinding.content.append("\n")
                mBinding.content.append("Disconnect -> client = $ip,  channelId = ${channel.id()}")

            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        androidServer?.close()
        androidWebsocketServer?.close()
    }
}