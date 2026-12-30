package com.example.jaecoovoice.engine

import android.content.Context
import android.net.ConnectivityManager

/**
 * Replaces an old sherpa-onnx model by its tinyasr one in the background (about 35 MB), so nobody has to
 * find a download button after an update. Only on a network that is not metered, and tried once per
 * language and process; until it succeeds the old model keeps working.
 */
class ModelUpgrade(
    private val pending: (String) -> VoiceModel?,
    private val unmetered: () -> Boolean,
    private val download: (VoiceModel, ModelListener) -> Unit
) {
    private val tried = mutableSetOf<String>()

    fun check(language: String) {
        val model = pending(language) ?: return
        if (unmetered() && synchronized(tried) { tried.add(model.id) }) download(model, Log(model.id))
    }

    private class Log(private val id: String) : ModelListener {
        override fun onProgress(percent: Int) = Unit
        override fun onDone() {
            VoiceLog.i(TAG, "$id replaced the old model")
        }
        override fun onError(message: String) = VoiceLog.w(TAG, "upgrade to $id failed: $message")
    }

    companion object {
        private const val TAG = "ModelUpgrade"

        @Volatile
        private var instance: ModelUpgrade? = null

        /** One per process, so a failing download is not repeated at every binding. */
        fun get(context: Context): ModelUpgrade = instance ?: synchronized(this) {
            instance ?: create(context.applicationContext).also { instance = it }
        }

        private fun create(app: Context) = ModelUpgrade(
            pending = { InstalledModels.upgradeFor(app.filesDir, it) },
            unmetered = {
                val network = app.getSystemService(ConnectivityManager::class.java)
                network?.activeNetwork != null && !network.isActiveNetworkMetered
            },
            download = ModelDownloads.get(app)::start
        )
    }
}
