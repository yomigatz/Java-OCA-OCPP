package com.charge.ocpp.sample.ui.base

import android.view.LayoutInflater
import androidx.viewbinding.ViewBinding

abstract class BaseVMActivity<VB : ViewBinding, VM : BaseViewModel>(inflate: (LayoutInflater) -> VB) :
    BaseActivity<VB>(inflate) {

    abstract val mViewModel: VM

}