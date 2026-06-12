package com.common.charge.data.ext

import com.common.charge.data.DataManage
import com.common.charge.data.entity.EmailCodeEntity
import com.common.charge.data.entity.UserInfoEntity
import com.common.charge.data.entity.UserInfoEntity_
import io.objectbox.query.QueryBuilder

/**
 * 添加验证码
 */
fun addEmailCode(email: String, type: Int, code: String): Long {
    val box = DataManage.serverRepository.getEmailCodeBox()
    val newData = EmailCodeEntity(
        email = email,
        type = type,
        code = code,
    )
    return box.put(newData)
}

/**
 * 创建一般用户
 */
//fun getEmailCode(
//    email: String,
//    type: Int,
//): Long {
//    val box = DataManage.serverRepository.getEmailCodeBox()
//    val newData = UserInfoEntity(
//        username = username,
//        createTime = currentTime,
//        updateTime = currentTime,
//        email = email,
//        pswMd5 = pswMd5
//    )
//    return box.put(newData)
//}
