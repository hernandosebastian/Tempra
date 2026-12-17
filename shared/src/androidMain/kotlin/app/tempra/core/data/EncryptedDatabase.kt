package app.tempra.core.data

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.tempra.db.TempraDb
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File
import java.security.SecureRandom

/**
 * SQLCipher database whose passphrase is random, wrapped with an Android Keystore key
 * (AES-GCM, not extractable) and kept in the no-backup directory. See SECURITY.md, STORAGE.
 */
object EncryptedDatabase {
    private const val WRAP_ALIAS = "tempra_db_wrap"
    private const val KEY_FILE = "db.key"
    private const val DB_NAME = "tempra.db"
    private const val PASSPHRASE_BYTES = 32

    fun createDriver(context: Context): SqlDriver {
        System.loadLibrary("sqlcipher")
        val passphrase = loadOrCreatePassphrase(context)
        val factory = SupportOpenHelperFactory(passphrase)
        return AndroidSqliteDriver(TempraDb.Schema, context.applicationContext, DB_NAME, factory)
    }

    private fun loadOrCreatePassphrase(context: Context): ByteArray {
        val file = File(context.noBackupFilesDir, KEY_FILE)
        val box = KeystoreBox(WRAP_ALIAS)
        if (file.exists()) return box.decrypt(file.readBytes())
        val passphrase = ByteArray(PASSPHRASE_BYTES).also { SecureRandom().nextBytes(it) }
        file.writeBytes(box.encrypt(passphrase))
        return passphrase
    }
}
