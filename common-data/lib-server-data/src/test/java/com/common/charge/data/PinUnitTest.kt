//package com.common.charge.data
//
//import com.raedian.ev.offline.JsonUtils
//import com.raedian.ev.offline.data.AppOfflinePinEntity
//import com.raedian.ev.offline.data.MyObjectBox
//import com.raedian.ev.offline.data.bean.OfflinePinBean
//import io.objectbox.Box
//import io.objectbox.BoxStore
//import io.objectbox.DebugFlags
//import io.objectbox.kotlin.boxFor
//import org.junit.After
//import org.junit.Test
//import org.junit.Before
//import java.io.File
//import java.text.SimpleDateFormat
//import java.util.Date
//
///**
// * Example local unit test, which will execute on the development machine (host).
// *
// * See [testing documentation](http://d.android.com/tools/testing).
// */
//class PinUnitTest {
//
//    private var _store: BoxStore? = null
//
//    protected val store: BoxStore
//        get() = _store!!
//
//    @Before
//    fun setUp() {
//// Delete any files in the test directory before each test to start with a clean database.
//        BoxStore.deleteAllFiles(TEST_DIRECTORY)
//        _store = MyObjectBox.builder()
//            // Use a custom directory to store the database files in.
//            .directory(TEST_DIRECTORY)
//            // Optional: add debug flags for more detailed ObjectBox log output.
//            .debugFlags(DebugFlags.LOG_QUERIES or DebugFlags.LOG_QUERY_PARAMETERS)
//            .build()
//    }
//
//
//    @After
//    fun tearDown() {
//        _store?.close()
//        _store = null
//        BoxStore.deleteAllFiles(TEST_DIRECTORY)
//    }
//
//
//    /**
//     * 构建Dev环境的离线MDB数据
//     */
//    @Test
//    fun buildDevData() {
//        log("buildDevData--______ Debug start _______")
//        val filePath = "internal-data/pin_all_debug.json"
//        val jsonStr = JsonUtils.getJsonFromFile(filePath)
//        log("buildDevData--______ Json路径为：$jsonStr ______")
//        log("buildDevData--______ Debug end ______")
//        buildOfflineMdb(jsonStr,false)
//    }
//
//    /**
//     * 构建Prod环境的离线MDB数据
//     */
//    @Test
//    fun buildProdData() {
//        log("buildProdData--______ Debug start _______")
//        val filePath = "internal-data/pin_all_release.json"
//        val jsonStr = JsonUtils.getJsonFromFile(filePath)
//        log("buildProdData--______ Json路径为：$filePath ______")
//        log("buildProdData--______ Debug end ______")
//        buildOfflineMdb(jsonStr,true)
//    }
//
//    /**
//     * @param jsonStr 需要解析Json字符串
//     * @param isProd 是否Prod环境，true: prod环境
//     */
//    fun buildOfflineMdb(jsonStr: String, isProd: Boolean) {
//        if (jsonStr.isEmpty()) {
//            throw Exception("buildOfflineMdb -> JsonStr is empty.")
//        }
//        val list = JsonUtils.jsonToArrayList(jsonStr, OfflinePinBean::class.java)
//        log("buildOfflineMdb -> list size = ${list?.size}")
//        val safeHashMap = hashMapOf<String, OfflinePinBean>()
//        var repeatCount = 0
//        list?.forEach { data ->
//            val md5Number = data.getDeviceD()
//            // 去重判断
//            safeHashMap[md5Number]?.let {
//                repeatCount++
//                log("重复数据___________${it.getDeviceD()}__________")
//                // 表示存在，需要去重
//                // 判断时间戳大小判断，最新的时间戳更大
//                log("重复数据___________cur T=${it.getDeviceT()}__________")
//                log("重复数据___________data T=${data.getDeviceT()}__________")
//                if (it.getDeviceT() > data.getDeviceT()) {
//                    safeHashMap[md5Number] = it
//                    log("重复数据___________cur T=${it.getDeviceT()}__________")
//                } else {
//                    safeHashMap[md5Number] = data
//                    log("重复数据___________data T=${data.getDeviceT()}__________")
//                }
//            } ?: let {
//                // 表示不存在,直接添加
//                safeHashMap[md5Number] = data
//            }
//        }
//        log("重复数据___________ repeatCount = ${repeatCount}__________")
//        // 存储去重后的离线数据
//        val box: Box<AppOfflinePinEntity> = store.boxFor()
//        val entities = arrayListOf<AppOfflinePinEntity>()
//        log("buildOfflineMdb list to entity start _______")
//        safeHashMap.forEach { mapData ->
//            val data = mapData.value
//            entities.add(
//                AppOfflinePinEntity(
//                    d = data.getDeviceD(),
//                    p = data.getDeviceP(),
//                    m = data.getDeviceM(),
//                    k = data.getDeviceK(),
//                    time = data.getDeviceT()
//                )
//            )
//        }
//        log("buildOfflineMdb entities size = ${entities.size}")
//        box.put(entities)
//        log("buildOfflineMdb list to entity end _______")
//        // 执行数据库文件移动到assets目录下
//        log("buildOfflineMdb moveFileByCopy start _______")
//        // mdb存放目录
//        val sourceFile = File("${TEST_PATH}/data.mdb")
//        // 移动文件到assets目录
//        val destDir = if (isProd) {
//            File("src/prod/assets/objectbox-offline/")
//        } else {
//            File("src/dev/assets/objectbox-offline/")
//        }
//        moveFileByCopy(sourceFile, destDir)
//        log("buildOfflineMdb destDir path：${destDir.absolutePath}")
//        log("buildOfflineMdb moveFileByCopy end _______")
//    }
//
//
//    @Test
//    fun buildMdbDebug() {
//        log("buildMdb--______ Debug start _______")
//        val jsonStr = JsonUtils.getJsonFromFile("internal-data/pin_all_debug.json")
//        log("buildMdb--______ Debug end ______")
//        buildOfflineMdb(jsonStr)
//    }
//
//    @Test
//    fun buildMdbRelease() {
//        log("buildMdb--______ Release start _______")
//        val jsonStr = JsonUtils.getJsonFromFile("internal-data/pin_all_release.json")
//        log("buildMdb--______ Release end ______")
//        buildOfflineMdb(jsonStr)
//    }
//
//    fun buildOfflineMdb(jsonStr: String) {
//        // 读取json数据
////        log("buildOfflineMdb start _______ jsonStr=$jsonStr")
//// all_pin
////        val jsonStr = JsonUtils.getJsonFromFile("internal-data/pin_all_release.json")
////        val jsonStr = JsonUtils.getJsonFromFile("internal-data/pin_all_debug.json")
////        val jsonStr = JsonUtils.getJsonFromFile("internal-data/pin_500.json")
////        val jsonStr = JsonUtils.getJsonFromFile(jsonPath)
//        if (jsonStr.isEmpty()) {
//            throw Exception("buildOfflineMdb -> JsonStr is empty.")
//        }
//        val list = JsonUtils.jsonToArrayList(jsonStr, OfflinePinBean::class.java)
//        log("buildOfflineMdb size = ${list?.size}")
//
//        val safeHashMap = hashMapOf<String, OfflinePinBean>()
//        var repeatCount = 0
//        list?.forEach { data ->
//            val md5Number = data.getDeviceD()
//            // 去重判断
//            safeHashMap[md5Number]?.let {
//                repeatCount++
//                log("重复数据___________${it.getDeviceD()}__________")
//                // 表示存在，需要去重
//                // 判断时间戳大小判断，最新的时间戳更大
//                log("重复数据___________cur T=${it.getDeviceT()}__________")
//                log("重复数据___________data T=${data.getDeviceT()}__________")
//                if (it.getDeviceT() > data.getDeviceT()) {
//                    safeHashMap[md5Number] = it
//                    log("重复数据___________cur T=${it.getDeviceT()}__________")
//                } else {
//                    safeHashMap[md5Number] = data
//                    log("重复数据___________data T=${data.getDeviceT()}__________")
//                }
//            } ?: let {
//                // 表示不存在,直接添加
//                safeHashMap[md5Number] = data
//            }
//        }
//        log("重复数据___________ repeatCount = ${repeatCount}__________")
//        // 存储去重后的离线数据
//        val box: Box<AppOfflinePinEntity> = store.boxFor()
//        val entities = arrayListOf<AppOfflinePinEntity>()
//        log("buildOfflineMdb list to entity start _______")
//        safeHashMap.forEach { mapData ->
//            val data = mapData.value
//            entities.add(
//                AppOfflinePinEntity(
//                    d = data.getDeviceD(),
//                    p = data.getDeviceP(),
//                    m = data.getDeviceM(),
//                    k = data.getDeviceK(),
//                    time = data.getDeviceT()
//                )
//            )
//        }
//        log("buildOfflineMdb entities size = ${entities.size}")
//        box.put(entities)
//        log("buildOfflineMdb list to entity end _______")
//        // 执行数据库文件移动到assets目录下
//        log("buildOfflineMdb moveFileByCopy start _______")
//        // mdb存放目录
//        val sourceFile = File("${TEST_PATH}/data.mdb")
//        // 移动文件到assets目录
//        val destDir = File("src/main/assets/objectbox-offline/")
//        moveFileByCopy(sourceFile, destDir)
//        log("buildOfflineMdb moveFileByCopy end _______")
//    }
//
//    fun moveFileByCopy(sourceFile: File, destDir: File): Boolean {
//        log("moveFileByCopy 11111")
//        if (!sourceFile.exists()) {
//            log("moveFileByCopy 源文件不存在")
//            return false
//        }
//        if (!destDir.exists()) {
//            destDir.mkdirs()
//        }
//
//        val targetFile = File(destDir, sourceFile.name)
//
//        try {
//            // 复制文件，overwrite 参数为 true 表示覆盖目标路径已存在的文件
//            sourceFile.copyTo(targetFile, overwrite = true)
//            // 复制成功后删除原文件
//            val deleteSuccess = sourceFile.delete()
//
//            if (deleteSuccess) {
//                log("文件移动（通过复制）成功: ${targetFile.absolutePath}")
//                return true
//            } else {
//                log("文件复制成功，但删除原文件失败。原文件仍保留。")
//                // 可选：如果删除失败，你可以选择删除已复制的文件以保持原子性
//                // targetFile.delete()
//                return false
//            }
//        } catch (e: Exception) {
//            log("文件移动过程中发生错误: ${e.message}")
//            return false
//        }
//    }
//
//    /**
//     * 打印日志
//     */
//    fun log(message: String) {
//        println("【${getCurrentTime()}】: $message")
//    }
//
//    private val sdf = SimpleDateFormat()
//
//    /**
//     * 当前
//     */
//    fun getCurrentTime(): String {
//        sdf.applyPattern("yyyy-MM-dd HH:mm:ss")
//        val date = Date(System.currentTimeMillis())
//        return sdf.format(date)
//    }
//
//    companion object {
//        private val TEST_PATH = "offline"
//        private val TEST_DIRECTORY = File(TEST_PATH)
//    }
//}