package com.mustafa.piri

import android.net.Uri

/**
 * İnternet bağlantısı gerektirmeden telefon numaralarını yerel olarak temizleyen ve
 * Türkiye'deki resmi devlet/banka çağrı merkezleri ile yurtdışı risk analizini yapan sınıf.
 */
object PhoneNumberAnalyzer {

    enum class RiskLevel {
        OFFICIAL_SAFE,
        CAUTION_UNKNOWN,
        HIGH_RISK_FOREIGN
    }

    data class AnalysisResult(
        val cleanedNumber: String,
        val displayNumber: String,
        val riskLevel: RiskLevel,
        val statusTitle: String,
        val institutionName: String?,
        val message: String,
        val speechSummary: String
    )

    /**
     * Türkiye'deki resmi devlet hatları ve ana bankaların resmi müşteri iletişim merkezleri.
     * Anahtarlar boşluksuz, tiresiz normalize edilmiş formatta tutulur.
     */
    private val officialDirectory: Map<String, String> = mapOf(
        // Resmi Devlet Hatları
        "182" to "MHRS Hastane Randevu Sistemi (Sağlık Bakanlığı)",
        "170" to "SGK / Çalışma Hayatı İletişim Merkezi (ALO 170)",
        "199" to "Nüfus ve Vatandaşlık İşleri Çağrı Merkezi (ALO 199)",
        "112" to "112 Acil Çağrı Merkezi (Polis, Jandarma, Ambulans, İtfaiye)",
        "160" to "e-Devlet Kapısı Çağrı Merkezi (ALO 160)",
        "189" to "Vergi İletişim Merkezi — VİMER (Gelir İdaresi Başkanlığı)",
        "150" to "CİMER İletişim Merkezi (ALO 150)",
        "181" to "Çevre, Şehircilik ve Tapu Bilgi Hattı (ALO 181)",
        "183" to "Aile ve Sosyal Destek Hattı (ALO 183)",
        "184" to "Sağlık Bakanlığı İletişim Merkezi — SABİM (ALO 184)",
        "4441788" to "PTT Çağrı Merkezi",

        // Türkiye'deki Resmi Banka Çağrı Merkezleri
        "4440000" to "Ziraat Bankası Müşteri İletişim Merkezi",
        "08502200000" to "Ziraat Bankası Müşteri İletişim Merkezi",
        "08502220400" to "Halkbank Dialog",
        "08502220724" to "VakıfBank Müşteri İletişim Merkezi",
        "08507240724" to "Türkiye İş Bankası Telefon Şubesi",
        "4440333" to "Garanti BBVA Müşteri İletişim Merkezi",
        "4442525" to "Akbank Müşteri İletişim Merkezi",
        "4440444" to "Yapı Kredi Müşteri İletişim Merkezi",
        "08502220444" to "Yapı Kredi Müşteri İletişim Merkezi",
        "08502220900" to "QNB Bank Çağrı Merkezi",
        "08502220800" to "DenizBank İletişim Merkezi",
        "08502000666" to "TEB (Türk Ekonomi Bankası) Çağrı Merkezi",
        "4440123" to "Kuveyt Türk Çağrı Merkezi",
        "08502510123" to "Kuveyt Türk Çağrı Merkezi",
        "08502223663" to "Enpara.com Çözüm Merkezi",
        "08502220600" to "ING Türkiye Çağrı Merkezi",
        "08502220555" to "Türkiye Finans Müşteri İletişim Merkezi",
        "08502225666" to "Albaraka Türk Müşteri İletişim Merkezi",
        "08502205000" to "Ziraat Katılım Müşteri İletişim Merkezi",
        "08502021202" to "Vakıf Katılım Müşteri İletişim Merkezi",
        "08502222626" to "Emlak Katılım Müşteri İletişim Merkezi",
        "4448888" to "Fibabanka Telefon Bankacılığı",
        "08502227878" to "Şekerbank Çağrı Merkezi",
        "08502110111" to "HSBC Türkiye Telefon Bankacılığı"
    )

    /**
     * Yapıştırılan veya yazılan numaradaki boşluk, tire, parantez, nokta ve gizli unicode
     * karakterleri temizler; baştaki '+' işaretini (varsa) korur.
     */
    fun sanitizeInput(raw: String): String {
        val trimmed = raw.trim()
        val builder = StringBuilder()
        for (ch in trimmed) {
            if (ch == '+' && builder.isEmpty()) {
                builder.append(ch)
            } else if (ch.isDigit()) {
                builder.append(ch)
            }
        }
        return builder.toString()
    }

    /**
     * Temizlenen numarayı analiz eder ve yerel güvenlik kararını döndürür.
     * Geçersiz veya çok kısa (< 3 rakam) girişlerde null döner.
     */
    fun analyze(rawInput: String): AnalysisResult? {
        val cleaned = sanitizeInput(rawInput)
        val digitCount = cleaned.count { it.isDigit() }
        if (digitCount < 3) {
            return null
        }

        // 1. Önce Türkiye yerel formatına normalize ederek resmi listede ara
        val nationalCandidates = buildNationalLookupCandidates(cleaned)
        for (candidate in nationalCandidates) {
            val officialName = officialDirectory[candidate]
            if (officialName != null) {
                val formatted = formatForDisplay(candidate)
                val msg = "Kayıtlı Resmi Hat: $officialName. Yine de arayan kişiye SMS şifrenizi vermeyin, şüphelenirseniz kapatıp bu numarayı kendiniz geri arayın."
                return AnalysisResult(
                    cleanedNumber = candidate,
                    displayNumber = formatted,
                    riskLevel = RiskLevel.OFFICIAL_SAFE,
                    statusTitle = "Kayıtlı Resmi Hat",
                    institutionName = officialName,
                    message = msg,
                    speechSummary = "Güvenli kayıtlı hat. $msg"
                )
            }
        }

        // 2. Yurtdışı numara kontrolü:
        //    +90 veya 0 (veya 0090) ile başlamayan, ayrıca 7 haneli 444'lü çağrı merkezi olmayan numaralar
        val isForeign = isForeignNumber(cleaned)
        if (isForeign) {
            val msg = "Dikkat! Yurtdışı kaynaklı numara. Bankalar ve devlet kurumları sizi yurtdışı numaralardan aramaz."
            return AnalysisResult(
                cleanedNumber = cleaned,
                displayNumber = formatForDisplay(cleaned),
                riskLevel = RiskLevel.HIGH_RISK_FOREIGN,
                statusTitle = "Yüksek Risk — Yurtdışı Numara",
                institutionName = null,
                message = msg,
                speechSummary = "Yüksek risk uyarısı! $msg"
            )
        }

        // 3. Kayıtlı resmi kurumlarda bulunmayan yerel numara (0850, 0212, 0312, 05XX, 444 vb.)
        val normalizedLocal = normalizeTurkishDisplayNumber(cleaned)
        val msg = "Bu numara kayıtlı resmi kurumlar arasında bulunamadı. Aşağıdaki butonlarla internetteki dolandırıcılık bildirimlerini kontrol edin."
        return AnalysisResult(
            cleanedNumber = normalizedLocal,
            displayNumber = formatForDisplay(normalizedLocal),
            riskLevel = RiskLevel.CAUTION_UNKNOWN,
            statusTitle = "Kayıtlı Resmi Kurumlarda Bulunamadı",
            institutionName = null,
            message = msg,
            speechSummary = "Dikkat. $msg"
        )
    }

    private fun buildNationalLookupCandidates(cleaned: String): List<String> {
        val candidates = mutableListOf<String>()
        candidates.add(cleaned)

        when {
            cleaned.startsWith("+90") -> {
                val rest = cleaned.removePrefix("+90")
                if (rest.isNotEmpty()) {
                    candidates.add(rest)
                    if (!rest.startsWith("0") && !rest.startsWith("444")) {
                        candidates.add("0$rest")
                    }
                }
            }
            cleaned.startsWith("0090") -> {
                val rest = cleaned.removePrefix("0090")
                if (rest.isNotEmpty()) {
                    candidates.add(rest)
                    if (!rest.startsWith("0") && !rest.startsWith("444")) {
                        candidates.add("0$rest")
                    }
                }
            }
            cleaned.startsWith("90") && cleaned.length == 12 -> {
                val rest = cleaned.removePrefix("90")
                candidates.add("0$rest")
            }
            cleaned.length == 10 && cleaned.startsWith("850") -> {
                candidates.add("0$cleaned")
            }
        }
        return candidates.distinct()
    }

    private fun isForeignNumber(cleaned: String): Boolean {
        // '+' ile başlayıp '+90' olmayan her numara kesinlikle yurtdışıdır
        if (cleaned.startsWith("+")) {
            return !cleaned.startsWith("+90")
        }
        // '00' uluslararası çıkış kodu ile başlayıp '0090' olmayan her numara yurtdışıdır
        if (cleaned.startsWith("00")) {
            return !cleaned.startsWith("0090")
        }
        // '0' ile başlayan numaralar Türkiye içi numaradır
        if (cleaned.startsWith("0")) {
            return false
        }
        // 7 haneli '444XXXX' Türkiye ulusal çağrı merkezi formatıdır
        if (cleaned.length == 7 && cleaned.startsWith("444")) {
            return false
        }
        // 3 haneli '1XX' Türkiye acil/kamu kısa kod formatıdır
        if (cleaned.length == 3 && cleaned.startsWith("1")) {
            return false
        }
        // +90 veya 0 ile başlamayan diğer tüm numaralar yurtdışı/şüpheli kabul edilir
        return true
    }

    private fun normalizeTurkishDisplayNumber(cleaned: String): String {
        return when {
            cleaned.startsWith("+90") -> {
                val rest = cleaned.removePrefix("+90")
                if (rest.length == 10) "0$rest" else cleaned
            }
            cleaned.startsWith("0090") -> {
                val rest = cleaned.removePrefix("0090")
                if (rest.length == 10) "0$rest" else cleaned
            }
            else -> cleaned
        }
    }

    fun formatForDisplay(cleaned: String): String {
        return when {
            cleaned.length == 11 && cleaned.startsWith("0") -> {
                "${cleaned.substring(0, 4)} ${cleaned.substring(4, 7)} ${cleaned.substring(7, 9)} ${cleaned.substring(9, 11)}"
            }
            cleaned.length == 7 && cleaned.startsWith("444") -> {
                "${cleaned.substring(0, 3)} ${cleaned.substring(3, 4)} ${cleaned.substring(4, 7)}"
            }
            else -> cleaned
        }
    }

    fun buildGoogleFraudSearchUrl(cleanedNumber: String): String {
        val encoded = Uri.encode(cleanedNumber)
        return "https://www.google.com/search?q=%22$encoded%22+doland%C4%B1r%C4%B1c%C4%B1+OR+%C5%9Fikayet+OR+kim+ar%C4%B1yor"
    }

    fun buildSikayetvarSearchUrl(cleanedNumber: String): String {
        val encoded = Uri.encode(cleanedNumber)
        return "https://www.sikayetvar.com/arama?q=$encoded"
    }

    fun buildGoogleCommentsSearchUrl(cleanedNumber: String): String {
        val encoded = Uri.encode(cleanedNumber)
        return "https://www.google.com/search?q=%22$encoded%22"
    }
}
