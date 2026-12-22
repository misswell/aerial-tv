package app.orchard.tv

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Parcel
import android.os.ResultReceiver
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

internal object BackgroundStartup {
    const val PACKAGE = "com.aerial.audiobalance"

    // Only a service is allowed here. Missing, disabled or older builds never open their UI.
    suspend fun start(context: Context, pkg: String): Boolean {
        if (pkg != PACKAGE || Build.VERSION.SDK_INT < 26) return false
        val ready = CompletableDeferred<Boolean>()
        val reply = object : ResultReceiver(Handler(Looper.getMainLooper())) {
            override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
                ready.complete(resultCode == 1)
            }
        }
        // Marshaling the anonymous subclass directly makes the other process load our
        // private (and R8-renamed) class. Send only the framework's Binder proxy.
        val parcel = Parcel.obtain()
        val proxy = try {
            reply.writeToParcel(parcel, 0)
            parcel.setDataPosition(0)
            ResultReceiver.CREATOR.createFromParcel(parcel)
        } finally {
            parcel.recycle()
        }
        val request = Intent("$pkg.START_BACKGROUND")
            .setClassName(pkg, "$pkg.AutoLevelService")
            .putExtra("ready", proxy)
        try {
            if (context.startForegroundService(request) == null) return false
        } catch (e: RuntimeException) {
            android.util.Log.w("AerialStartup", "Background startup unavailable", e)
            return false
        }
        return withTimeoutOrNull(5_000L) { ready.await() } ?: false
    }
}
