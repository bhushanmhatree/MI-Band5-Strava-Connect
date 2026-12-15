package com.miband5.stravaconnect

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * NOTE (public release): Strava's token exchange needs a client secret. A secret inside an APK can be extracted.
 * Before wide release, move exchange()/refresh() to a tiny serverless proxy. See docs/PLAN.md.
 */
class StravaClient(ctx: Context, private val http: OkHttpClient = OkHttpClient()) {
    private val prefs = ctx.getSharedPreferences("strava", Context.MODE_PRIVATE) // TODO: encrypt (Keystore)
    val isConnected get() = prefs.getString("refresh", null) != null

    fun authUri(): Uri = Uri.parse("https://www.strava.com/oauth/mobile/authorize").buildUpon()
        .appendQueryParameter("client_id", BuildConfig.STRAVA_CLIENT_ID)
        .appendQueryParameter("redirect_uri", "mibandstravaconnect://callback")
        .appendQueryParameter("response_type", "code")
        .appendQueryParameter("approval_prompt", "auto")
        .appendQueryParameter("scope", "activity:write,activity:read").build()

    suspend fun exchange(code: String) = token(FormBody.Builder().add("code", code).add("grant_type", "authorization_code"))

    private suspend fun accessToken(): String {
        if (System.currentTimeMillis() / 1000 < prefs.getLong("exp", 0) - 60) return prefs.getString("access", "")!!
        token(FormBody.Builder().add("refresh_token", prefs.getString("refresh", "")!!).add("grant_type", "refresh_token"))
        return prefs.getString("access", "")!!
    }

    private suspend fun token(b: FormBody.Builder) = withContext(Dispatchers.IO) {
        val body = b.add("client_id", BuildConfig.STRAVA_CLIENT_ID).add("client_secret", BuildConfig.STRAVA_CLIENT_SECRET).build()
        http.newCall(Request.Builder().url("https://www.strava.com/oauth/token").post(body).build()).execute().use { r ->
            val j = JSONObject(r.body!!.string()); check(r.isSuccessful) { "Strava auth failed: $j" }
            prefs.edit().putString("access", j.getString("access_token")).putString("refresh", j.getString("refresh_token"))
                .putLong("exp", j.getLong("expires_at")).apply()
        }
    }

    /** Uploads a workout; external_id makes re-uploads idempotent (Strava rejects duplicates). Returns status text. */
    suspend fun upload(w: Workout): String = withContext(Dispatchers.IO) {
        val name = "${w.sport.strava} • Mi Band 5"
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", "${w.id}.tcx", TcxBuilder.build(w).toRequestBody("application/xml".toMediaType()))
            .addFormDataPart("data_type", "tcx").addFormDataPart("external_id", w.id)
            .addFormDataPart("name", name)
            .addFormDataPart("description", "Recorded with $DEVICE_NAME. Synced by MI Band 5 Strava Connect.")
            .addFormDataPart("sport_type", w.sport.strava).build()
        val auth = "Bearer ${accessToken()}"
        val id = http.newCall(Request.Builder().url("https://www.strava.com/api/v3/uploads").header("Authorization", auth).post(body).build())
            .execute().use { JSONObject(it.body!!.string()).getLong("id") }
        repeat(10) { // uploads are processed asynchronously
            delay(2000)
            val j = http.newCall(Request.Builder().url("https://www.strava.com/api/v3/uploads/$id").header("Authorization", auth).build())
                .execute().use { JSONObject(it.body!!.string()) }
            if (!j.isNull("error") && j.optString("error").isNotEmpty()) return@withContext "Strava: ${j.getString("error")}"
            if (!j.isNull("activity_id")) return@withContext "Uploaded: strava.com/activities/${j.getLong("activity_id")}"
        }
        "Upload queued (still processing)"
    }
}
