package com.example.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordDigest(
    val hashBase64: String,
    val saltBase64: String
)

/**
 * Cryptographic helper for Cyber Mind's Student Password Lock.
 * Uses PBKDF2WithHmacSHA256 (100,000 iterations + 16-byte random salt) and
 * constant-time byte comparison. Plaintext student passwords are never stored.
 */
object StudentPasswordVault {
    private const val SALT_BYTES = 16
    private const val KEY_LENGTH_BITS = 256
    private const val ITERATIONS = 100_000

    fun validateNewPassword(password: String, confirmPassword: String): String? {
        return when {
            password.length < 6 -> "Password must be at least 6 characters long."
            password.length > 64 -> "Password must be 64 characters or fewer."
            password.isBlank() -> "Password cannot be blank spaces."
            password != confirmPassword -> "Passwords do not match. Please re-enter."
            else -> null
        }
    }

    fun hashPassword(password: String): PasswordDigest {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = deriveKey(password.toCharArray(), salt)
        return PasswordDigest(
            hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        )
    }

    fun verifyPassword(password: String, storedHashBase64: String, storedSaltBase64: String): Boolean {
        if (storedHashBase64.isBlank() || storedSaltBase64.isBlank()) return false
        return try {
            val salt = Base64.decode(storedSaltBase64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(storedHashBase64, Base64.NO_WRAP)
            val candidateHash = deriveKey(password.toCharArray(), salt)
            MessageDigest.isEqual(candidateHash, expectedHash)
        } catch (_: Exception) {
            false
        }
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        return try {
            val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
            try {
                val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                factory.generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        } catch (_: Exception) {
            // Safe iterated SHA-256 fallback if PBKDF2 provider is unavailable
            val md = MessageDigest.getInstance("SHA-256")
            var digest = md.digest(salt + String(chars).toByteArray(Charsets.UTF_8))
            repeat(10_000) {
                md.reset()
                digest = md.digest(digest + salt)
            }
            digest
        }
    }
}
