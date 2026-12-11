package com.drobosoft.DReader.data.api

import android.content.Context
import android.util.Log
import com.google.android.gms.net.CronetProviderInstaller
import com.google.net.cronet.okhttptransport.CronetCallFactory
import okhttp3.Call
import okhttp3.OkHttpClient
import org.chromium.net.CronetEngine
import java.util.concurrent.TimeUnit

object CronetManager {
    private const val TAG = "CronetManager"

    @Volatile
    private var isInstallerAttempted = false

    @Volatile
    private var cronetCallFactory: Call.Factory? = null

    val defaultFallbackClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        OkHttpClient.Builder()
            .connectionSpecs(listOf(okhttp3.ConnectionSpec.MODERN_TLS))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun installProviderAsync(context: Context) {
        if (isInstallerAttempted) return
        synchronized(this) {
            if (isInstallerAttempted) return
            isInstallerAttempted = true
            try {
                CronetProviderInstaller.installProvider(context.applicationContext)
                    .addOnSuccessListener {
                        Log.i(TAG, "CronetProvider installed successfully via Google Play Services")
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

        synchronized(this) {
            cronetCallFactory?.let { return it }

            installProviderAsync(context)

            val factory = try {
                val engine = CronetEngine.Builder(context.applicationContext)
                    .enableHttp2(true)
                    .enableQuic(true)
                    .build()

                val cronetFactory = CronetCallFactory.newBuilder(engine)
                    .setReadTimeoutMillis(20_000)
                    .setWriteTimeoutMillis(15_000)
                    .build()
                Log.i(TAG, "CronetEngine successfully activated (HTTP/2 & QUIC enabled)")
                cronetFactory
            } catch (e: Throwable) {
                Log.w(TAG, "Failed to initialize CronetEngine; falling back to OkHttpClient: ${e.message}", e)
                fallback
            }

            cronetCallFactory = factory
            return factory
        }
    }
}
