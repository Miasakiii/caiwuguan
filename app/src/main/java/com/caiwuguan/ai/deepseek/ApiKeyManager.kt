package com.caiwuguan.ai.deepseek

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API Key 本地加密存储。
 *
 * 使用 Android Keystore 生成不可导出的 AES-256-GCM 密钥，SharedPreferences 只保存 IV 与密文。
 * 所有访问串行化；Keystore/密文损坏时清理损坏数据并降级为“未配置”，避免应用启动或 AI 页面崩溃。
 */
@Singleton
class ApiKeyManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val appContext = context.applicationContext
    private val prefs by lazy {
        appContext.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)
    }
    private val keyStore by lazy {
        KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
    }
    private val lock = Any()

    fun saveApiKey(apiKey: String): Boolean = synchronized(lock) {
        if (apiKey.isBlank()) return false
        try {
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val encrypted = cipher.doFinal(apiKey.toByteArray(StandardCharsets.UTF_8))

            prefs.edit()
                .putString(KEY_IV, Base64.getEncoder().encodeToString(iv))
                .putString(KEY_CIPHERTEXT, Base64.getEncoder().encodeToString(encrypted))
                .apply()
            true
        } catch (e: GeneralSecurityException) {
            clearStorage(deleteKey = true)
            Log.e(TAG, "Failed to encrypt API key", e)
            false
        } catch (e: IOException) {
            clearStorage(deleteKey = true)
            Log.e(TAG, "Keystore is unavailable", e)
            false
        } catch (e: IllegalArgumentException) {
            clearStorage(deleteKey = true)
            Log.e(TAG, "Invalid API key value", e)
            false
        }
    }

    fun getApiKey(): String? = synchronized(lock) {
        try {
            val ivText = prefs.getString(KEY_IV, null) ?: return null
            val cipherText = prefs.getString(KEY_CIPHERTEXT, null) ?: return null
            val key = keyStore.getKey(KEY_ALIAS, null) as? SecretKey ?: return null

            val iv = Base64.getDecoder().decode(ivText)
            val encrypted = Base64.getDecoder().decode(cipherText)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            clearStorage(deleteKey = true)
            Log.e(TAG, "Failed to decrypt API key; clearing corrupted credentials", e)
            null
        } catch (e: IOException) {
            clearStorage(deleteKey = true)
            Log.e(TAG, "Keystore is unavailable; clearing credentials", e)
            null
        } catch (e: IllegalArgumentException) {
            clearStorage(deleteKey = true)
            Log.e(TAG, "Corrupted API key payload; clearing credentials", e)
            null
        }
    }

    fun clearApiKey() = synchronized(lock) {
        clearStorage(deleteKey = true)
    }

    fun hasApiKey(): Boolean = !getApiKey().isNullOrBlank()

    private fun getOrCreateKey(): SecretKey {
        val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun clearStorage(deleteKey: Boolean) {
        prefs.edit().clear().apply()
        if (deleteKey) {
            runCatching { keyStore.deleteEntry(KEY_ALIAS) }
                .onFailure { Log.w(TAG, "Failed to delete corrupted Keystore entry", it) }
        }
    }

    private companion object {
        const val TAG = "ApiKeyManager"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "caiwuguan_api_key"
        const val PREFS_FILE_NAME = "api_key_prefs"
        const val KEY_IV = "iv"
        const val KEY_CIPHERTEXT = "ciphertext"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
    }
}
