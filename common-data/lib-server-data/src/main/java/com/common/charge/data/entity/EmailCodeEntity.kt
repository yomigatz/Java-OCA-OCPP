package com.common.charge.data.entity

import android.annotation.SuppressLint
import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
@Entity
data class EmailCodeEntity(
    /**
     * 本地标识
     */
    @Id(assignable = true) var id: Long = 0,

    /**
     * 昵称
     */
    var email: String,

    /**
     * 创建时间 UTC
     */
    var code: String,

    /**
     * 类型
     */
    var type: Int,

    /**
     * 创建时间 UTC
     */
    var createTime: Long = System.currentTimeMillis(),

) : java.io.Serializable
