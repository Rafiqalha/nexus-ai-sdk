package id.nexusai.demo

import android.app.Application
import android.util.Log
import id.nexusai.sdk.NexusAI

/**
 * Application class — NexusAI engine is initialized here (once, on cold start).
 * Per AGENTS.md: "NexusAI.initializeEngine() dipanggil SEKALI di Application.onCreate()"
 */
class NexusApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Inisialisasi menggunakan Production API Key (Signed Ed25519)
        val prodApiKey = "bmV4dXNfcHJvZF9kZXZpY2VfMS4xNzE4NTUzNjAw.vyL2s2/dVlxAJvjWySSOUs5oo06yuqLIbgmPlgFswEEo2IWRDhumIHD9PJIBpBsMmV0dyZhsvpoulSqnB8xFBA=="
        val success = NexusAI.initializeEngine(prodApiKey, this)
        Log.d("NexusAI", if (success) "✅ Engine initialized" else "❌ Engine init FAILED")
    }
}
