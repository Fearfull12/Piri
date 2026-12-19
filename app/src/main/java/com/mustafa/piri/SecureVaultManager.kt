package com.mustafa.piri

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class VaultEntry(
    val id: String,
    val title: String,
    val username: String,
    val secret: String,
    val updatedAt: Long
)

/**
 * Kullanıcının şifre ve gizli notlarını %100 çevrimdışı olarak yalnızca bu cihazda
 * Android Keystore (AES-256-GCM) ile şifreleyerek saklayan yönetici sınıf.
 */
object SecureVaultManager {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "piri_vault_aes_gcm_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH_BITS = 128

    private const val PREFS_NAME = "piri_secure_vault_prefs"
    private const val KEY_ENCRYPTED_PAYLOAD = "encrypted_vault_payload"

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) {
            return existingKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))

        // [1 byte IV uzunluğu] + [IV] + [Şifreli Veri + GCM Doğrulama Etiketi]
        val combined = ByteArray(1 + iv.size + cipherBytes.size)
        combined[0] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, 1, iv.size)
        System.arraycopy(cipherBytes, 0, combined, 1 + iv.size, cipherBytes.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encodedPayload: String): String {
        val combined = Base64.decode(encodedPayload, Base64.NO_WRAP)
        if (combined.size < 14) return "[]"

        val ivLength = combined[0].toInt() and 0xFF
        if (ivLength <= 0 || combined.size <= 1 + ivLength) return "[]"

        val iv = combined.copyOfRange(1, 1 + ivLength)
        val cipherBytes = combined.copyOfRange(1 + ivLength, combined.size)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), gcmSpec)
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, StandardCharsets.UTF_8)
    }

    fun getAllEntries(context: Context): List<VaultEntry> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encrypted = prefs.getString(KEY_ENCRYPTED_PAYLOAD, null) ?: return emptyList()

        return try {
            val jsonStr = decrypt(encrypted)
            val jsonArray = JSONArray(jsonStr)
            val entries = mutableListOf<VaultEntry>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                entries.add(
                    VaultEntry(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        username = obj.optString("username", ""),
                        secret = obj.optString("secret", ""),
                        updatedAt = obj.optLong("updatedAt", 0L)
                    )
                )
            }
            entries.sortedByDescending { it.updatedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addEntry(
        context: Context,
        title: String,
        username: String,
        secret: String
    ): VaultEntry {
        val current = getAllEntries(context).toMutableList()
        val newEntry = VaultEntry(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            username = username.trim(),
            secret = secret.trim(),
            updatedAt = System.currentTimeMillis()
        )
        current.add(0, newEntry)
        saveEntries(context, current)
        return newEntry
    }

    fun deleteEntry(context: Context, entryId: String): List<VaultEntry> {
        val remaining = getAllEntries(context).filterNot { it.id == entryId }
        saveEntries(context, remaining)
        return remaining
    }

    private fun saveEntries(context: Context, entries: List<VaultEntry>) {
        val jsonArray = JSONArray()
        for (entry in entries) {
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("title", entry.title)
                put("username", entry.username)
                put("secret", entry.secret)
                put("updatedAt", entry.updatedAt)
            }
            jsonArray.put(obj)
        }
        val encrypted = encrypt(jsonArray.toString())
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ENCRYPTED_PAYLOAD, encrypted).apply()
    }
}
