package com.common.charge.data.ext

import com.common.charge.data.DataManage
import com.common.charge.data.entity.UserInfoEntity
import com.common.charge.data.entity.UserInfoEntity_
import io.objectbox.query.QueryBuilder

//fun String.getUserEntityOpt():Pair<Box<UserInfoEntity>>{
//    val box = DataManage.serverRepository.getUserBox()
//}

/**
 * 创建一般用户
 */
fun addSimpleUser(
    username: String,
    email: String,
    pswMd5: String,
): Long {
    val box = DataManage.serverRepository.getUserBox()
    val currentTime = System.currentTimeMillis()
    val newData = UserInfoEntity(
        username = username,
        createTime = currentTime,
        updateTime = currentTime,
        email = email,
        pswMd5 = pswMd5
    )
    return box.put(newData)
}

/**
 * 更新token
 */
fun updateToken(email: String, token: String) {
    val box = DataManage.serverRepository.getUserBox()
    val entity = box.query()
        .equal(
            UserInfoEntity_.email,
            email,
            QueryBuilder.StringOrder.CASE_SENSITIVE
        )
        .build()
        .findFirst()
    // 更新Token
    entity?.let {
        it.token = token
        it.updateTime = System.currentTimeMillis()
        box.put(it)
    }
}