package pk.edu.mnsuam.kissan.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Advisory(
    val id: Int,
    val district: String,
    val crop: String,
    val stage: String,
    val title: String,
    val message: String,
    val fromCache: Boolean = false
)

/**
 * Offline-first REST client matching Lab 07 FastAPI endpoints:
 *   GET  /advisories?district={district}
 *   POST /visits
 * Uses cached fallback advisories whenever the FastAPI server is unreachable (IOException).
 */
class AgriApiClient(private val baseUrl: String = "http://10.0.2.2:8000") {

    suspend fun fetchAdvisories(district: String): List<Advisory> = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl/advisories?district=${java.net.URLEncoder.encode(district, "UTF-8")}")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 2500
            readTimeout = 2500
        }
        try {
            if (conn.responseCode !in 200..299) {
                throw IOException("HTTP ${conn.responseCode}")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            parseAdvisories(body)
        } finally {
            conn.disconnect()
        }
    }

    suspend fun uploadVisit(
        clientId: String,
        fieldName: String,
        district: String,
        pestScore: Int,
        notes: String
    ): Boolean = withContext(Dispatchers.IO) {
        val url = URL("$baseUrl/visits")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 2500
            readTimeout = 2500
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            val payload = JSONObject()
                .put("client_id", clientId)
                .put("field_name", fieldName)
                .put("district", district)
                .put("pest_score", pestScore)
                .put("notes", notes)
                .toString()
            conn.outputStream.bufferedWriter().use { it.write(payload) }
            conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        fun parseAdvisories(json: String): List<Advisory> {
            val arr = JSONArray(json)
            return buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Advisory(
                            id = o.getInt("id"),
                            district = o.getString("district"),
                            crop = o.getString("crop"),
                            stage = o.getString("stage"),
                            title = o.getString("title"),
                            message = o.getString("message"),
                            fromCache = false
                        )
                    )
                }
            }
        }

        val offlineSeed = listOf(
            Advisory(1, "Multan", "Wheat", "CRI", "First Irrigation (Cached)", "Irrigate wheat 20–25 DAS.", fromCache = true),
            Advisory(2, "Khanewal", "Cotton", "Vegetative", "Whitefly Alert (Cached)", "Scout 20 plants/acre early morning.", fromCache = true),
            Advisory(3, "Bahawalpur", "Rice", "Tillering", "Water Depth (Cached)", "Maintain 2–3 inches standing water.", fromCache = true)
        )
    }
}
