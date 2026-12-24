package de.deinname.flyerserver

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Für Handys, die dauerhaft in einer Zone stehen (reale Flyer, keiner greift danach): nach
 * Neustart oder Stromausfall starten Server und Wi-Fi-Direct-Gruppe von selbst wieder.
 * Geht nur, wenn die Wi-Fi-Direct-Erlaubnis schon erteilt ist (einmal am Anfang über die
 * normalen Buttons in der App) – ohne Erlaubnis macht der Empfänger nichts, da fehlt die UI dafür.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return

        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        val erlaubt = perms.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
        if (!erlaubt) return

        val app = context.applicationContext
        ContextCompat.startForegroundService(app, Intent(app, FlyerServerService::class.java))

        // Eigene, dauerhaft gehaltene Instanz, sonst holt der Garbage Collector sie weg,
        // bevor die Gruppe fertig erstellt ist (es gibt hier keine Activity, die sie hält).
        BootDirect.manager?.stop()
        BootDirect.manager = WifiDirectManager(
            context = app,
            onStatusChanged = { },
            onIpFound = { }
        ).also { it.start(); it.createGroup() }
    }
}

/** Hält die WifiDirectManager-Instanz des BootReceiver am Leben, solange der Prozess läuft. */
object BootDirect {
    var manager: WifiDirectManager? = null
}
