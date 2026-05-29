package com.charge.ocpp.sample.ui.client

import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.charge.ocpp.sample.databinding.ActivityClientBinding
import com.charge.ocpp.sample.socket.SocketConnectListener
import com.charge.ocpp.sample.ui.base.BaseVMActivity
import com.charge.ocpp.sample.ui.popup.EditBottomPopup
import com.charge.ocpp.sample.ui.scan.QRCodeScanActivity
import com.charge.ocpp.sample.utils.Logg
import com.charge.ocpp.sample.utils.SocketHelper
import com.charge.ocpp.sample.utils.extension.getQRCode
import com.king.camera.scan.CameraScan
import com.lxj.xpopup.XPopup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ClientActivity :
    BaseVMActivity<ActivityClientBinding, ClientViewModel>(ActivityClientBinding::inflate) {

    override val mViewModel: ClientViewModel by viewModels()

    override fun initView() {
        super.initView()
        mBinding.apply {}

        // 客户端连接
        mBinding.connect.setOnClickListener {
            val url = mBinding.socketClientEdt.text.toString().trim()
            if (url.isEmpty()) {
                Toast.makeText(this, "url不能为null", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // 连接设备
            connectWebSocket(url)
        }

        // 断开连接
        mBinding.disconnect.setOnClickListener {
            SocketHelper.getInstance().disconnectSocket()
        }

        // 扫码
        mBinding.scan.setOnClickListener {
            QRCodeScanActivity.startScan(this@ClientActivity, scanLauncher)
        }

        // 手动输入
        mBinding.socketClientEdt.setOnClickListener {
            if (SocketHelper.getInstance().isConnectStatus) {
                showDisconnectDialog()
            } else {
                // 输入ip地址
                val url = mViewModel.lInputUrl.value ?: ""
                XPopup.Builder(this)
                    .autoOpenSoftInput(true)
                    .moveUpToKeyboard(true)
                    .isDestroyOnDismiss(true)
                    .asCustom(
                        EditBottomPopup(
                            this, url,
                            {
                                updateUrl(it)
                            },
                        )
                    ).show()
            }
        }

        // 发送按钮
        mBinding.send.setOnClickListener {
            val text = mBinding.inputContentEdt.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            SocketHelper.getInstance().sendText(text)
        }
    }

    /**
     * 扫描页面回调
     */
    val scanLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result.getQRCode {
                updateUrl(it)
            }
        }

    override fun initUiState() {
        super.initUiState()
        mViewModel.lIsConnected.observe(this) {
            // 按钮状态
            mBinding.connect.isVisible = !it
            mBinding.connectedLayout.isVisible = it
        }

        mViewModel.lInputUrl.observe(this) {
            mBinding.socketClientEdt.text = it
        }
    }

    /**
     * 断开提示
     */
    private fun showDisconnectDialog() {
        XPopup.Builder(this).asConfirm(
            "断开连接", "是否断开连接？", "取消", "确定", {
                SocketHelper.getInstance().disconnectSocket()
            }, {

            }, false
        ).show()
    }

    /**
     * 更新url
     */
    private fun updateUrl(url: String) {
        mViewModel.lInputUrl.value = url
    }

    private fun connectWebSocket(url: String) {
        SocketHelper.getInstance().connect(url, "", "", object : SocketConnectListener {
            override fun onConnected() {
                Logg.d("onConnected 已连接-> url =$url")
                lifecycleScope.launch(Dispatchers.Main) {
                    mViewModel.lIsConnected.value = true
                    Toast.makeText(this@ClientActivity, "连接成功", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onDisconnected() {
                Logg.d("onDisconnected 已断开-> url =$url")
                lifecycleScope.launch(Dispatchers.Main) {
                    mViewModel.lIsConnected.value = false
                    Toast.makeText(this@ClientActivity, "断开连接", Toast.LENGTH_SHORT).show()
                }

            }
        })
    }


    override fun onDestroy() {
        super.onDestroy()
        // 退出页面断开
        if (SocketHelper.getInstance().isConnectStatus) {
            SocketHelper.getInstance().disconnectSocket()
        }
    }
}