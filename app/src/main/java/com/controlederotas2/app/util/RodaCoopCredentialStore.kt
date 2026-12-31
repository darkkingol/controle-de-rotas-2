package com.controlederotas2.app.util

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Cofre local de credenciais RodaCoop.
 *
 * A chave AES/GCM fica no Android Keystore (minSdk 24). Apenas ciphertext
 * e IV (Base64) sao gravados em SharedPreferences privadas. Texto plano
 * nunca e persistido e nenhum segredo e logado.
 */
object RodaCoopCredentialStore {

    private const val KEY_ALIAS = "rodacoop_credential_key_v1"
    private const val PREFS_NAME = "rodacoop_credentials"
    private const val KEY_USERNAME_CIPHER = "username_cipher"
    private const val KEY_USERNAME_IV = "username_iv"
    private const val KEY_PASSWORD_CIPHER = "password_cipher"
    private const val KEY_PASSWORD_IV = "password_iv"
    private const val GCM_TAG_BITS = 128
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    fun save(context: Context, username: String, password: String): Boolean {
        if (username.isBlank() || password.isBlank()) return false
        return try {
            val encrypted = encryptBoth(username, password) ?: return false
            prefs(context).edit()
                .putString(KEY_USERNAME_CIPHER, encrypted.first.first)
                .putString(KEY_USERNAME_IV, encrypted.first.second)
                .putString(KEY_PASSWORD_CIPHER, encrypted.second.first)
                .putString(KEY_PASSWORD_IV, encrypted.second.second)
                .commit()
        } catch (e: Exception) {
            false
        }
    }

    fun getUsername(context: Context): String? =
        decryptStored(context, KEY_USERNAME_CIPHER, KEY_USERNAME_IV)

    fun getPassword(context: Context): String? =
        decryptStored(context, KEY_PASSWORD_CIPHER, KEY_PASSWORD_IV)

    /** true somente se houver entradas salvas e decrypt valido dos dois campos. */
    fun hasCredentials(context: Context): Boolean {
        if (!hasStoredEntries(context)) return false
        return !getUsername(context).isNullOrEmpty() &&
            !getPassword(context).isNullOrEmpty()
    }

    /** true se existe qualquer entrada gravada, mesmo corrompida (sem decrypt). */
    fun hasStoredEntries(context: Context): Boolean {
        return try {
            val stored = prefs(context)
            listOf(KEY_USERNAME_CIPHER, KEY_USERNAME_IV, KEY_PASSWORD_CIPHER, KEY_PASSWORD_IV)
                .any { !stored.getString(it, null).isNullOrEmpty() }
        } catch (e: Exception) {
            false
        }
    }

    fun clear(context: Context) {
        try {
            prefs(context).edit().clear().commit()
        } catch (e: Exception) {
            // Sem log: nunca registrar segredo nem detalhe operacional sensivel.
        }
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun decryptStored(context: Context, cipherKey: String, ivKey: String): String? {
        val stored = try {
            prefs(context)
        } catch (e: Exception) {
            return null
        }
        val cipherText = stored.getString(cipherKey, null)
        val ivText = stored.getString(ivKey, null)
        if (cipherText.isNullOrEmpty() && ivText.isNullOrEmpty()) return null
        if (cipherText.isNullOrEmpty() || ivText.isNullOrEmpty()) {
            // Entrada incompleta/corrompida: limpa o cofre inteiro.
            clear(context)
            return null
        }
        val result = try {
            decrypt(cipherText, ivText)
        } catch (e: Exception) {
            null
        }
        if (result == null) {
            // Corrupcao/tag invalida/chave invalida: decrypt retorna null sem lancar.
            // Limpa usuario e senha para nao ficar preso com ciphertext invalido.
            clear(context)
        }
        return result
    }

    /**
     * Cifra usuario e senha com a mesma chave, sem tocar nas preferencias
     * antigas: quem chama so sobrescreve (commit atomico) apos sucesso total.
     *
     * Regeneracao so em falha real de chave (KeyPermanentlyInvalidatedException,
     * UnrecoverableKeyException ou alias ilegivel): apaga o alias morto, gera
     * chave nova e cifra o par novo em memoria. Se o retry falhar, retorna null
     * sem apagar alias de novo e sem limpar as preferencias — as credenciais
     * antigas ficam preservadas. Exception generica/transitoria tambem retorna
     * null preservando alias e preferencias.
     */
    private fun encryptBoth(
        username: String,
        password: String
    ): Pair<Pair<String, String>, Pair<String, String>>? {
        try {
            val key = getOrCreateKeyStrict()
            return encryptOnce(key, username) to encryptOnce(key, password)
        } catch (e: KeyPermanentlyInvalidatedException) {
            // Falha real de chave: regenera abaixo.
        } catch (e: UnrecoverableKeyException) {
            // Alias ilegivel: regenera abaixo.
        } catch (e: Exception) {
            return null
        }
        deleteKeyAlias()
        val freshKey = try {
            getOrCreateKeyStrict()
        } catch (e: Exception) {
            return null
        }
        return try {
            encryptOnce(freshKey, username) to encryptOnce(freshKey, password)
        } catch (e: Exception) {
            null
        }
    }

    /** Como [getOrCreateKey], mas propaga falha real de chave para quem cifra. */
    private fun getOrCreateKeyStrict(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val entry = keyStore.getEntry(KEY_ALIAS, null)
        return when (entry) {
            null -> generateKey(keyStore)
                ?: throw IllegalStateException("Falha ao gerar chave")
            is KeyStore.SecretKeyEntry -> entry.secretKey
            else -> throw UnrecoverableKeyException("Alias de chave ilegivel")
        }
    }

    private fun encryptOnce(key: SecretKey, value: String): Pair<String, String> {
        val plain = value.toByteArray(Charsets.UTF_8)
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv ?: throw IllegalStateException("IV ausente")
            val bytes = cipher.doFinal(plain)
            return Base64.encodeToString(bytes, Base64.NO_WRAP) to
                Base64.encodeToString(iv, Base64.NO_WRAP)
        } finally {
            plain.fill(0)
        }
    }

    private fun deleteKeyAlias() {
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        } catch (e: Exception) {
            // Sem log.
        }
    }

    private fun decrypt(cipherTextB64: String, ivB64: String): String? {
        val key = getOrCreateKey() ?: return null
        val cipherBytes = try {
            Base64.decode(cipherTextB64, Base64.NO_WRAP)
        } catch (e: IllegalArgumentException) {
            return null
        }
        val ivBytes = try {
            Base64.decode(ivB64, Base64.NO_WRAP)
        } catch (e: IllegalArgumentException) {
            return null
        }
        val plain = try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, ivBytes))
            cipher.doFinal(cipherBytes)
        } catch (e: Exception) {
            return null
        }
        return try {
            String(plain, Charsets.UTF_8)
        } finally {
            plain.fill(0)
            cipherBytes.fill(0)
            ivBytes.fill(0)
        }
    }

    private fun getOrCreateKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            existing?.secretKey ?: generateKey(keyStore)
        } catch (e: Exception) {
            null
        }
    }

    private fun generateKey(keyStore: KeyStore): SecretKey? {
        return try {
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
            val generator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setKeySize(256)
                .build()
            generator.init(spec)
            generator.generateKey()
        } catch (e: Exception) {
            null
        }
    }
}
