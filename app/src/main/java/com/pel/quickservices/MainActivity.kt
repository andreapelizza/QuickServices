package com.pel.quickservices

import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val REQUEST_CODE_CALL_REDIRECT = 4146

    // Package name di Locus Map Pro. Se non e' corretto,
    // apri Impostazioni > App > Locus Map Pro > (in alto, sotto il nome)
    // e cambia questa riga con quello giusto.
    private val LOCUS_PACKAGE = "menion.android.locus.pro"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnDns).setOnClickListener {
            openNetworkSettings()
        }

        findViewById<Button>(R.id.btnLocusOpen).setOnClickListener {
            openApp(LOCUS_PACKAGE)
        }

        findViewById<Button>(R.id.btnLocusInfo).setOnClickListener {
            openAppInfo(LOCUS_PACKAGE)
        }

        findViewById<Button>(R.id.btnCallRedirect).setOnClickListener {
            requestCallRedirectionRole()
        }
    }

    /** Richiede il ruolo di sistema per reindirizzare/modificare le chiamate in uscita. */
    private fun requestCallRedirectionRole() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(this, "Richiede Android 10 o superiore.", Toast.LENGTH_LONG).show()
            return
        }

        val roleManager = getSystemService(RoleManager::class.java)

        if (!roleManager.isRoleAvailable(RoleManager.ROLE_CALL_REDIRECTION)) {
            Toast.makeText(
                this,
                "Questo dispositivo non supporta il ruolo di reindirizzamento chiamate.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION)) {
            Toast.makeText(this, "Gia' attivo.", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION)
        startActivityForResult(intent, REQUEST_CODE_CALL_REDIRECT)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_CALL_REDIRECT) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "Reindirizzamento chiamate attivato.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Attivazione annullata.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Apre la schermata di sistema Rete e Internet, dove risiede anche il DNS privato. */
    private fun openNetworkSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_NETWORK_PROVIDER_SETTINGS)
        } else {
            Intent(Settings.ACTION_WIRELESS_SETTINGS)
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Fallback estremo: impostazioni generali
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    /** Prova ad aprire direttamente l'app indicata. */
    private fun openApp(packageName: String) {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(
                this,
                "App non trovata ($packageName). Verifica il package name.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /** Apre la schermata "Informazioni app" di sistema, da cui l'utente puo' toccare "Forza arresto". */
    private fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.parse("package:$packageName")
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Impossibile aprire Info app.", Toast.LENGTH_SHORT).show()
        }
    }
}
