package com.common.charge.data.entity

import android.annotation.SuppressLint
import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
@Entity
data class UserInfoEntity(
    /**
     * 本地标识
     */
    @Id(assignable = true) var id: Long = 1000,

    /**
     * 昵称
     */
    var username: String,

    /**
     * 创建时间 UTC
     */
    var createTime: Long,

    /**
     * 更新时间
     */
    var updateTime: Long,

    /**
     * 等级 ,默认 10
     */
    var level: Int = 10,

    /**
     * 邮箱
     */
    var email: String,

    /**
     * 密码，MD5格式
     */
    var pswMd5: String,

    /**
     * 0:未知, 1:男, 2:女
     */
    var sex: Int = 0,

    /**
     * 手机号码
     */
    var phoneNumber: String = "",

    /**
     * token
     */
    var token: String = "",
) : java.io.Serializable
