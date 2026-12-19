package com.mustafa.piri

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mustafa.piri.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    companion object {
        const val EXTRA_INSTITUTION_ID = "extra_institution_id"
        private const val UTTERANCE_PREFIX = "piri_tts_utterance"
    }

    private lateinit var binding: ActivityDetailBinding
    private var institution: Institution? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isSpeaking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.detailRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val institutionId = intent.getStringExtra(EXTRA_INSTITUTION_ID)
        val item = institutionId?.let { InstitutionRepository.findById(it) }
        if (item == null) {
            finish()
            return
        }
        institution = item

        // Detay ekranı açıldığında ziyaret sayısını 1 artır (yüksek kullanım takibi)
        UserPreferencesManager.incrementVisitCount(this, item.id)

        binding.tvToolbarDetailTitle.text = item.title
        binding.btnBackDetail.setOnClickListener {
            finish()
        }

        setupFavoriteButton(item)
        bindInstitutionDetails(item)
        tts = TextToSpeech(this, this)
    }

    override fun onResume() {
        super.onResume()
        applySimpleModeTypography()
        institution?.let {
            updatePrimaryActionState(it)
            updateFavoriteButtonUi(it.id)
        }
    }

    private fun applySimpleModeTypography() {
        val isSimple = UserPreferencesManager.isSimpleMode(this)
        binding.tvDetailTitle.textSize = if (isSimple) 24f else 22f
        binding.tvDetailDescription.textSize = if (isSimple) 19f else 17f
        binding.tvWarningMessage.textSize = if (isSimple) 19f else 17f
        binding.tvUsageSteps.textSize = if (isSimple) 19f else 17f
        binding.btnPrimaryOfficialSite.textSize = if (isSimple) 19f else 18f
    }

    private fun setupFavoriteButton(item: Institution) {
        updateFavoriteButtonUi(item.id)
        binding.btnToggleFavoriteDetail.setOnClickListener {
            val isNowFavorite = UserPreferencesManager.toggleFavorite(this, item.id)
            updateFavoriteButtonUi(item.id)
            val msg = if (isNowFavorite) {
                "★ ${item.title} favorilere eklendi"
            } else {
                "${item.title} favorilerden çıkarıldı"
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFavoriteButtonUi(id: String) {
        val isFav = UserPreferencesManager.isFavorite(this, id)
        if (isFav) {
            binding.btnToggleFavoriteDetail.text = "Favoride"
            binding.btnToggleFavoriteDetail.setIconResource(R.drawable.ic_star_filled)
        } else {
            binding.btnToggleFavoriteDetail.text = "Favori Ekle"
            binding.btnToggleFavoriteDetail.setIconResource(R.drawable.ic_star_outline)
        }
    }

    private fun bindInstitutionDetails(item: Institution) {
        val accentColor = ContextCompat.getColor(this, item.accentColorRes)

        binding.viewDetailAccent.setBackgroundColor(accentColor)
        val officialAppIcon = OfficialIconRenderer.getAppOrOfficialBrandIcon(this, item)
        binding.ivDetailIcon.clearColorFilter()
        binding.ivDetailIcon.setImageDrawable(officialAppIcon)

        binding.tvDetailTitle.text = item.title
        binding.tvDetailDescription.text = item.description
        binding.tvWarningMessage.text = item.fraudWarning

        val formattedSteps = item.steps.mapIndexed { index, step ->
            val cleanStep = step.replace(Regex("^\\d+\\.\\s*"), "")
            "${index + 1}. $cleanStep"
        }.joinToString(separator = "\n\n")
        binding.tvUsageSteps.text = formattedSteps

        updatePrimaryActionState(item)

        if (!item.secondaryUrl.isNullOrBlank() && !item.secondaryButtonText.isNullOrBlank()) {
            binding.btnSecondaryOfficialSite.visibility = View.VISIBLE
            binding.btnSecondaryOfficialSite.text = item.secondaryButtonText
            binding.btnSecondaryOfficialSite.setOnClickListener {
                UserPreferencesManager.incrementVisitCount(this, item.id)
                openInDefaultBrowser(item.secondaryUrl)
            }
        } else {
            binding.btnSecondaryOfficialSite.visibility = View.GONE
        }

        binding.btnTtsToggle.setOnClickListener {
            toggleSpeech()
        }
    }

    /**
     * Özel ayar kısayolu (örn. Otomatik Doldurma) gerektiriyorsa doğrudan sistem ayarlarına;
     * aksi halde cihazda yüklü resmi uygulamaya veya varsayılan tarayıcıdaki resmi siteye yönlendirir.
     */
    private fun updatePrimaryActionState(item: Institution) {
        if (item.opensAutofillSettings) {
            binding.tvAppStatusHint.text = "✓ Telefonunuzun Güvenli Şifre ve Otomatik Doldurma Ayarı"
            binding.tvAppStatusHint.setTextColor(ContextCompat.getColor(this, R.color.btn_safe_green))
            binding.btnPrimaryOfficialSite.text = item.primaryButtonText
            binding.btnPrimaryOfficialSite.setIconResource(R.drawable.ic_key_lock)

            val clickAction = View.OnClickListener {
                stopSpeech()
                UserPreferencesManager.incrementVisitCount(this, item.id)
                AutofillSettingsHelper.openAutofillSettings(this)
            }
            binding.btnPrimaryOfficialSite.setOnClickListener(clickAction)
            binding.flDetailIconBadge.setOnClickListener(clickAction)
            return
        }

        binding.btnPrimaryOfficialSite.setIconResource(R.drawable.ic_open_browser)
        val installedLaunchIntent = AppLaunchHelper.getLaunchIntent(this, item.appPackages)

        if (installedLaunchIntent != null) {
            binding.tvAppStatusHint.text = "✓ Resmi Uygulama Yüklü (Simgeye Dokunun)"
            binding.tvAppStatusHint.setTextColor(ContextCompat.getColor(this, R.color.btn_safe_green))
            binding.btnPrimaryOfficialSite.text = item.openAppButtonText

            val clickAction = View.OnClickListener {
                UserPreferencesManager.incrementVisitCount(this, item.id)
                openOfficialAppOrFallbackToSite(installedLaunchIntent, item.primaryUrl)
            }
            binding.btnPrimaryOfficialSite.setOnClickListener(clickAction)
            binding.flDetailIconBadge.setOnClickListener(clickAction)
        } else {
            binding.tvAppStatusHint.text = "${item.primaryUrl.removePrefix("https://")} (Simgeye Dokunun)"
            binding.tvAppStatusHint.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.btnPrimaryOfficialSite.text = item.primaryButtonText

            val clickAction = View.OnClickListener {
                UserPreferencesManager.incrementVisitCount(this, item.id)
                openInDefaultBrowser(item.primaryUrl)
            }
            binding.btnPrimaryOfficialSite.setOnClickListener(clickAction)
            binding.flDetailIconBadge.setOnClickListener(clickAction)
        }
    }

    private fun openOfficialAppOrFallbackToSite(appIntent: Intent, fallbackUrl: String) {
        stopSpeech()
        try {
            startActivity(appIntent)
        } catch (_: Exception) {
            openInDefaultBrowser(fallbackUrl)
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

        val item = institution ?: return
        val engine = tts
        if (!isTtsReady || engine == null) {
            Toast.makeText(this, getString(R.string.tts_not_available), Toast.LENGTH_LONG).show()
            return
        }

        TurkishMaleVoiceHelper.configureDeepMaleTurkishVoice(engine)

        val speechSegments = mutableListOf<String>()
        speechSegments.add(item.title + ".")
        speechSegments.add(item.description)
        speechSegments.add("Dolandırıcılığa karşı hayati uyarı: " + item.fraudWarning)
        speechSegments.add("Adım adım yapılması gerekenler:")
        item.steps.forEachIndexed { index, step ->
            val cleanStep = step.replace(Regex("^\\d+\\.\\s*"), "")
            speechSegments.add("${index + 1}. adım. $cleanStep")
        }

        updateTtsButtonState(speaking = true)
        TurkishMaleVoiceHelper.speakNaturally(
            tts = engine,
            segments = speechSegments,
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
            binding.btnTtsToggle.text = getString(R.string.btn_tts_stop)
            binding.btnTtsToggle.setIconResource(R.drawable.ic_stop_circle)
            binding.btnTtsToggle.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_tts_stop_red)
            )
        } else {
            binding.btnTtsToggle.text = getString(R.string.btn_tts_listen)
            binding.btnTtsToggle.setIconResource(R.drawable.ic_volume_up)
            binding.btnTtsToggle.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_tts_blue)
            )
        }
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
