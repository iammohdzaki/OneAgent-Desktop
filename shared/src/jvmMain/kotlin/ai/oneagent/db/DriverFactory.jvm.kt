package ai.oneagent.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        val appData = System.getenv("APPDATA") ?: System.getProperty("user.home")
        val path = "$appData\\OneAgent"
        File(path).mkdirs()
        val dbFile = File(path, "oneagent.db")
        val isNew = !dbFile.exists()
        val driver = JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}")
        if (isNew) {
            AppDatabase.Schema.create(driver)
        }
        return driver
    }
}
