package com.drobosoft.DReader.data.api

import android.content.Context
import android.util.Log
import com.google.android.gms.net.CronetProviderInstaller
import com.google.net.cronet.okhttptransport.CronetCallFactory
import okhttp3.Call
import okhttp3.OkHttpClient
import org.chromium.net.CronetEngine
object CronetManager {
    private const val TAG = "CronetManager"

    @Volatile
    private var isInstallerAttempted = false

    @Volatile
    private var cronetCallFactory: Call.Factory? = null

    val defaultFallbackClient: OkHttpClient
        get() = HttpClientProvider.modernTlsClient

    fun installProviderAsync(context: Context) {
        if (isInstallerAttempted) return
        val appContext = context.applicationContext
        synchronized(this) {
            if (isInstallerAttempted) return
            isInstallerAttempted = true
            try {
                CronetProviderInstaller.installProvider(appContext)
                    .addOnSuccessListener {
                        Log.i(TAG, "CronetProvider installed successfully via Google Play Services")
                        tryActivateCronet(appContext)
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "CronetProvider installation failed (e.g. no Play Services on e-ink device): ${e.message}", e)
                    }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to trigger CronetProviderInstaller: ${e.message}", e)
            }
        }
    }

    fun getCallFactory(context: Context, fallback: OkHttpClient = defaultFallbackClient): Call.Factory {
        cronetCallFactory?.let { return it }
        val appContext = context.applicationContext
        installProviderAsync(appContext)
        return tryActivateCronet(appContext) ?: fallback
    }

    private fun tryActivateCronet(appContext: Context): Call.Factory? {
        cronetCallFactory?.let { return it }
        synchronized(this) {
            cronetCallFactory?.let { return it }
            return try {
                val engine = CronetEngine.Builder(appContext)
                    .enableHttp2(true)
                    .enableQuic(true)
                    .build()

                val factory = CronetCallFactory.newBuilder(engine)
                    .setReadTimeoutMillis(20_000)
                    .setWriteTimeoutMillis(15_000)
                    .build()
                cronetCallFactory = factory
                Log.i(TAG, "CronetEngine successfully activated (HTTP/2 & QUIC enabled)")
                factory
            } catch (e: Throwable) {
                Log.w(
                    TAG,
                    "CronetEngine not ready yet; using OkHttpClient fallback: ${e.message}",
                )
                null
            }
        }
    }
}
