package com.mustafa.piri

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

/**
 * Android TextToSpeech motorunda Türkçe için en doğal, gerçekçi ve tok erkek sesini seçen,
 * metni cümle cümle doğal nefes duraklamalarıyla (prosody) okuyan yardımcı sınıf.
 */
object TurkishMaleVoiceHelper {

    val turkishLocale: Locale = Locale("tr", "TR")

    /**
     * Cihazdaki TTS motorunda (Google TTS / Samsung TTS vb.) bulunan Türkçe sesler arasından
     * en yüksek kaliteli (Network / Very High Quality) erkek sesini (ör. tr-tr-x-tmf, tr-tr-x-efu,
     * male) seçer ve tok, doğal bir tonlama için pitch & speechRate ayarlarını uygular.
     */
    fun configureDeepMaleTurkishVoice(tts: TextToSpeech): Boolean {
        val langResult = tts.setLanguage(turkishLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            return false
        }

        var selectedMaleVoice: Voice? = null
        try {
            val availableVoices = tts.voices
            if (!availableVoices.isNullOrEmpty()) {
                val turkishVoices = availableVoices.filter { voice ->
                    voice.locale.language.equals("tr", ignoreCase = true)
                }

                // Google TTS ve Samsung TTS Türkçe erkek ses kodları ve kalite puanlaması:
                // Google TTS Türkçe erkek sesleri genellikle: tr-tr-x-tmf, tr-tr-x-efu, tr-tr-x-tmg, #male
                selectedMaleVoice = turkishVoices.maxByOrNull { voice ->
                    val nameLower = voice.name.lowercase(Locale.ROOT)
                    val features = voice.features ?: emptySet()
                    var score = 0

                    // Erkek sesi tanımlayıcıları
                    if (nameLower.contains("male") && !nameLower.contains("female")) score += 500
                    if (features.any { it.contains("male", ignoreCase = true) && !it.contains("female", ignoreCase = true) }) {
                        score += 500
                    }
                    // Google TTS bilinen Türkçe erkek ses modelleri (tmf, efu, tmg, trd)
                    if (nameLower.contains("tmf") ||
                        nameLower.contains("efu") ||
                        nameLower.contains("tmg") ||
                        nameLower.contains("tr-tr-x-trd")
                    ) {
                        score += 450
                    }
                    // Bilinen kadın seslerini geri plana at
                    if (nameLower.contains("female") ||
                        nameLower.contains("cfs") ||
                        nameLower.contains("tmd") ||
                        nameLower.contains("ymn")
                    ) {
                        score -= 400
                    }

                    // Doğallık ve yüksek kalite (QUALITY_VERY_HIGH = 500, QUALITY_HIGH = 400)
                    score += voice.quality

                    // Yerel (offline) veya düşük gecikmeli doğal sesleri tercih et
                    if (!voice.isNetworkConnectionRequired) {
                        score += 50
                    }

                    score
                }

                if (selectedMaleVoice != null) {
                    tts.voice = selectedMaleVoice
                }
            }
        } catch (_: Exception) {
            // Bazı cihazlarda getVoices desteklenmezse varsayılan Türkçe ses üzerinden toklaştırma yapılır
        }

        // Sesin yapaylığını kıran, tok ve güven veren bir erkek rehber ("Piri") tonu:
        // Erkek sesi seçildiyse hafif tok (0.88f), varsayılan ses kadın ise daha tok (0.80f) pitch uygula.
        val isExplicitMale = selectedMaleVoice?.name?.lowercase(Locale.ROOT)?.let { name ->
            (name.contains("male") && !name.contains("female")) ||
                name.contains("tmf") ||
                name.contains("efu") ||
                name.contains("tmg")
        } == true

        tts.setPitch(if (isExplicitMale) 0.88f else 0.80f)
        // Akıcı, doğal haber spikeri / rehber konuşma hızı
        tts.setSpeechRate(1.06f)

        return true
    }

    /**
     * Yapay zeka / robotik okuma hissini ortadan kaldırmak için metni anlamlı cümle ve
     * bölümlere ayırarak doğal nefes aralıklarıyla (QUEUE_ADD + playSilentUtterance) kuyruğa ekler.
     */
    fun speakNaturally(
        tts: TextToSpeech,
        segments: List<String>,
        utterancePrefix: String = "piri_voice",
        onStartSpeech: () -> Unit,
        onFinishSpeech: () -> Unit
    ) {
        val cleanSegments = segments
            .flatMap { segment ->
                // Uzun paragrafları cümle sonlarından bölerek doğal nefes duraklaması ekle
                segment.split(Regex("(?<=[.!?])\\s+"))
            }
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (cleanSegments.isEmpty()) return

        val lastUtteranceId = "${utterancePrefix}_last_${System.currentTimeMillis()}"
        val firstUtteranceId = "${utterancePrefix}_first_${System.currentTimeMillis()}"

        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId == firstUtteranceId) {
                    onStartSpeech()
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == lastUtteranceId) {
                    onFinishSpeech()
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onFinishSpeech()
            }
        })

        tts.stop()

        cleanSegments.forEachIndexed { index, sentence ->
            val utteranceId = when (index) {
                0 -> firstUtteranceId
                cleanSegments.lastIndex -> lastUtteranceId
                else -> "${utterancePrefix}_seg_$index"
            }

            val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val params = Bundle()
            tts.speak(sentence, queueMode, params, utteranceId)

            // Cümle aralarına 220ms doğal insan nefes/tonlama boşluğu ekle
            if (index < cleanSegments.lastIndex) {
                tts.playSilentUtterance(220L, TextToSpeech.QUEUE_ADD, "${utterancePrefix}_pause_$index")
            }
        }
    }
}
