package com.charge.ocpp.sample.ui.popup

import android.annotation.SuppressLint
import android.content.Context
import android.text.method.DigitsKeyListener
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.charge.ocpp.sample.R
import com.charge.ocpp.sample.databinding.PopupEditBottomBinding
import com.charge.ocpp.sample.utils.extension.setNavigationState
import com.lxj.xpopup.core.BottomPopupView

/**
 * 带编辑的pop
 */
@SuppressLint("ViewConstructor")
class EditBottomPopup(
    context: Context,
    val preContent: String,
    val listener: (String) -> Unit,
    val type: Int = 0
) :
    BottomPopupView(context) {

    lateinit var mBinding: PopupEditBottomBinding

    override fun getImplLayoutId(): Int {
        return R.layout.popup_edit_bottom
    }

    override fun addInnerContent() {
        super.addInnerContent()
        mBinding = PopupEditBottomBinding.bind(getPopupImplView())
        this.dialog.setNavigationState(mBinding.root)
        mBinding.send.setOnClickListener {
            listener.invoke(getComment())
            dismiss()
        }
        mBinding.etComment.apply {
            if (type == 1) {
                // 数字
                this.keyListener = DigitsKeyListener.getInstance("0123456789")
            } else if (type == 2) {
                // ip地址
                this.keyListener = DigitsKeyListener.getInstance("0123456789.")
            }
            this.setText(preContent)
            this.postDelayed({
                this.setSelection(preContent.length)
            }, 100L)
        }
        mBinding.send.isVisible = !preContent.isEmpty()
        mBinding.etComment.doAfterTextChanged {
            val content = it.toString().trim()
            mBinding.send.isVisible = !content.isEmpty()
        }
    }

    /**
     * 获取输入内容
     */
    fun getComment(): String = mBinding.etComment.text.toString().trim()

}