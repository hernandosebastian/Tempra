package app.tempra.core.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.tempra.db.TempraDb
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * SQLCipher database whose passphrase is random, wrapped with an Android Keystore key
 * (AES-GCM, not extractable) and kept in the no-backup directory. See SECURITY.md, STORAGE.
 */
object EncryptedDatabase {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val WRAP_ALIAS = "tempra_db_wrap"
    private const val KEY_FILE = "db.key"
    private const val DB_NAME = "tempra.db"
    private const val PASSPHRASE_BYTES = 32
    private const val GCM_TAG_BITS = 128
    private const val IV_BYTES = 12

    fun createDriver(context: Context): SqlDriver {
        System.loadLibrary("sqlcipher")
        val passphrase = loadOrCreatePassphrase(context)
        val factory = SupportOpenHelperFactory(passphrase)
        return AndroidSqliteDriver(TempraDb.Schema, context.applicationContext, DB_NAME, factory)
    }

    private fun loadOrCreatePassphrase(context: Context): ByteArray {
        val file = File(context.noBackupFilesDir, KEY_FILE)
        val wrapKey = wrapKey()
        if (file.exists()) {
            val blob = file.readBytes()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, wrapKey, GCMParameterSpec(GCM_TAG_BITS, blob, 0, IV_BYTES))
            return cipher.doFinal(blob, IV_BYTES, blob.size - IV_BYTES)
        }
        val passphrase = ByteArray(PASSPHRASE_BYTES).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, wrapKey)
        file.writeBytes(cipher.iv + cipher.doFinal(passphrase))
        return passphrase
    }

    private fun wrapKey(): SecretKey {
        val store = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (store.getKey(WRAP_ALIAS, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(
            WRAP_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).run {
            init(spec)
            generateKey()
        }
    }
}
