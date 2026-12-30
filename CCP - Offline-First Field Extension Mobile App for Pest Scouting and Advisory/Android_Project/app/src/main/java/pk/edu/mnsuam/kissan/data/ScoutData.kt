package pk.edu.mnsuam.kissan.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class ScoutRecord(
    val id: Long = 0L,
    val clientId: String = UUID.randomUUID().toString(),
    val farmerName: String,
    val crop: String,
    val district: String,
    val pestScore: Int,
    val notes: String,
    val photoPath: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val synced: Boolean = false,
    val retryCount: Int = 0,
    val lastSyncError: String? = null
)

data class ScoutSettings(
    val defaultDistrict: String = "Multan",
    val urduMode: Boolean = false,
    val serverUrl: String = "http://10.0.2.2:8000"
)

data class CropAdvisoryItem(
    val id: Int,
    val cropEn: String,
    val cropUr: String,
    val titleEn: String,
    val titleUr: String,
    val district: String,
    val season: String,
    val bodyEn: String,
    val bodyUr: String,
    val audioAsset: String
)

object ScoutDataCatalog {
    val districts = listOf("Multan", "Khanewal", "Lodhran", "Vehari", "Bahawalpur", "Muzaffargarh", "Shujabad")
    val crops = listOf("Wheat", "Cotton", "Mango", "Rice", "Sugarcane")

    val advisories = listOf(
        CropAdvisoryItem(
            1, "Wheat", "گندم",
            "Wheat — Crown-Root Initiation", "گندم — پہلی آبپاشی (تاجی جڑ)",
            "Multan", "Rabi",
            "Irrigate wheat 20–25 days after sowing and apply first split dose of urea.",
            "بوائی کے 20 سے 25 دن بعد تاجی جڑ کے مرحلے پر پہلا پانی لگائیں اور یوریا کی پہلی قسط ڈالیں۔",
            "advisory_wheat_ur.wav"
        ),
        CropAdvisoryItem(
            2, "Cotton", "کپاس",
            "Cotton — Whitefly Scouting", "کپاس — سفید مکھی کی سکاؤٹنگ",
            "Khanewal", "Kharif",
            "Inspect 20 plants per acre early morning before deciding on any chemical spray.",
            "کسی بھی سپرے سے قبل صبح سویرے فی ایکڑ 20 پودوں پر سفید مکھی کا معائنہ کریں۔",
            "advisory_cotton_ur.wav"
        ),
        CropAdvisoryItem(
            3, "Mango", "آم",
            "Mango — Orchard Hygiene", "آم — باغ کی صفائی",
            "Shujabad", "Perennial",
            "Remove fallen fruit weekly to reduce fruit fly and mango hopper shelter.",
            "پھل کی مکھی اور تیلا روکنے کے لیے گرے ہوئے پھل ہر ہفتے ہٹا دیں۔",
            "advisory_mango_ur.wav"
        ),
        CropAdvisoryItem(
            4, "Rice", "چاول",
            "Rice — Tillering Water Depth", "چاول — شگوفوں کا مرحلہ",
            "Bahawalpur", "Kharif",
            "Maintain 2–3 inches of standing water during active tillering.",
            "شگوفے بننے کے دوران کھیت میں 2 سے 3 انچ پانی برقرار رکھیں۔",
            "advisory_rice_ur.wav"
        ),
        CropAdvisoryItem(
            5, "Sugarcane", "گنا",
            "Sugarcane — Lodging Prevention", "گنا — گرنے سے بچاؤ",
            "Muzaffargarh", "Annual",
            "Earth up stalks before monsoon winds and inspect lower stalks for top borer.",
            "برسات میں گرنے سے بچانے کے لیے مٹی چڑھائیں اور چوٹی کی سنڈی چیک کریں۔",
            "advisory_sugarcane_ur.wav"
        )
    )

    fun validateRecord(farmerName: String, notes: String, pestScore: Int): String? {
        if (farmerName.trim().length < 2) return "Enter farmer or field name (at least 2 characters)."
        if (notes.trim().length < 4) return "Enter brief scouting observation (at least 4 characters)."
        if (pestScore !in 0..10) return "Pest score must be between 0 and 10."
        return null
    }

    private fun jsonEscape(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")

    fun buildVisitPayloadJson(record: ScoutRecord): String {
        val fullNotes = buildString {
            append("[${record.crop}] ${record.notes}")
            if (record.latitude != null && record.longitude != null) {
                append(String.format(java.util.Locale.US, " (GPS: %.4f, %.4f)", record.latitude, record.longitude))
            }
        }
        return buildString {
            append("{")
            append("\"client_id\":\"${jsonEscape(record.clientId)}\",")
            append("\"field_name\":\"${jsonEscape(record.farmerName)}\",")
            append("\"district\":\"${jsonEscape(record.district)}\",")
            append("\"pest_score\":${record.pestScore},")
            append("\"notes\":\"${jsonEscape(fullNotes)}\"")
            append("}")
        }
    }
}

class ScoutSettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("kissan_scout_prefs", Context.MODE_PRIVATE)

    fun load(): ScoutSettings = ScoutSettings(
        defaultDistrict = prefs.getString("default_district", "Multan") ?: "Multan",
        urduMode = prefs.getBoolean("urdu_mode", false),
        serverUrl = prefs.getString("server_url", "http://10.0.2.2:8000") ?: "http://10.0.2.2:8000"
    )

    fun save(settings: ScoutSettings) {
        prefs.edit()
            .putString("default_district", settings.defaultDistrict)
            .putBoolean("urdu_mode", settings.urduMode)
            .putString("server_url", settings.serverUrl.trim().trimEnd('/'))
            .apply()
    }
}

class ScoutDbHelper(context: Context) : SQLiteOpenHelper(context, "kissan_scout_pro.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ScoutRecord (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                clientId TEXT NOT NULL UNIQUE,
                farmerName TEXT NOT NULL,
                crop TEXT NOT NULL,
                district TEXT NOT NULL,
                pestScore INTEGER NOT NULL,
                notes TEXT NOT NULL,
                photoPath TEXT,
                latitude REAL,
                longitude REAL,
                createdAtMillis INTEGER NOT NULL,
                synced INTEGER NOT NULL DEFAULT 0,
                retryCount INTEGER NOT NULL DEFAULT 0,
                lastSyncError TEXT
            )
            """.trimIndent()
        )
        // Honest initial local sample record (explicitly marked unsynced until real server confirms HTTP 2xx)
        val cv = ContentValues().apply {
            put("clientId", "seed-local-001")
            put("farmerName", "Plot A — Wheat Demo")
            put("crop", "Wheat")
            put("district", "Multan")
            put("pestScore", 2)
            put("notes", "Seeded offline example record. Pending real server sync.")
            put("createdAtMillis", System.currentTimeMillis() - 3_600_000L * 4)
            put("synced", 0)
            put("retryCount", 0)
        }
        db.insert("ScoutRecord", null, cv)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun getAllRecords(): List<ScoutRecord> {
        val list = mutableListOf<ScoutRecord>()
        readableDatabase.rawQuery(
            "SELECT id, clientId, farmerName, crop, district, pestScore, notes, photoPath, latitude, longitude, createdAtMillis, synced, retryCount, lastSyncError FROM ScoutRecord ORDER BY createdAtMillis DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    ScoutRecord(
                        id = c.getLong(0),
                        clientId = c.getString(1),
                        farmerName = c.getString(2),
                        crop = c.getString(3),
                        district = c.getString(4),
                        pestScore = c.getInt(5),
                        notes = c.getString(6),
                        photoPath = if (c.isNull(7)) null else c.getString(7),
                        latitude = if (c.isNull(8)) null else c.getDouble(8),
                        longitude = if (c.isNull(9)) null else c.getDouble(9),
                        createdAtMillis = c.getLong(10),
                        synced = c.getInt(11) == 1,
                        retryCount = c.getInt(12),
                        lastSyncError = if (c.isNull(13)) null else c.getString(13)
                    )
                )
            }
        }
        return list
    }

    fun insertRecord(r: ScoutRecord): Long {
        val cv = ContentValues().apply {
            put("clientId", r.clientId)
            put("farmerName", r.farmerName.trim())
            put("crop", r.crop)
            put("district", r.district)
            put("pestScore", r.pestScore)
            put("notes", r.notes.trim())
            if (r.photoPath != null) put("photoPath", r.photoPath)
            if (r.latitude != null) put("latitude", r.latitude)
            if (r.longitude != null) put("longitude", r.longitude)
            put("createdAtMillis", r.createdAtMillis)
            put("synced", 0)
            put("retryCount", 0)
        }
        return writableDatabase.insert("ScoutRecord", null, cv)
    }

    fun deleteRecord(id: Long) {
        writableDatabase.delete("ScoutRecord", "id = ?", arrayOf(id.toString()))
    }

    fun markSynced(id: Long) {
        val cv = ContentValues().apply {
            put("synced", 1)
            putNull("lastSyncError")
        }
        writableDatabase.update("ScoutRecord", cv, "id = ?", arrayOf(id.toString()))
    }

    fun markSyncFailed(id: Long, currentRetries: Int, errorMessage: String) {
        val cv = ContentValues().apply {
            put("synced", 0)
            put("retryCount", currentRetries + 1)
            put("lastSyncError", errorMessage)
        }
        writableDatabase.update("ScoutRecord", cv, "id = ?", arrayOf(id.toString()))
    }
}

sealed interface SyncAttemptResult {
    data object Success : SyncAttemptResult
    data class Failure(val reason: String) : SyncAttemptResult
}

object ScoutSyncClient {
    /**
     * Performs a real HTTP POST to {serverUrl}/visits.
     * NEVER reports fake success: only returns Success when HTTP 2xx is received.
     */
    suspend fun uploadRecord(serverUrl: String, record: ScoutRecord): SyncAttemptResult =
        withContext(Dispatchers.IO) {
            val cleanUrl = serverUrl.trim().trimEnd('/')
            if (cleanUrl.isBlank()) {
                return@withContext SyncAttemptResult.Failure("Server URL is empty.")
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL("$cleanUrl/visits").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 3000
                    readTimeout = 3000
                    setRequestProperty("Content-Type", "application/json")
                }
                val payload = ScoutDataCatalog.buildVisitPayloadJson(record)
                conn.outputStream.bufferedWriter().use { it.write(payload) }
                val code = conn.responseCode
                if (code in 200..299) {
                    SyncAttemptResult.Success
                } else {
                    SyncAttemptResult.Failure("HTTP $code from server")
                }
            } catch (e: IOException) {
                SyncAttemptResult.Failure("Unreachable (${e.javaClass.simpleName}): ${e.message ?: "offline"}")
            } catch (e: Exception) {
                SyncAttemptResult.Failure("Sync error: ${e.message ?: e.javaClass.simpleName}")
            } finally {
                conn?.disconnect()
            }
        }
}
