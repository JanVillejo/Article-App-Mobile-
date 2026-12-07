package com.example.articleapp.data.repositories.auth

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.example.articleapp.data.repositories.ArticleRepository
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
object Auth {

    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_NAME = "account_name"
    private const val KEY_EMAIL = "account_email"
    private const val KEY_SALT = "account_salt"
    private const val KEY_HASH = "account_hash"
    private const val KEY_LOGGED_IN = "logged_in"

    private const val NOT_READY = "Something went wrong. Please try again."

    private var prefs: SharedPreferences? = null

    fun initialize(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isLoggedIn(): Boolean = prefs?.getBoolean(KEY_LOGGED_IN, false) ?: false

    private fun hasAccount(): Boolean = prefs?.contains(KEY_EMAIL) == true

    fun signUp(name: String, email: String, password: String): String? {
        val p = prefs ?: return NOT_READY
        if (hasAccount()) return "An account already exists on this phone. Please log in."

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        p.edit()
            .putString(KEY_NAME, name.trim())
            .putString(KEY_EMAIL, email.trim().lowercase())
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, hash(password, salt))
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()

        ArticleRepository.setProfileName(name.trim())
        return null
    }
    fun logIn(email: String, password: String): String? {
        val p = prefs ?: return NOT_READY
        if (!hasAccount()) return "No account found. Go back and tap Get Started to create one."

        val salt = Base64.decode(p.getString(KEY_SALT, "").orEmpty(), Base64.NO_WRAP)
        val savedHash = p.getString(KEY_HASH, "").orEmpty()

        val emailMatches = p.getString(KEY_EMAIL, null) == email.trim().lowercase()
        val passwordMatches = MessageDigest.isEqual(
            savedHash.toByteArray(),
            hash(password, salt).toByteArray()
        )
        if (!emailMatches || !passwordMatches) return "Wrong email or password."

        p.edit().putBoolean(KEY_LOGGED_IN, true).apply()
        p.getString(KEY_NAME, null)?.let { ArticleRepository.setProfileName(it) }
        return null
    }

    private fun hash(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 10_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun logOut() {
        val p = prefs ?: return

        p.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .apply()
    }
}