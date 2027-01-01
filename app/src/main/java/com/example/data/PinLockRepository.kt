package com.example.data

import android.content.Context
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom

object PinLockHasher {
    private val secureRandom = SecureRandom()

    fun isValidPin(pin: String): Boolean =
        pin.length in 4..8 && pin.all { it in '0'..'9' }

    fun generateSaltHex(): String {
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        return salt.toHex()
    }

    fun hashPin(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$pin".toByteArray(StandardCharsets.UTF_8)
        return digest.digest(input).toHex()
    }

    fun verifyPin(pin: String, saltHex: String, expectedHashHex: String): Boolean {
        if (saltHex.isBlank() || expectedHashHex.isBlank()) return false
        val actual = hashPin(pin, saltHex).toByteArray(StandardCharsets.UTF_8)
        val expected = expectedHashHex.toByteArray(StandardCharsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun ByteArray.toHex(): String =
        joinToString(separator = "") { byte -> "%02x".format(byte) }
}

class PinLockRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isPinSet(): Boolean =
        !prefs.getString(KEY_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_HASH, null).isNullOrBlank()

    fun savePin(pin: String) {
        require(PinLockHasher.isValidPin(pin)) { "PIN must be 4 to 8 digits." }
        val salt = PinLockHasher.generateSaltHex()
        val hash = PinLockHasher.hashPin(pin, salt)
        prefs.edit()
            .putString(KEY_SALT, salt)
            .putString(KEY_HASH, hash)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_SALT, null) ?: return false
        val hash = prefs.getString(KEY_HASH, null) ?: return false
        return PinLockHasher.verifyPin(pin, salt, hash)
    }

    fun clearPin() {
        prefs.edit()
            .remove(KEY_SALT)
            .remove(KEY_HASH)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "clipspark-security"
        private const val KEY_SALT = "pin_salt"
        private const val KEY_HASH = "pin_hash"
    }
}
