package com.charge.ocpp.sample.androidserver

/**
 *  * 500	服务器繁忙
 *  * 501	请求参数异常
 *  * 502	服务调用失败
 *  * 503	请勿多次提交
 */
enum class HttpCode(val code: Int, val msg: String) {
    CODE_SUCCEED(200, "请求成功"),
    CODE_500(500, "服务器繁忙"),
    CODE_501(501, "请求参数异常"),
    CODE_502(502, "服务调用失败"),
    CODE_503(503, "请勿多次提交"),
    CODE_2000(2000, "请输入正确的邮箱"),
    CODE_2001(2001, "验证码类型有误"),
    CODE_2002(2002, "验证码发送失败"),
}