package com.charge.ocpp.sample.androidserver

import com.charge.ocpp.sample.utils.TimeUtils2
import com.safframework.server.core.http.Response
import org.json.JSONObject


/**
 * http响应
 */
fun Response.httpResponse(httpCode: HttpCode) = commonHttpResponse(this, httpCode.code, httpCode.msg)

/**
 * {
 *     "status": 200,
 *     "message": "成功",
 *     "timestamp": "2023-04-26 13:14:16",
 *     "data": null
 * }
 */
fun commonHttpResponse(response: Response, status: Int, message: String = "失败"): Response {
    val errorJsonObject = JSONObject()
    errorJsonObject.put("status", status)
    errorJsonObject.put("message", message)
    errorJsonObject.put("timestamp", TimeUtils2.getCurrentTime())
    errorJsonObject.put("data", null)
    return response.setBodyText(errorJsonObject.toString())
}

/**
 * 无Data成功
 */
fun Response.httpSucceedNoData() = this.httpResponse(HttpCode.CODE_SUCCEED)