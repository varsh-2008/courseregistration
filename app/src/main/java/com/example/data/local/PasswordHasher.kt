package com.example.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object PasswordHasher {
  fun generateSalt(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.getEncoder().encodeToString(bytes)
  }

  fun hashPassword(password: String, salt: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val input = "$salt:$password".toByteArray(Charsets.UTF_8)
    val hashed = digest.digest(input)
    return Base64.getEncoder().encodeToString(hashed)
  }

  fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
    return hashPassword(password, salt) == expectedHash
  }
}
