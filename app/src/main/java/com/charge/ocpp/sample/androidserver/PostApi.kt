package com.charge.ocpp.sample.androidserver

import com.charge.ocpp.sample.utils.Logg
import com.common.arch.utils.ValidateParamUtils
import com.common.charge.data.ext.addEmailCode
import com.common.charge.data.util.EmailUtil
import com.safframework.server.core.http.Request
import com.safframework.server.core.http.Response
import org.json.JSONObject
import kotlin.random.Random

/**
 * post请求
 * 发送验证码
 */
fun onSendEmail(request: Request, response: Response): Response {
    try {
        Logg.d("${request.url()} -> ${request.content()}")
        val body = JSONObject(request.content())
        val email = body.optString("email", "")
        if (!ValidateParamUtils.validateEmail(email)) {
            return response.httpResponse(HttpCode.CODE_2000)
        }

        // 1:注册 2:忘记密码 3:重置密码
        val type = body.optInt("type", 0)
        // 验证码
        val code = generateFourDigitNumber().toString()
        if (type == 1) {
            // 保存验证码
            addEmailCode(email, type, code)
            // 注册
            val result = EmailUtil.sendSimpleTextMail(
                getMailConfig(),
                email,
                "SWHOST测试注册验证码",
                "注册验证码是：$code",
                email
            )
            return if (result) response.httpSucceedNoData() else response.httpResponse(HttpCode.CODE_2002)
        } else if (type == 2) {
            // 保存验证码
            addEmailCode(email, type, code)
            // 忘记密码
            val result = EmailUtil.sendSimpleTextMail(
                getMailConfig(),
                email,
                "SWHOST测试忘记密码验证码",
                "忘记密码验证码是：$code",
                email
            )
            return if (result) response.httpSucceedNoData() else response.httpResponse(HttpCode.CODE_2002)
        } else if (type == 3) {
            // 保存验证码
            addEmailCode(email, type, code)
            // 重置密码
            val result = EmailUtil.sendSimpleTextMail(
                getMailConfig(),
                email,
                "SWHOST测试重置密码验证码",
                "重置密码验证码是：$code",
                email
            )
            return if (result) response.httpSucceedNoData() else response.httpResponse(HttpCode.CODE_2002)
        } else {
            return response.httpResponse(HttpCode.CODE_2001)
        }
    } catch (e: Exception) {
        Logg.d("Exception -> ${e.message.toString()}")

        return response.httpResponse(HttpCode.CODE_500)
    }
}

/**
 * swhost@163.com 配置
 */
private fun getMailConfig() = EmailUtil.MailConfig(
    "smtp.163.com",
    465,
    "swhost@163.com",
    "RVaitSkmg3hrnQm3",
    "测试SWHOST"
)

/**
 * 生成 100000..999999 之间的随机整数
 */
private fun generateFourDigitNumber(): Int {
    // 生成 100000..999999 之间的随机整数
    return Random.nextInt(100000, 1000000)
}

/**
 * 注册
 */
fun onRegister(request: Request, response: Response): Response {
    return response
}

/**
 * 登录
 */
fun onLogin(request: Request, response: Response): Response {
    return response
}