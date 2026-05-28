package com.charge.ocpp.sample.ui.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.charge.ocpp.sample.extension.ViewBindingUtil.withLifecycleOwner

abstract class BaseActivity<VB : ViewBinding>(private val inflate: (LayoutInflater) -> VB) :
    AppCompatActivity(), IUiListener {

    lateinit var mBinding: VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = inflate(layoutInflater)
        mBinding.withLifecycleOwner(this)
        setContentView(mBinding.root)

        //初始化
        initPreData()
        initImmersionBar()
        initView()
        initUiState()
        initData()
    }

    /**
     * 初始化数据
     */
    override fun initPreData() {}

    /**
     * 沉浸式住状态栏
     */
    open fun initImmersionBar() {}

    /**
     * View初始化
     */
    override fun initView() {}

    /**
     * Ui状态
     */
    override  fun initUiState() {}

    /**
     * 数据初始化
     */
    override fun initData() {}

    /**
     * 关闭当前页面
     */
    open fun back() {
        this.finish()
    }

    /**
     * 和 setContentView 对应的方法
     */
    open fun getContentView(): ViewGroup? {
        return findViewById(Window.ID_ANDROID_CONTENT)
    }
}