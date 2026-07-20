package com.ant.intelligence.data

import android.content.Context
import com.ant.intelligence.data.local.AntDao
import com.ant.intelligence.data.local.TelemetryEventEntity
import com.ant.intelligence.data.remote.AccountRepository
import com.ant.intelligence.data.remote.ProductionApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.*
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryRepository @Inject constructor(@ApplicationContext private val context: Context, private val dao: AntDao, private val preferences: PreferencesRepository, private val api: ProductionApi, private val account: AccountRepository) {
    suspend fun metric(name: String, attributes: Map<String, Any> = emptyMap()) {
        if (!preferences.analyticsConsent.first()) return
        dao.insertTelemetry(TelemetryEventEntity(UUID.randomUUID().toString(), "metric", safeName(name), System.currentTimeMillis(), safeAttributes(attributes)))
    }
    fun installCrashCapture() {
        val pending = File(context.noBackupFilesDir, "pending_crash.json")
        if (preferences.crashConsentNow() && pending.exists()) CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val event = Json.parseToJsonElement(pending.readText()).jsonObject
                dao.insertTelemetry(TelemetryEventEntity(event.getValue("id").jsonPrimitive.content, "crash", event.getValue("name").jsonPrimitive.content, Instant.parse(event.getValue("occurredAt").jsonPrimitive.content).toEpochMilli(), event.getValue("attributes").toString()))
                pending.delete()
            }
        }
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            if (preferences.crashConsentNow()) runCatching {
                val safe = buildJsonObject { put("id", UUID.randomUUID().toString()); put("type", "crash"); put("name", safeName(throwable::class.java.simpleName)); put("occurredAt", Instant.now().toString()); putJsonObject("attributes") { put("thread", thread.name.take(80)); put("appVersion", com.ant.intelligence.BuildConfig.VERSION_NAME) } }
                pending.writeText(safe.toString())
            }
            previous?.uncaughtException(thread, throwable)
        }
    }
    suspend fun uploadPending(): Int {
        if (account.session.value == null) return 0
        val events = dao.pendingTelemetry(); if (events.isEmpty()) return 0
        val body = buildJsonObject { putJsonArray("events") { events.forEach { event -> addJsonObject { put("id", event.id); put("type", event.type); put("name", event.name); put("occurredAt", Instant.ofEpochMilli(event.occurredAt).toString()); put("attributes", Json.parseToJsonElement(event.attributesJson)) } } } }
        api.uploadTelemetry(body.toString().toRequestBody(com.ant.intelligence.data.remote.AccountRepository.JSON)).close()
        dao.markTelemetryUploaded(events.map { it.id }, System.currentTimeMillis()); return events.size
    }
    private fun safeName(value: String) = value.lowercase().replace(Regex("[^a-z0-9_.-]"), "_").take(80)
    private fun safeAttributes(values: Map<String, Any>) = buildJsonObject { values.entries.take(20).forEach { (key, value) -> when (value) { is Number -> put(key.take(40), value.toDouble()); is Boolean -> put(key.take(40), value); else -> put(key.take(40), value.toString().take(200)) } } }.toString()
}
