package com.example.thefloralhugs
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

object SupabaseApi {

    // ✅ Your existing working credentials (same as website)
    private const val SUPABASE_URL = "https://muciyuapxwklchdvkimt.supabase.co"
    private const val SUPABASE_ANON_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im11Y2l5dWFweHdrbGNoZHZraW10Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjU5NDcxNTEsImV4cCI6MjA4MTUyMzE1MX0.uh0UWRzpfqzUAB_xKnny-Zp_ncHevH10w4vLDNDEEDU"

    private const val TABLE_NAME = "bookings"

    private val client = OkHttpClient()

    /**
     * Sends booking JSON to Supabase REST endpoint:
     * POST /rest/v1/bookings
     */
    fun submitBooking(jsonBody: String): Result<Unit> {
        return try {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = jsonBody.toRequestBody(mediaType)

            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/$TABLE_NAME")
                .post(body)
                .addHeader("Content-Type", "application/json")
                .addHeader("apikey", SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_ANON_KEY")
                // Optional: ask Supabase to return inserted row
                .addHeader("Prefer", "return=minimal")
                .build()

            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val err = resp.body?.string().orEmpty()
                    return Result.failure(RuntimeException("Supabase error ${resp.code}: $err"))
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

