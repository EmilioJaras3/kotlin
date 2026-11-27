package com.example.proyecto_final_team.util

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Password hashing utility using PBKDF2WithHmacSHA256.
 * No external dependencies required (uses Android standard library).
 */
object PasswordHasher {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 100000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    fun hash(password: String): String {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        val hash = factory.generateSecret(spec).encoded
        val saltB64 = Base64.getEncoder().encodeToString(salt)
        val hashB64 = Base64.getEncoder().encodeToString(hash)
        return "$saltB64:$hashB64"
    }

    fun verify(password: String, storedHash: String): Boolean {
        // Backward compatibility: if stored value is plain text (no colon),
        // compare directly and re-hash on next login is handled by caller.
        if (!storedHash.contains(":")) {
            return password == storedHash
        }
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        return try {
            val salt = Base64.getDecoder().decode(parts[0])
            val expectedHash = Base64.getDecoder().decode(parts[1])
            val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
            val factory = SecretKeyFactory.getInstance(ALGORITHM)
            val actualHash = factory.generateSecret(spec).encoded
            // Constant-time comparison
            if (actualHash.size != expectedHash.size) return false
            var result = 0
            for (i in actualHash.indices) {
                result = result or (actualHash[i].toInt() xor expectedHash[i].toInt())
            }
            result == 0
        } catch (e: Exception) {
            false
        }
    }
}
