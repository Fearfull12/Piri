package com.mustafa.piri

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

object AppLaunchHelper {

    /**
     * Verilen paket listesinden cihazda yüklü ve başlatılabilir (launchable) olan ilk resmi
     * kurum/banka uygulamasının paket adını döndürür. Yüklü değilse null döner.
     */
    fun findInstalledPackage(context: Context, packages: List<String>): String? {
        val pm = context.packageManager
        for (pkg in packages) {
            if (pm.getLaunchIntentForPackage(pkg) != null) {
                return pkg
            }
        }
        return null
    }

    /**
     * Cihazda yüklü olan resmi uygulamanın gerçek uygulama simgesini (Drawable) döndürür.
     * Uygulama yüklü değilse null döner.
     */
    fun getInstalledAppIcon(context: Context, packages: List<String>): Drawable? {
        val pm = context.packageManager
        for (pkg in packages) {
            if (pm.getLaunchIntentForPackage(pkg) != null) {
                try {
                    return pm.getApplicationIcon(pkg)
                } catch (_: PackageManager.NameNotFoundException) {
                }
            }
        }
        return null
    }

    /**
     * Cihazda yüklü olan resmi uygulamanın başlatma Intent'ini döndürür.
     */
    fun getLaunchIntent(context: Context, packages: List<String>): Intent? {
        val pm = context.packageManager
        for (pkg in packages) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return launchIntent
            }
        }
        return null
    }
}
