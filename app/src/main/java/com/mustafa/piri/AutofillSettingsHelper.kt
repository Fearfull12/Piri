package com.mustafa.piri

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

/**
 * Farklı telefon markalarında (Samsung, Xiaomi, Pixel, Oppo vb.) çökmeden
 * Otomatik Doldurma / Şifre Yöneticisi ayarlarını açan güvenli yardımcı sınıf.
 */
object AutofillSettingsHelper {

    private const val ACTION_AUTOFILL_SETTINGS = "android.settings.AUTOFILL_SETTINGS"

    fun openAutofillSettings(context: Context): Boolean {
        val fallbackChain: List<Pair<Intent, String?>> = listOf(
            // 1. Öncelik: Doğrudan Otomatik Doldurma Ayarları
            Intent(ACTION_AUTOFILL_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } to null,

            // 2. Yedek: Şifreler ve Hesaplar (Sync / Accounts Settings)
            Intent(Settings.ACTION_SYNC_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } to "Açılan menüden 'Otomatik Doldurma' veya 'Şifreler' bölümüne dokunun.",

            // 3. Yedek: Güvenlik ve Gizlilik Ayarları
            Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } to "Açılan menüden 'Şifreler' veya 'Otomatik Doldurma' bölümünü seçin.",

            // 4. Son Çare: Genel Telefon Ayarları
            Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } to "Ayarlarda 'Şifreler ve Hesaplar' veya 'Otomatik Doldurma' bölümünü açın."
        )

        for ((intent, helperHint) in fallbackChain) {
            try {
                context.startActivity(intent)
                if (!helperHint.isNullOrBlank()) {
                    Toast.makeText(context, helperHint, Toast.LENGTH_LONG).show()
                }
                return true
            } catch (_: Exception) {
                // Bu cihazda desteklenmiyorsa veya üretici kısıtladıysa bir sonraki yedeğe geç
            }
        }

        Toast.makeText(
            context,
            "Telefon ayarları açılamadı. Lütfen Ayarlar > Şifreler ve Hesaplar menüsünü açın.",
            Toast.LENGTH_LONG
        ).show()
        return false
    }
}
