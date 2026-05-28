package com.charge.ocpp.sample.nanohttpd

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import java.io.IOException
import java.io.InputStream
import java.nio.charset.StandardCharsets


/**
 * 本地服务
 */
class LocalWebServer(val context: Context, val port: Int) : NanoHTTPD(port) {

    override fun serve(session: IHTTPSession?): Response? {
        // 默认访问根路径时返回index.html
        var requestUri = session?.uri
        if (requestUri.equals("/")){
            requestUri = "/index.html"
        }
        try {
            // 从assets文件夹读取目标文件
            val inputStream: InputStream = context.assets.open(requestUri!!.substring(1))
            val fileBytes = ByteArray(inputStream.available())
            inputStream.read(fileBytes)
            inputStream.close()
            val fileContent = String(fileBytes, StandardCharsets.UTF_8)

            // 根据文件后缀设置正确的Content-Type
            val mimeType: String? = getMimeType(requestUri)
            return newFixedLengthResponse(Response.Status.OK, mimeType, fileContent)
        } catch (e: IOException) {
            // 文件不存在时返回404
            return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404 页面未找到")
        }
    }


    // 简单的MIME类型映射，可根据需要扩展
    private fun getMimeType(uri: String): String {
        if (uri.endsWith(".html") || uri.endsWith(".htm")) {
            return "text/html"
        } else if (uri.endsWith(".css")) {
            return "text/css"
        } else if (uri.endsWith(".js")) {
            return "application/javascript"
        } else if (uri.endsWith(".png")) {
            return "image/png"
        } else if (uri.endsWith(".jpg") || uri.endsWith(".jpeg")) {
            return "image/jpeg"
        }
        return "text/plain"
    }
}