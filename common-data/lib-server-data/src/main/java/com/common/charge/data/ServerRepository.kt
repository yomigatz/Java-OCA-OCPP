package com.common.charge.data

import android.app.Application
import com.common.charge.data.entity.EmailCodeEntity
import com.common.charge.data.entity.MyObjectBox
import com.common.charge.data.entity.UserInfoEntity
import io.objectbox.Box
import io.objectbox.BoxStore
import io.objectbox.kotlin.boxFor

/**
 *
 */
class ServerRepository(val context: Application) {

    /**
     * 内置MDB存放路径
     */
    val MDB_FILE_PATH = "objectbox-offline/data.mdb"

    // Set a name unique within the app, this is used to create the database directory.
    private val store: BoxStore = MyObjectBox.builder()
        .androidContext(context)
//        .initialDbFile(Factory<InputStream> {
////            Timber.d("【AppOffline】AppOfflineRepository -> initialDbFile________")
//            context.resources.assets.open(MDB_FILE_PATH)
//        })
        .name("AppOffline")
        .build()

    /**
     * 用户
     */
    private val userBox: Box<UserInfoEntity> = store.boxFor()
    private val emailCodeBox: Box<EmailCodeEntity> = store.boxFor()

    fun getUserBox() = userBox
    fun getEmailCodeBox() = emailCodeBox

}