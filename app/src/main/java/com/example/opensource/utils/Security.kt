package com.example.opensource.util

import java.security.MessageDigest

object Security {
    /** Simple SHA-256 hashing so plaintext passwords are never persisted. */
    fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}