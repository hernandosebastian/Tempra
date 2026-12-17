package app.tempra.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.tempra.core.data.EncryptedDatabase
import app.tempra.core.data.SqlDelightPracticeRepository
import app.tempra.db.TempraDb
import app.tempra.ui.PracticePresenter
import app.tempra.ui.TempraApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = TempraDb(EncryptedDatabase.createDriver(applicationContext))
        val presenter = PracticePresenter(SqlDelightPracticeRepository(db))
        setContent { TempraApp(presenter) }
    }
}
