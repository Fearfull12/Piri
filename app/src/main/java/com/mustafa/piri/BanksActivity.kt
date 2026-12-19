package com.mustafa.piri

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.mustafa.piri.databinding.ActivityBanksBinding

class BanksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBanksBinding
    private lateinit var adapter: InstitutionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBanksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.banksRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBackBanks.setOnClickListener {
            finish()
        }

        setupBanksList()
        setupSimpleModeToggle()
        setupSearchBar()
        setupDeveloperCard()
    }

    override fun onResume() {
        super.onResume()
        val isSimple = UserPreferencesManager.isSimpleMode(this)
        applyLayoutMode(isSimple)
        adapter.refreshBadges()
    }

    private fun setupBanksList() {
        val initialSimpleMode = UserPreferencesManager.isSimpleMode(this)

        adapter = InstitutionAdapter(
            allItems = InstitutionRepository.banks,
            isSimpleMode = initialSimpleMode,
            onItemLongClick = { bank ->
                val added = UserPreferencesManager.toggleFavorite(this, bank.id)
                val msg = if (added) {
                    "★ ${bank.title} favorilere eklendi"
                } else {
                    "${bank.title} favorilerden çıkarıldı"
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                adapter.refreshBadges()
            },
            onItemClick = { bank ->
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra(DetailActivity.EXTRA_INSTITUTION_ID, bank.id)
                }
                startActivity(intent)
            }
        )

        binding.rvBanks.adapter = adapter
        applyLayoutMode(initialSimpleMode)
    }

    private fun setupSimpleModeToggle() {
        binding.btnToggleSimpleModeBanks.setOnClickListener {
            val enabled = UserPreferencesManager.toggleSimpleMode(this)
            applyLayoutMode(enabled)
            val toastMsg = if (enabled) {
                "Sade Mod (Büyük Görünüm) açıldı"
            } else {
                "Normal Izgara Görünümü açıldı"
            }
            Toast.makeText(this, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyLayoutMode(isSimpleMode: Boolean) {
        val spanCount = if (isSimpleMode) 1 else 3
        val currentLayout = binding.rvBanks.layoutManager as? GridLayoutManager
        if (currentLayout == null || currentLayout.spanCount != spanCount) {
            binding.rvBanks.layoutManager = GridLayoutManager(this, spanCount)
        }

        adapter.setSimpleMode(isSimpleMode)

        if (isSimpleMode) {
            binding.btnToggleSimpleModeBanks.text = "Izgara Mod"
            binding.btnToggleSimpleModeBanks.setIconResource(R.drawable.ic_grid_view)
            binding.btnToggleSimpleModeBanks.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_safe_green)
            )
        } else {
            binding.btnToggleSimpleModeBanks.text = "Sade Mod"
            binding.btnToggleSimpleModeBanks.setIconResource(R.drawable.ic_text_size)
            binding.btnToggleSimpleModeBanks.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.btn_secondary_navy)
            )
        }
    }

    private fun setupSearchBar() {
        binding.etSearchBanks.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString().orEmpty()
                binding.ivClearSearchBanks.visibility =
                    if (query.isNotEmpty()) View.VISIBLE else View.GONE

                val matchCount = adapter.filter(query)
                binding.tvEmptySearchBanks.visibility =
                    if (matchCount == 0) View.VISIBLE else View.GONE
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.ivClearSearchBanks.setOnClickListener {
            binding.etSearchBanks.setText("")
        }
    }

    private fun setupDeveloperCard() {
        binding.cardDeveloperInfoBanks.setOnClickListener {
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
