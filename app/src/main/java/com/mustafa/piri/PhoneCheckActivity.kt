package com.mustafa.piri

import android.content.ActivityNotFoundException
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mustafa.piri.databinding.ActivityPhoneCheckBinding

class PhoneCheckActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    companion object {
        private const val UTTERANCE_PREFIX = "piri_phone_check_tts"
    }

    private lateinit var binding: ActivityPhoneCheckBinding
    private var lastResult: PhoneNumberAnalyzer.AnalysisResult? = null
    private var isSanitizingInput = false

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isSpeaking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPhoneCheckBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.phoneCheckRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        UserPreferencesManager.incrementVisitCount(this, InstitutionRepository.ID_PHONE_CHECK)

        binding.btnBackPhoneCheck.setOnClickListener {
            finish()
        }

        setupInputControls()
        setupResearchButtons()
        setupTtsButton()

        tts = TextToSpeech(this, this)
    }

    override fun onResume() {
        super.onResume()
        applySimpleModeTypography()
    }

    private fun applySimpleModeTypography() {
        val isSimple = UserPreferencesManager.isSimpleMode(this)
        binding.tvInputHeading.textSize = if (isSimple) 22f else 20f
        binding.etPhoneNumber.textSize = if (isSimple) 24f else 22f
        binding.btnAnalyzeNumber.textSize = if (isSimple) 19f else 18f
        binding.tvResultTitle.textSize = if (isSimple) 22f else 20f
        binding.tvResultMessage.textSize = if (isSimple) 20f else 18f
        binding.tvResearchHeading.textSize = if (isSimple) 21f else 19f
        binding.btnSearchGoogleFraud.textSize = if (isSimple) 18f else 17f
        binding.btnSearchSikayetvar.textSize = if (isSimple) 18f else 17f
        binding.btnSearchGoogleComments.textSize = if (isSimple) 18f else 17f
        binding.tvOfflineNote.textSize = if (isSimple) 17f else 15f
    }

    private fun setupInputControls() {
        // Yapıştırılan veya yazılan numaradaki boşluk, tire, parantez gibi karakterleri otomatik temizle
        binding.etPhoneNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isSanitizingInput) return
                val raw = s?.toString().orEmpty()
                val sanitized = PhoneNumberAnalyzer.sanitizeInput(raw)
                if (sanitized != raw) {
                    isSanitizingInput = true
                    binding.etPhoneNumber.setText(sanitized)
                    binding.etPhoneNumber.setSelection(sanitized.length)
                    isSanitizingInput = false
                }
                binding.btnClearPhone.visibility =
                    if (sanitized.isNotEmpty()) View.VISIBLE else View.GONE
            }
        })

        binding.etPhoneNumber.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                runLocalAnalysis()
                true
            } else {
                false
            }
        }

        binding.btnClearPhone.setOnClickListener {
            stopSpeech()
            binding.etPhoneNumber.setText("")
            binding.layoutResultSection.visibility = View.GONE
            lastResult = null
        }

        binding.btnPasteNumber.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager
            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
            val cleaned = PhoneNumberAnalyzer.sanitizeInput(clipText)
            if (cleaned.isEmpty()) {
                Toast.makeText(this, "Panoda kopyalanmış telefon numarası bulunamadı.", Toast.LENGTH_SHORT).show()
            } else {
                isSanitizingInput = true
                binding.etPhoneNumber.setText(cleaned)
                binding.etPhoneNumber.setSelection(cleaned.length)
                isSanitizingInput = false
                binding.btnClearPhone.visibility = View.VISIBLE
                runLocalAnalysis()
            }
        }

        binding.btnAnalyzeNumber.setOnClickListener {
            runLocalAnalysis()
        }
    }

    private fun runLocalAnalysis() {
        stopSpeech()
        hideKeyboard()

        val input = binding.etPhoneNumber.text?.toString().orEmpty()
        val result = PhoneNumberAnalyzer.analyze(input)
        if (result == null) {
            Toast.makeText(
                this,
                "Lütfen kontrol etmek istediğiniz en az 3 haneli bir numara girin.",
                Toast.LENGTH_LONG
            ).show()
            binding.layoutResultSection.visibility = View.GONE
            lastResult = null
            return
        }

        lastResult = result
        renderAnalysisResult(result)
    }

    private fun renderAnalysisResult(result: PhoneNumberAnalyzer.AnalysisResult) {
        binding.layoutResultSection.visibility = View.VISIBLE
        binding.tvResultTitle.text = result.statusTitle
        binding.tvAnalyzedNumberPill.text = "Sorgulanan: ${result.displayNumber}"
        binding.tvResultMessage.text = result.message

        when (result.riskLevel) {
            PhoneNumberAnalyzer.RiskLevel.OFFICIAL_SAFE -> {
                binding.cardAnalysisResult.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_safe_bg)
                )
                binding.cardAnalysisResult.strokeColor =
                    ContextCompat.getColor(this, R.color.status_safe_stroke)
                binding.tvResultTitle.setTextColor(
                    ContextCompat.getColor(this, R.color.status_safe_title)
                )
                binding.tvResultMessage.setTextColor(
                    ContextCompat.getColor(this, R.color.status_safe_text)
                )
                binding.ivResultStatusIcon.setImageResource(R.drawable.ic_shield_check)
                binding.ivResultStatusIcon.setColorFilter(
                    ContextCompat.getColor(this, R.color.status_safe_stroke)
                )
            }

            PhoneNumberAnalyzer.RiskLevel.HIGH_RISK_FOREIGN -> {
                binding.cardAnalysisResult.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.warning_bg)
                )
                binding.cardAnalysisResult.strokeColor =
                    ContextCompat.getColor(this, R.color.warning_stroke)
                binding.tvResultTitle.setTextColor(
                    ContextCompat.getColor(this, R.color.warning_title)
                )
                binding.tvResultMessage.setTextColor(
                    ContextCompat.getColor(this, R.color.warning_text)
                )
                binding.ivResultStatusIcon.setImageResource(R.drawable.ic_warning_alert)
                binding.ivResultStatusIcon.clearColorFilter()
            }

            PhoneNumberAnalyzer.RiskLevel.CAUTION_UNKNOWN -> {
                binding.cardAnalysisResult.setCardBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_caution_bg)
                )
                binding.cardAnalysisResult.strokeColor =
                    ContextCompat.getColor(this, R.color.status_caution_stroke)
                binding.tvResultTitle.setTextColor(
                    ContextCompat.getColor(this, R.color.status_caution_title)
                )
                binding.tvResultMessage.setTextColor(
                    ContextCompat.getColor(this, R.color.status_caution_text)
                )
                binding.ivResultStatusIcon.setImageResource(R.drawable.ic_warning_alert)
                binding.ivResultStatusIcon.setColorFilter(
                    ContextCompat.getColor(this, R.color.status_caution_stroke)
                )
            }
        }
    }

    private fun setupResearchButtons() {
        binding.btnSearchGoogleFraud.setOnClickListener {
            val number = lastResult?.cleanedNumber ?: return@setOnClickListener
            openInDefaultBrowser(PhoneNumberAnalyzer.buildGoogleFraudSearchUrl(number))
        }

        binding.btnSearchSikayetvar.setOnClickListener {
            val number = lastResult?.cleanedNumber ?: return@setOnClickListener
            openInDefaultBrowser(PhoneNumberAnalyzer.buildSikayetvarSearchUrl(number))
        }

        binding.btnSearchGoogleComments.setOnClickListener {
            val number = lastResult?.cleanedNumber ?: return@setOnClickListener
            openInDefaultBrowser(PhoneNumberAnalyzer.buildGoogleCommentsSearchUrl(number))
        }
    }

    private fun openInDefaultBrowser(url: String) {
        stopSpeech()
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.browser_open_error), Toast.LENGTH_LONG).show()
        }
    }

    private fun setupTtsButton() {
        binding.btnTtsResult.setOnClickListener {
            toggleSpeech()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts
            if (engine != null) {
                isTtsReady = TurkishMaleVoiceHelper.configureDeepMaleTurkishVoice(engine)
            }
        } else {
            isTtsReady = false
        }
    }

    private fun toggleSpeech() {
        if (isSpeaking) {
            stopSpeech()
            return
        }

        val result = lastResult ?: return
        val engine = tts
        if (!isTtsReady || engine == null) {
            Toast.makeText(this, getString(R.string.tts_not_available), Toast.LENGTH_LONG).show()
            return
        }

        TurkishMaleVoiceHelper.configureDeepMaleTurkishVoice(engine)

        val segments = listOf(
            "Numara kontrol sonucu.",
            result.speechSummary
        )

        updateTtsButtonState(speaking = true)
        TurkishMaleVoiceHelper.speakNaturally(
            tts = engine,
            segments = segments,
            utterancePrefix = UTTERANCE_PREFIX,
            onStartSpeech = {
                runOnUiThread { updateTtsButtonState(speaking = true) }
            },
            onFinishSpeech = {
                runOnUiThread { updateTtsButtonState(speaking = false) }
            }
        )
    }

    private fun stopSpeech() {
        if (tts?.isSpeaking == true || isSpeaking) {
            tts?.stop()
        }
        updateTtsButtonState(speaking = false)
    }

    private fun updateTtsButtonState(speaking: Boolean) {
        isSpeaking = speaking
        if (speaking) {
            binding.btnTtsResult.text = getString(R.string.btn_tts_stop)
            binding.btnTtsResult.setIconResource(R.drawable.ic_stop_circle)
            binding.btnTtsResult.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_tts_stop_red)
            )
        } else {
            binding.btnTtsResult.text = "Sonucu Sesli Dinle"
            binding.btnTtsResult.setIconResource(R.drawable.ic_volume_up)
            binding.btnTtsResult.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_tts_blue)
            )
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.etPhoneNumber.windowToken, 0)
    }

    override fun onPause() {
        stopSpeech()
        super.onPause()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
