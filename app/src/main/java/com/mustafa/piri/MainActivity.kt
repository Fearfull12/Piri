package com.mustafa.piri

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.mustafa.piri.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private enum class TabType {
        STATE,
        BANKS,
        GUIDES,
        FAVORITES
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var activeAdapter: InstitutionAdapter
    private var currentTab: TabType = TabType.STATE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupFloatingPillNavigation()
        setupSimpleModeToggle()
        setupSearchBar()
        setupDeveloperCard()

        switchTab(TabType.STATE, clearSearch = true)
    }

    override fun onResume() {
        super.onResume()
        val isSimple = UserPreferencesManager.isSimpleMode(this)
        applyLayoutMode(isSimple)
        refreshCurrentTabContent(scrollToTop = false)
    }

    private fun setupRecyclerView() {
        val initialSimpleMode = UserPreferencesManager.isSimpleMode(this)

        activeAdapter = InstitutionAdapter(
            allItems = InstitutionRepository.stateInstitutions,
            isSimpleMode = initialSimpleMode,
            onItemLongClick = { handleInstitutionLongClick(it) },
            onItemClick = { handleInstitutionClick(it) }
        )

        binding.rvInstitutions.adapter = activeAdapter
        applyLayoutMode(initialSimpleMode)
    }

    /**
     * Yüzen Hap (Floating Pill) 5 sekmeli alt navigasyon kurulumu:
     * Devlet, Bankalar, Rehber, Kasa (VaultActivity) ve Favoriler.
     */
    private fun setupFloatingPillNavigation() {
        binding.tabNavState.setOnClickListener {
            switchTab(TabType.STATE, clearSearch = true)
        }
        binding.tabNavBanks.setOnClickListener {
            switchTab(TabType.BANKS, clearSearch = true)
        }
        binding.tabNavGuides.setOnClickListener {
            switchTab(TabType.GUIDES, clearSearch = true)
        }
        binding.tabNavVault.setOnClickListener {
            // Güvenli Not & Şifre Kasası doğrudan biyometrik doğrulamayla açılır
            startActivity(Intent(this, VaultActivity::class.java))
        }
        binding.tabNavFavorites.setOnClickListener {
            switchTab(TabType.FAVORITES, clearSearch = true)
        }
    }

    private fun updateFloatingNavSelection() {
        val activeColor = ContextCompat.getColor(this, R.color.nav_tab_active_fg)
        val inactiveColor = ContextCompat.getColor(this, R.color.nav_tab_inactive_fg)
        val selectableAttr = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, selectableAttr, true)

        fun styleTab(
            container: LinearLayout,
            icon: ImageView,
            label: TextView,
            isSelected: Boolean
        ) {
            if (isSelected) {
                container.setBackgroundResource(R.drawable.bg_nav_tab_active)
                icon.imageTintList = ColorStateList.valueOf(activeColor)
                label.setTextColor(activeColor)
            } else {
                container.setBackgroundResource(selectableAttr.resourceId)
                icon.imageTintList = ColorStateList.valueOf(inactiveColor)
                label.setTextColor(inactiveColor)
            }
        }

        styleTab(binding.tabNavState, binding.ivNavState, binding.tvNavState, currentTab == TabType.STATE)
        styleTab(binding.tabNavBanks, binding.ivNavBanks, binding.tvNavBanks, currentTab == TabType.BANKS)
        styleTab(binding.tabNavGuides, binding.ivNavGuides, binding.tvNavGuides, currentTab == TabType.GUIDES)
        styleTab(
            binding.tabNavFavorites,
            binding.ivNavFavorites,
            binding.tvNavFavorites,
            currentTab == TabType.FAVORITES
        )
    }

    private fun switchTab(tab: TabType, clearSearch: Boolean) {
        currentTab = tab
        updateFloatingNavSelection()
        if (clearSearch && !binding.etSearchMain.text.isNullOrEmpty()) {
            binding.etSearchMain.setText("")
        }
        refreshCurrentTabContent(scrollToTop = true)
    }

    private fun getItemsForTab(tab: TabType): List<Institution> {
        return when (tab) {
            TabType.STATE -> InstitutionRepository.stateInstitutions
            TabType.BANKS -> InstitutionRepository.banks
            TabType.GUIDES -> InstitutionRepository.safetyGuides
            TabType.FAVORITES -> UserPreferencesManager.getTopFavoritesAndFrequent(
                context = this,
                allItems = InstitutionRepository.allItems,
                limit = 30
            )
        }
    }

    private fun refreshCurrentTabContent(scrollToTop: Boolean) {
        val isSimple = UserPreferencesManager.isSimpleMode(this)

        // 1. Özel Üst Başlık, Arama İpucu ve Güvenlik Bandını Aktif Sekmeye Göre Güncelle
        when (currentTab) {
            TabType.STATE -> {
                binding.tvToolbarTitleMain.text = "Devlet"
                binding.etSearchMain.hint = "Devlet kurumu ara (e-Devlet, MHRS, Tapu...)"
                binding.cardSafetyBanner.visibility = View.VISIBLE
                binding.ivBannerIcon.setImageResource(R.drawable.ic_shield_check)
                binding.tvSafetyBanner.text =
                    "Tüm bağlantılar devletin resmi adresleridir. Şifrenizi kimseyle paylaşmayın."
            }
            TabType.BANKS -> {
                binding.tvToolbarTitleMain.text = "Bankalar"
                binding.etSearchMain.hint = "Banka ara (Ziraat, İş Bankası, Kuveyt Türk...)"
                binding.cardSafetyBanner.visibility = View.VISIBLE
                binding.ivBannerIcon.setImageResource(R.drawable.ic_warning_alert)
                binding.tvSafetyBanner.text =
                    "Bankanız sizi arayıp SMS şifresi sormaz. Kimseye şifrenizi söylemeyin."
            }
            TabType.GUIDES -> {
                binding.tvToolbarTitleMain.text = "Rehber"
                binding.etSearchMain.hint = "Rehber ara (Numara sorgula, Şifre, Araç, Tapu...)"
                binding.cardSafetyBanner.visibility = View.GONE
            }
            TabType.FAVORITES -> {
                binding.tvToolbarTitleMain.text = "Favoriler"
                binding.etSearchMain.hint = "Favorilerimde ara..."
                binding.cardSafetyBanner.visibility = View.GONE
            }
        }

        // Rehberler sekmesinde başlıklar ve alt açıklamalar uzun olduğu için her zaman okunaklı
        // tek sütunlu kart görünümü kullanılır; diğer sekmelerde kullanıcının Büyük Mod tercihi uygulanır.
        val useSingleColumn = isSimple || currentTab == TabType.GUIDES
        val spanCount = if (useSingleColumn) 1 else 3
        val currentLayout = binding.rvInstitutions.layoutManager as? GridLayoutManager
        if (currentLayout == null || currentLayout.spanCount != spanCount) {
            binding.rvInstitutions.layoutManager = GridLayoutManager(this, spanCount)
        }
        activeAdapter.setSimpleMode(useSingleColumn)

        // 2. Aktif Sekmenin Verilerini Yükle ve Arama Sorgusunu Uygula
        val tabItems = getItemsForTab(currentTab)
        val query = binding.etSearchMain.text?.toString().orEmpty()
        activeAdapter.updateItems(tabItems)
        val matchCount = activeAdapter.filter(query)

        // 3. Liste Başlığını ve Boş Durum Mesajını Güncelle
        val baseSectionTitle = when (currentTab) {
            TabType.STATE -> "Resmi Devlet Kurumları (${tabItems.size})"
            TabType.BANKS -> "Türkiye'deki Resmi Bankalar (${tabItems.size})"
            TabType.GUIDES -> "Alım-Satım & Güvenlik Rehberleri (${tabItems.size})"
            TabType.FAVORITES -> "Favorilerim ve Sık Kullanılanlar (${tabItems.size})"
        }

        if (query.isBlank()) {
            binding.tvSectionHeader.text = baseSectionTitle
        } else {
            binding.tvSectionHeader.text = "Arama Sonuçları ($matchCount)"
        }

        if (matchCount == 0) {
            binding.cardEmptyStateMain.visibility = View.VISIBLE
            binding.tvEmptySearchMain.text = if (currentTab == TabType.FAVORITES && query.isBlank()) {
                "Henüz favori eklemediniz. Kurumların içindeki yıldız simgesine dokunarak buraya ekleyebilirsiniz."
            } else {
                "Aradığınız kriterde sonuç bulunamadı."
            }
        } else {
            binding.cardEmptyStateMain.visibility = View.GONE
        }

        if (scrollToTop) {
            binding.nestedScrollMain.scrollTo(0, 0)
        }
    }

    private fun handleInstitutionClick(institution: Institution) {
        if (institution.opensPhoneCheck) {
            startActivity(Intent(this, PhoneCheckActivity::class.java))
            return
        }
        val intent = Intent(this, DetailActivity::class.java).apply {
            putExtra(DetailActivity.EXTRA_INSTITUTION_ID, institution.id)
        }
        startActivity(intent)
    }

    private fun handleInstitutionLongClick(institution: Institution) {
        val added = UserPreferencesManager.toggleFavorite(this, institution.id)
        val message = if (added) {
            "★ ${institution.title} favorilere eklendi"
        } else {
            "${institution.title} favorilerden çıkarıldı"
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        refreshCurrentTabContent(scrollToTop = false)
    }

    private fun setupSimpleModeToggle() {
        binding.btnToggleSimpleModeMain.setOnClickListener {
            val enabled = UserPreferencesManager.toggleSimpleMode(this)
            applyLayoutMode(enabled)
            refreshCurrentTabContent(scrollToTop = false)
            val toastMsg = if (enabled) {
                "Büyük Mod (Sade Görünüm) açıldı"
            } else {
                "Normal Izgara Görünümü açıldı"
            }
            Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyLayoutMode(isSimpleMode: Boolean) {
        if (isSimpleMode) {
            binding.btnToggleSimpleModeMain.text = "Büyük Mod ✓"
            binding.btnToggleSimpleModeMain.setIconResource(R.drawable.ic_grid_view)
            binding.btnToggleSimpleModeMain.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_safe_green)
            )
        } else {
            binding.btnToggleSimpleModeMain.text = "Büyük Mod"
            binding.btnToggleSimpleModeMain.setIconResource(R.drawable.ic_text_size)
            binding.btnToggleSimpleModeMain.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_secondary_navy)
            )
        }
    }

    private fun setupSearchBar() {
        binding.etSearchMain.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString().orEmpty()
                binding.ivClearSearchMain.visibility =
                    if (query.isNotEmpty()) View.VISIBLE else View.GONE
                refreshCurrentTabContent(scrollToTop = false)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.ivClearSearchMain.setOnClickListener {
            binding.etSearchMain.setText("")
        }
    }

    private fun setupDeveloperCard() {
        binding.cardDeveloperInfo.setOnClickListener {
            try {
                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:kahramanmstf@gmail.com")
                    putExtra(Intent.EXTRA_SUBJECT, "Piri — Güvenli Rehber İletişim")
                }
                startActivity(emailIntent)
            } catch (_: ActivityNotFoundException) {
            }
        }
    }
}
