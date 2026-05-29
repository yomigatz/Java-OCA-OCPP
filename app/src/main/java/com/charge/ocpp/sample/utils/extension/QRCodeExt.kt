package com.charge.ocpp.sample.utils.extension

import android.app.Activity.RESULT_OK
import androidx.activity.result.ActivityResult
import com.king.camera.scan.CameraScan

/**
 * @sample com.charge.ocpp.sample.ui.scan.QRCodeScanActivity 获取qrCode回调
 */
fun ActivityResult.getQRCode(callback: (String) -> Unit) {
    if (this.resultCode == RESULT_OK) {
        val data = this.data
        // 回显扫码内容
        CameraScan.parseScanResult(data)?.let {
            callback.invoke(it)
        }
    }
}