package com.charge.ocpp.sample.ui

import android.content.Intent
import androidx.activity.viewModels
import com.charge.ocpp.sample.databinding.ActivityHomeBinding
import com.charge.ocpp.sample.ui.base.BaseVMActivity
import com.charge.ocpp.sample.ui.client.ClientActivity
import com.charge.ocpp.sample.ui.server.ServerActivity

class HomeActivity :
    BaseVMActivity<ActivityHomeBinding, HomeViewModel>(ActivityHomeBinding::inflate) {

    override val mViewModel: HomeViewModel by viewModels()

    override fun initView() {
        super.initView()
        // 服务端连接
        mBinding.startServer.setOnClickListener {
            startActivity(Intent(this, ServerActivity::class.java))
        }
        // 客户端连接
        mBinding.connectWebsocket.setOnClickListener {
            startActivity(Intent(this, ClientActivity::class.java))
        }
    }
}