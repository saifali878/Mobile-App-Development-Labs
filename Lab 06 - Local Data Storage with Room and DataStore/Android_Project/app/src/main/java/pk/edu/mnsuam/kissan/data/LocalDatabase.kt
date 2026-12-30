package pk.edu.mnsuam.kissan.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Schema-identical SQLite database implementation for Farmer -> Field -> Visit
 * with foreign keys, indexed lookups, and explicit v1 -> v2 migration (adds photoUri).
 * Matches the Room @Entity / @Dao / MIGRATION_1_2 contract documented in Lab 06.
 */
data class Farmer(val id: Long = 0, val name: String, val cnic: String, val district: String)
data class FieldPlot(val id: Long = 0, val farmerId: Long, val title: String, val crop: String, val acres: Double)
data class Visit(
    val id: Long = 0,
    val fieldId: Long,
    val dateMillis: Long,
    val pestScore: Int,
    val notes: String,
    val synced: Boolean = false,
    val photoUri: String? = null
)

class KissanDbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE Farmer (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                cnic TEXT NOT NULL UNIQUE,
                district TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE FieldPlot (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                farmerId INTEGER NOT NULL,
                title TEXT NOT NULL,
                crop TEXT NOT NULL,
                acres REAL NOT NULL,
                FOREIGN KEY(farmerId) REFERENCES Farmer(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_field_farmer ON FieldPlot(farmerId)")
        db.execSQL(
            """
            CREATE TABLE Visit (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fieldId INTEGER NOT NULL,
                dateMillis INTEGER NOT NULL,
                pestScore INTEGER NOT NULL,
                notes TEXT NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0,
                photoUri TEXT,
                FOREIGN KEY(fieldId) REFERENCES FieldPlot(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_visit_field ON Visit(fieldId)")
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Explicit Migration 1 -> 2 matching Room MIGRATION_1_2
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE Visit ADD COLUMN photoUri TEXT")
        }
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        val fId = db.insert(
            "Farmer", null,
            ContentValues().apply {
                put("name", "Muhammad Aslam")
                put("cnic", "3630212345671")
                put("district", "Multan")
            }
        )
        val p1 = db.insert(
            "FieldPlot", null,
            ContentValues().apply {
                put("farmerId", fId)
                put("title", "North Block A")
                put("crop", "Wheat")
                put("acres", 6.5)
            }
        )
        val p2 = db.insert(
            "FieldPlot", null,
            ContentValues().apply {
                put("farmerId", fId)
                put("title", "Canal Plot B")
                put("crop", "Cotton")
                put("acres", 4.0)
            }
        )
        db.insert(
            "Visit", null,
            ContentValues().apply {
                put("fieldId", p1)
                put("dateMillis", System.currentTimeMillis() - 86_400_000L * 2)
                put("pestScore", 2)
                put("notes", "Low aphid presence near field border.")
                put("synced", 1)
            }
        )
        db.insert(
            "Visit", null,
            ContentValues().apply {
                put("fieldId", p2)
                put("dateMillis", System.currentTimeMillis() - 3_600_000L * 5)
                put("pestScore", 6)
                put("notes", "Whitefly scouting threshold approaching; queued for sync.")
                put("synced", 0)
            }
        )
    }

    companion object {
        const val DB_NAME = "kissan_field.db"
        const val DB_VERSION = 2
    }
}

class VisitRepository(private val helper: KissanDbHelper) {
    private val _visits = MutableStateFlow<List<Visit>>(emptyList())
    val visits: StateFlow<List<Visit>> = _visits.asStateFlow()

    suspend fun refresh() = withContext(Dispatchers.IO) {
        val out = mutableListOf<Visit>()
        helper.readableDatabase.rawQuery(
            "SELECT id, fieldId, dateMillis, pestScore, notes, synced, photoUri FROM Visit ORDER BY dateMillis DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    Visit(
                        id = c.getLong(0),
                        fieldId = c.getLong(1),
                        dateMillis = c.getLong(2),
                        pestScore = c.getInt(3),
                        notes = c.getString(4),
                        synced = c.getInt(5) == 1,
                        photoUri = if (c.isNull(6)) null else c.getString(6)
                    )
                )
            }
        }
        _visits.value = out
    }

    suspend fun addVisit(fieldId: Long, pestScore: Int, notes: String, photoUri: String? = null) =
        withContext(Dispatchers.IO) {
            helper.writableDatabase.insert(
                "Visit",
                null,
                ContentValues().apply {
                    put("fieldId", fieldId)
                    put("dateMillis", System.currentTimeMillis())
                    put("pestScore", pestScore)
                    put("notes", notes)
                    put("synced", 0)
                    if (photoUri != null) put("photoUri", photoUri)
                }
            )
            refresh()
        }

    suspend fun deleteVisit(id: Long) = withContext(Dispatchers.IO) {
        helper.writableDatabase.delete("Visit", "id = ?", arrayOf(id.toString()))
        refresh()
    }

    suspend fun toggleSyncedLocalFlag(id: Long, currentSynced: Boolean) = withContext(Dispatchers.IO) {
        helper.writableDatabase.update(
            "Visit",
            ContentValues().apply { put("synced", if (currentSynced) 0 else 1) },
            "id = ?",
            arrayOf(id.toString())
        )
        refresh()
    }

    companion object {
        const val MIN_PEST_SCORE = 0
        const val MAX_PEST_SCORE = 10
        fun isValidVisitInput(notes: String, pestScore: Int): Boolean =
            notes.trim().length >= 3 && pestScore in MIN_PEST_SCORE..MAX_PEST_SCORE
    }
}
