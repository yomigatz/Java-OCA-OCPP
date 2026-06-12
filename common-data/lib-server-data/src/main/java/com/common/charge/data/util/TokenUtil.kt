package com.common.charge.data.util

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.*
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

/**
 * Token 生成工具类
 *
 * 支持多种 Token 类型：
 * 1. 随机安全 Token（用于邮件验证链接、重置密码等）
 * 2. JWT 风格的加密 Token（带有效期的认证令牌）
 * 3. HMAC 签名 Token（API 请求签名验证）
 */
object TokenUtil {

    private const val CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    private const val SECURE_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()"

    // 默认 HMAC 密钥（实际使用中应该从配置文件或环境变量获取）
    private const val DEFAULT_HMAC_KEY = "your-secret-key-for-hmac-signature"

    // JWT 密钥（实际使用中应该更复杂且保密）
    private const val DEFAULT_JWT_SECRET = "your-jwt-secret-key-minimum-256-bits"

    /**
     * 生成随机 Token（纯字母数字）
     *
     * @param length Token 长度，默认 32 位
     * @return 随机字符串
     */
    fun generateRandomToken(length: Int = 32): String {
        val random = SecureRandom()
        return StringBuilder(length).apply {
            repeat(length) {
                append(CHARSET[random.nextInt(CHARSET.length)])
            }
        }.toString()
    }

    /**
     * 生成高安全性随机 Token（包含特殊字符）
     *
     * @param length Token 长度，默认 32 位
     * @return 高安全性随机字符串
     */
    fun generateSecureToken(length: Int = 32): String {
        val random = SecureRandom()
        return StringBuilder(length).apply {
            repeat(length) {
                append(SECURE_CHARSET[random.nextInt(SECURE_CHARSET.length)])
            }
        }.toString()
    }

    /**
     * 生成 UUID Token
     *
     * @param withHyphen 是否包含连字符，默认 true
     * @return UUID 字符串
     */
    fun generateUUIDToken(withHyphen: Boolean = true): String {
        val uuid = UUID.randomUUID().toString()
        return if (withHyphen) uuid else uuid.replace("-", "")
    }

    /**
     * 生成邮件验证专用 Token（带时间戳和邮箱哈希）
     *
     * @param email 邮箱地址
     * @param secretKey 密钥
     * @param expirationHours 有效期（小时）
     * @return Token 字符串
     */
    fun generateEmailVerificationToken(
        email: String,
        secretKey: String = DEFAULT_JWT_SECRET,
        expirationHours: Int = 24
    ): String {
        val timestamp = System.currentTimeMillis()
        val expiration = timestamp + (expirationHours * 3600 * 1000L)

        // 组合数据：邮箱 + 过期时间 + 时间戳
        val data = "$email|$expiration|$timestamp"

        // 生成 HMAC 签名
        val signature = generateHMAC(data, secretKey)

        // 组合最终 Token（Base64 编码）
        val tokenRaw = "$data|$signature"
        return Base64.encodeToString(tokenRaw.toByteArray(), Base64.NO_WRAP or Base64.URL_SAFE)
    }

    /**
     * 验证邮件 Token
     *
     * @param token 待验证的 Token
     * @param secretKey 密钥（必须与生成时一致）
     * @return 验证结果，包含邮箱地址和是否有效
     */
    fun verifyEmailToken(token: String, secretKey: String = DEFAULT_JWT_SECRET): EmailVerificationResult {
        return try {
            // 解码 Token
            val decoded = String(Base64.decode(token, Base64.URL_SAFE))
            val parts = decoded.split("|")

            if (parts.size != 4) {
                return EmailVerificationResult(false, null, "Token 格式错误")
            }

            val email = parts[0]
            val expiration = parts[1].toLong()
            val timestamp = parts[2].toLong()
            val signature = parts[3]

            // 验证签名
            val data = "$email|$expiration|$timestamp"
            val expectedSignature = generateHMAC(data, secretKey)

            if (signature != expectedSignature) {
                return EmailVerificationResult(false, email, "签名验证失败")
            }

            // 验证是否过期
            val currentTime = System.currentTimeMillis()
            if (currentTime > expiration) {
                return EmailVerificationResult(false, email, "Token 已过期")
            }

            EmailVerificationResult(true, email, "验证成功")
        } catch (e: Exception) {
            EmailVerificationResult(false, null, "Token 解析失败: ${e.message}")
        }
    }

    /**
     * 生成 JWT 风格 Token（用于用户认证）
     *
     * @param userId 用户 ID
     * @param extraClaims 额外声明信息
     * @param expirationHours 有效期（小时）
     * @param secretKey 密钥
     * @return JWT Token 字符串
     */
    fun generateJwtToken(
        userId: String,
        extraClaims: Map<String, Any> = emptyMap(),
        expirationHours: Int = 2,
        secretKey: String = DEFAULT_JWT_SECRET
    ): String {
        val header = mapOf(
            "alg" to "HS256",
            "typ" to "JWT"
        )

        val now = System.currentTimeMillis() / 1000
        val payload = mutableMapOf<String, Any>(
            "sub" to userId,
            "iat" to now,
            "exp" to now + (expirationHours * 3600),
            "jti" to generateUUIDToken(false) // 唯一标识
        )
        payload.putAll(extraClaims)

        // 编码 Header 和 Payload
        val headerEncoded = base64UrlEncode(header.toString())
        val payloadEncoded = base64UrlEncode(payload.toString())

        // 生成签名
        val signatureInput = "$headerEncoded.$payloadEncoded"
        val signature = generateHMAC(signatureInput, secretKey)
        val signatureEncoded = base64UrlEncode(signature)

        return "$headerEncoded.$payloadEncoded.$signatureEncoded"
    }

    /**
     * 验证 JWT Token
     *
     * @param token JWT Token
     * @param secretKey 密钥
     * @return 验证结果
     */
    fun verifyJwtToken(token: String, secretKey: String = DEFAULT_JWT_SECRET): JwtVerificationResult {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) {
                return JwtVerificationResult(false, null, "Token 格式错误")
            }

            val headerEncoded = parts[0]
            val payloadEncoded = parts[1]
            val signatureEncoded = parts[2]

            // 验证签名
            val signatureInput = "$headerEncoded.$payloadEncoded"
            val expectedSignature = generateHMAC(signatureInput, secretKey)
            val expectedSignatureEncoded = base64UrlEncode(expectedSignature)

            if (signatureEncoded != expectedSignatureEncoded) {
                return JwtVerificationResult(false, null, "签名验证失败")
            }

            // 解析 Payload
            val payloadJson = String(Base64.decode(payloadEncoded, Base64.URL_SAFE))
            val payloadMap = parseJsonToMap(payloadJson)

            // 验证过期时间
            val exp = payloadMap["exp"] as? Long ?: return JwtVerificationResult(false, null, "缺少过期时间")
            val currentTime = System.currentTimeMillis() / 1000

            if (currentTime > exp) {
                return JwtVerificationResult(false, null, "Token 已过期")
            }

            val userId = payloadMap["sub"] as? String
            JwtVerificationResult(true, userId, "验证成功", payloadMap)
        } catch (e: Exception) {
            JwtVerificationResult(false, null, "验证失败: ${e.message}")
        }
    }

    /**
     * 生成 HMAC 签名
     *
     * @param data 待签名的数据
     * @param key 密钥
     * @return 十六进制签名字符串
     */
    fun generateHMAC(data: String, key: String): String {
        return try {
            val mac = Mac.getInstance("HmacSHA256")
            val secretKey: SecretKey = SecretKeySpec(key.toByteArray(), "HmacSHA256")
            mac.init(secretKey)
            val hmacData = mac.doFinal(data.toByteArray())
            bytesToHex(hmacData)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    /**
     * 生成 SHA-256 哈希
     *
     * @param input 输入字符串
     * @return 哈希值（十六进制）
     */
    fun sha256Hash(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(input.toByteArray())
            bytesToHex(hash)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    /**
     * 生成一次性密码（OTP）
     *
     * @param length 密码长度，默认 6 位
     * @return 数字密码
     */
    fun generateOTP(length: Int = 6): String {
        val random = SecureRandom()
        val digits = "0123456789"
        return StringBuilder(length).apply {
            repeat(length) {
                append(digits[random.nextInt(digits.length)])
            }
        }.toString()
    }

    /**
     * 生成带有时间限制的一次性密码（TOTP 简化版）
     *
     * @param key 用户密钥
     * @param timeStep 时间步长（秒），默认 30
     * @return 6 位数字密码
     */
    fun generateTOTP(key: String, timeStep: Long = 30): String {
        val currentTime = System.currentTimeMillis() / 1000
        val counter = currentTime / timeStep
        val data = counter.toString()
        val hmac = generateHMAC(data, key)
        // 取 HMAC 的后6位作为密码
        val otp = hmac.takeLast(6)
        return otp
    }

    // ==================== 辅助方法 ====================

    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hexChars[i * 2] = "0123456789abcdef"[v ushr 4]
            hexChars[i * 2 + 1] = "0123456789abcdef"[v and 0x0F]
        }
        return String(hexChars)
    }

    private fun base64UrlEncode(input: String): String {
        return Base64.encodeToString(input.toByteArray(), Base64.URL_SAFE or Base64.NO_WRAP)
    }

    private fun base64UrlEncode(input: ByteArray): String {
        return Base64.encodeToString(input, Base64.URL_SAFE or Base64.NO_WRAP)
    }

    private fun parseJsonToMap(json: String): Map<String, Any> {
        // 简化实现：实际项目中应使用 Gson 或 Moshi
        // 这里简单演示，实际需要完整 JSON 解析库
        val map = mutableMapOf<String, Any>()
        val trimmed = json.trim().removeSurrounding("{", "}")
        if (trimmed.isNotEmpty()) {
            val pairs = trimmed.split(",")
            for (pair in pairs) {
                val parts = pair.split(":")
                if (parts.size == 2) {
                    val key = parts[0].trim().removeSurrounding("\"")
                    val value = parts[1].trim().removeSurrounding("\"")
                    map[key] = value
                }
            }
        }
        return map
    }
}

/**
 * 邮件验证结果
 */
data class EmailVerificationResult(
    val isValid: Boolean,      // 是否有效
    val email: String?,        // 邮箱地址
    val message: String        // 结果说明
)

/**
 * JWT 验证结果
 */
data class JwtVerificationResult(
    val isValid: Boolean,      // 是否有效
    val userId: String?,       // 用户 ID
    val message: String,       // 结果说明
    val claims: Map<String, Any> = emptyMap()  // 其他声明信息
)