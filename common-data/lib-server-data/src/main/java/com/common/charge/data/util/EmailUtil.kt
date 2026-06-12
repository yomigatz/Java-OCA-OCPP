package com.common.charge.data.util


import org.simplejavamail.api.mailer.config.TransportStrategy
import org.simplejavamail.email.EmailBuilder
import org.simplejavamail.mailer.MailerBuilder

/**
 * 邮件发送工具类
 *
 * 使用前请确保：
 * 1. 在 AndroidManifest.xml 中添加网络权限：<uses-permission android:name="android.permission.INTERNET" />
 * 2. 发件邮箱需要开启 SMTP 服务并获取授权码（不是登录密码）
 *
 * @author Your Name
 */
object EmailUtil {

    /**
     * 邮件配置类
     * @param host SMTP 服务器地址，如 smtp.qq.com、smtp.163.com、smtp.gmail.com
     * @param port 端口号，一般 SSL 使用 465，TLS 使用 587
     * @param username 发件人邮箱完整地址
     * @param password 邮箱授权码（不是登录密码）
     * @param fromName 发件人显示名称
     */
    data class MailConfig(
        val host: String,
        val port: Int,
        val username: String,
        val password: String,
        val fromName: String = ""
    )

    /**
     * 发送简单文本邮件（无附件、无 HTML）
     *
     * @param config 邮件服务器配置
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件正文（纯文本）
     * @param toName 收件人显示名称（可选）
     * @return true 发送成功，false 发送失败
     */
    fun sendSimpleTextMail(
        config: MailConfig,
        to: String,
        subject: String,
        content: String,
        toName: String = ""
    ): Boolean {
        return try {
            // 构建邮件内容
            val email = EmailBuilder.startingBlank()
                .from(config.fromName.ifEmpty { config.username }, config.username)
                .to(toName.ifEmpty { to }, to)
                .withSubject(subject)
                .withPlainText(content)
                .buildEmail()

            // 构建邮件发送器并发送
            MailerBuilder
                .withSMTPServer(config.host, config.port, config.username, config.password)
                .withTransportStrategy(
                    if (config.port == 465) TransportStrategy.SMTPS else TransportStrategy.SMTP_TLS
                )
                .buildMailer()
                .sendMail(email)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 发送 HTML 格式邮件
     *
     * @param config 邮件服务器配置
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent HTML 格式的邮件正文
     * @param plainTextAlternative 纯文本备用内容（当邮件客户端不支持 HTML 时显示）
     * @param toName 收件人显示名称（可选）
     * @return true 发送成功，false 发送失败
     */
    fun sendHtmlMail(
        config: MailConfig,
        to: String,
        subject: String,
        htmlContent: String,
        plainTextAlternative: String = "您的邮件客户端不支持查看 HTML 邮件",
        toName: String = ""
    ): Boolean {
        return try {
            val email = EmailBuilder.startingBlank()
                .from(config.fromName.ifEmpty { config.username }, config.username)
                .to(toName.ifEmpty { to }, to)
                .withSubject(subject)
                .withHTMLText(htmlContent)
                .withPlainText(plainTextAlternative)  // 提供纯文本备用，提高兼容性
                .buildEmail()

            MailerBuilder
                .withSMTPServer(config.host, config.port, config.username, config.password)
                .withTransportStrategy(
                    if (config.port == 465) TransportStrategy.SMTPS else TransportStrategy.SMTP_TLS
                )
                .buildMailer()
                .sendMail(email)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 发送邮件到多个收件人（支持抄送、密送）
     *
     * @param config 邮件服务器配置
     * @param toList 主要收件人列表（Pair<显示名称, 邮箱地址>）
     * @param subject 邮件主题
     * @param content 邮件正文
     * @param ccList 抄送收件人列表（可选）
     * @param bccList 密送收件人列表（可选）
     * @param isHtml 正文是否为 HTML 格式
     * @return true 发送成功，false 发送失败
     */
    fun sendMailToMultipleRecipients(
        config: MailConfig,
        toList: List<Pair<String, String>>,
        subject: String,
        content: String,
        ccList: List<Pair<String, String>> = emptyList(),
        bccList: List<Pair<String, String>> = emptyList(),
        isHtml: Boolean = false
    ): Boolean {
        return try {
            var emailBuilder = EmailBuilder.startingBlank()
                .from(config.fromName.ifEmpty { config.username }, config.username)
                .withSubject(subject)

            // 添加主要收件人
            for ((name, address) in toList) {
                emailBuilder.to(name.ifEmpty { address }, address)
            }

            // 添加抄送收件人
            for ((name, address) in ccList) {
                emailBuilder.cc(name.ifEmpty { address }, address)
            }

            // 添加密送收件人
            for ((name, address) in bccList) {
                emailBuilder.bcc(name.ifEmpty { address }, address)
            }

            // 设置正文
            emailBuilder = if (isHtml) {
                emailBuilder.withHTMLText(content)
            } else {
                emailBuilder.withPlainText(content)
            }

            val email = emailBuilder.buildEmail()

            MailerBuilder
                .withSMTPServer(config.host, config.port, config.username, config.password)
                .withTransportStrategy(
                    if (config.port == 465) TransportStrategy.SMTPS else TransportStrategy.SMTP_TLS
                )
                .buildMailer()
                .sendMail(email)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}