package de.deinname.flyerserver

object AppConfig {
    const val PORT = 8080
    
    // Wi-Fi Direct zwingt uns zu einem Namen, der mit "DIRECT-xy" beginnt (xy = 2 Pflichtzeichen)!
    const val WIFI_PASS = "flyer1234" // Mindestens 8 Zeichen
    // Passwort direkt im Netzwerknamen, weil Android in der normalen WLAN-Liste (Systemeinstellungen)
    // nur den Namen anzeigt – keine zusätzliche App-Nachricht. So sieht man das Passwort schon vor dem Verbinden.
    const val WIFI_SSID = "DIRECT-FL-Flyer-PW-$WIFI_PASS"
}
