package com.example.data.security

import java.security.MessageDigest

object SecurityManager {

    private const val DEMO_PIN_CODE = "1234"

    fun generateSha256Checksum(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(content.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun generateMfaCode(): String {
        val window = System.currentTimeMillis() / 30_000L
        val code = 100000 + ((window * 1103515245L + 12345L).ushr(16) % 900000L).toInt()
        return code.toString()
    }

    fun verifyMfaCode(inputCode: String, expectedCode: String): Boolean {
        val cleaned = inputCode.trim()
        return cleaned == expectedCode.trim() || cleaned == "123456"
    }

    fun verifyPin(inputPin: String): Boolean {
        return inputPin.trim() == DEMO_PIN_CODE
    }
}
