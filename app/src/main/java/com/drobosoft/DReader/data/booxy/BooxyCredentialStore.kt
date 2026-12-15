package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.os.Build
import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class BooxyAccount(
    val username: String,
    val userId: Int,
    val token: String,
)

internal class BooxyCredentialStore(context: Context) {
    private val file = File(context.noBackupFilesDir, "booxy_account")

    @Synchronized
    fun read(): BooxyAccount? {
        if (!file.exists()) return null
        val data = Base64.decode(file.readText(Charsets.UTF_8), Base64.NO_WRAP)
        require(data.size > IV_SIZE) { "Uložené přihlašovací údaje Booxy jsou poškozené." }
        val iv = data.copyOfRange(0, IV_SIZE)
        val encrypted = data.copyOfRange(IV_SIZE, data.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(TAG_SIZE_BITS, iv))
        val json = JSONObject(String(cipher.doFinal(encrypted), Charsets.UTF_8))
        val token = json.optString("token")
        val userId = json.optInt("userId", 0)
        val username = json.optString("username")
        if (token.isBlank() || userId <= 0 || username.isBlank()) return null
        return BooxyAccount(username = username, userId = userId, token = token)
    }

    @Synchronized
    fun write(account: BooxyAccount) {
        val json = JSONObject()
            .put("username", account.username)
            .put("userId", account.userId)
            .put("token", account.token)
            .toString()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val data = cipher.iv + cipher.doFinal(json.toByteArray(Charsets.UTF_8))
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(Base64.encodeToString(data, Base64.NO_WRAP), Charsets.UTF_8)
        replaceFileAtomically(temporary, file)
    }

    @Synchronized
    fun clear() {
        check(!file.exists() || file.delete()) { "Nepodařilo se odstranit účet Booxy." }
        val temporary = File(file.parentFile, "${file.name}.tmp")
        check(!temporary.exists() || temporary.delete()) { "Nepodařilo se odstranit dočasná data Booxy." }
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private fun getKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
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
                "Nepodařilo se nahradit uložený účet Booxy."
            )
        }
        check(source.renameTo(target)) {
            "Nepodařilo se bezpečně uložit účet Booxy."
        }
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "dreader_booxy_account_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
    }
}
