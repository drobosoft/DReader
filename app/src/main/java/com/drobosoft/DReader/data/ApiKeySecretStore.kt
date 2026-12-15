package com.drobosoft.DReader.data

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface ApiKeyStore {
    fun readAll(): Map<String, String>
    fun writeAll(keys: Map<String, String>)
    fun clear()
}

internal class ApiKeySecretStore(context: Context) : ApiKeyStore {
    private val file = File(
        context.applicationContext.noBackupFilesDir,
        "ai_api_keys.enc",
    )

    @Synchronized
    override fun readAll(): Map<String, String> {
        if (!file.exists()) return emptyMap()
        return try {
            val data = Base64.decode(
                file.readText(Charsets.UTF_8),
                Base64.NO_WRAP,
            )
            if (data.size <= IV_SIZE) return emptyMap()
            val iv = data.copyOfRange(0, IV_SIZE)
            val encrypted = data.copyOfRange(IV_SIZE, data.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                GCMParameterSpec(TAG_SIZE_BITS, iv),
            )
            val json = JSONObject(
                String(cipher.doFinal(encrypted), Charsets.UTF_8)
            )
            buildMap {
                val iter = json.keys()
                while (iter.hasNext()) {
                    val key = iter.next()
                    val value = json.optString(key, "")
                    if (key.isNotBlank() && value.isNotBlank()) {
                        put(key, value)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read encrypted AI API keys", e)
            emptyMap()
        }
    }

    @Synchronized
    override fun writeAll(keys: Map<String, String>) {
        val cleaned =
            keys.filter { (key, value) ->
                key.isNotBlank() && value.isNotBlank()
            }
        if (cleaned.isEmpty()) {
            clear()
            return
        }
        val json = JSONObject().apply {
            cleaned.forEach { (id, apiKey) -> put(id, apiKey) }
        }.toString()

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val data =
            cipher.iv + cipher.doFinal(json.toByteArray(Charsets.UTF_8))

        file.parentFile?.mkdirs()
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(
            Base64.encodeToString(data, Base64.NO_WRAP),
            Charsets.UTF_8,
        )
        replaceFileAtomically(temporary, file)
    }

    @Synchronized
    override fun clear() {
        if (file.exists()) file.delete()
        val temporary = File(file.parentFile, "${file.name}.tmp")
        if (temporary.exists()) temporary.delete()
    }

    private fun replaceFileAtomically(source: File, target: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Files.move(
                    source.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
                return
            } catch (_: Exception) {
                Files.move(
                    source.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
                return
            }
        }
        if (target.exists() && !target.delete()) {
            throw IllegalStateException(
                "Nepodařilo se nahradit soubor s šifrovanými API klíči."
            )
        }
        check(source.renameTo(target)) {
            "Nepodařilo se uložit šifrované API klíče."
        }
    }

    private fun getKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE)
            .apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator =
            KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEY_STORE,
            )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val TAG = "ApiKeySecretStore"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "dreader_ai_api_keys_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
    }
}
