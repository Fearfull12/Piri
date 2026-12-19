package com.mustafa.piri

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mustafa.piri.databinding.ActivityVaultBinding
import com.mustafa.piri.databinding.DialogAddVaultEntryBinding
import com.mustafa.piri.databinding.ItemVaultEntryBinding

class VaultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVaultBinding
    private lateinit var vaultAdapter: VaultAdapter
    private var isUnlocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ekran görüntüsü ve ekran kaydını bu güvenli ekranda tamamen engelle
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        enableEdgeToEdge()
        binding = ActivityVaultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.vaultRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBackVault.setOnClickListener {
            finish()
        }

        binding.btnUnlockVault.setOnClickListener {
            authenticateUser()
        }

        binding.btnAddVaultEntry.setOnClickListener {
            showAddEntryDialog()
        }

        setupVaultList()
        authenticateUser()
    }

    override fun onResume() {
        super.onResume()
        applySimpleModeTypography()
        if (isUnlocked) {
            refreshVaultEntries()
        }
    }

    private fun applySimpleModeTypography() {
        val isSimple = UserPreferencesManager.isSimpleMode(this)
        binding.tvVaultHeaderTitle.textSize = if (isSimple) 24f else 22f
        binding.tvVaultTrustNote.textSize = if (isSimple) 17f else 15f
        binding.btnAddVaultEntry.textSize = if (isSimple) 20f else 18f
        vaultAdapter.setSimpleMode(isSimple)
    }

    private fun setupVaultList() {
        vaultAdapter = VaultAdapter(
            isSimpleMode = UserPreferencesManager.isSimpleMode(this),
            onCopy = { entry -> copySecretToClipboard(entry) },
            onDelete = { entry -> confirmDeleteEntry(entry) }
        )
        binding.rvVaultEntries.layoutManager = LinearLayoutManager(this)
        binding.rvVaultEntries.adapter = vaultAdapter
    }

    private fun authenticateUser() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                showBiometricPrompt(authenticators)
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE,
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED,
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED,
            BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> {
                showNoScreenLockNoticeDialog()
            }
        }
    }

    private fun showBiometricPrompt(authenticators: Int) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    unlockVault()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    binding.tvVaultLockMessage.text =
                        "Doğrulama tamamlanmadı. Kasanızı açmak için aşağıdaki butona dokunabilirsiniz."
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(
                        this@VaultActivity,
                        "Parmak izi veya kilit doğrulanamadı, tekrar deneyin.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Piri Güvenli Kasa")
            .setSubtitle("Şifre ve notlarınızı görmek için Parmak İzi, Yüz Tanıma veya PIN girin")
            .setAllowedAuthenticators(authenticators)
            .build()

        prompt.authenticate(promptInfo)
    }

    private fun showNoScreenLockNoticeDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Ekran Kilidi Bulunamadı")
            .setMessage(
                "Telefonunuzda ekran kilidi (PIN, Desen veya Parmak İzi) ayarlı değil. " +
                    "Kasanızı daha güvenli korumak için telefon ayarlarından kilit eklemeniz önerilir."
            )
            .setPositiveButton("Yine de Devam Et") { _, _ ->
                unlockVault()
            }
            .setNeutralButton("Kilit Ayarlarına Git") { _, _ ->
                try {
                    startActivity(
                        Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                } catch (_: Exception) {
                    Toast.makeText(this, "Güvenlik ayarları açılamadı.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Geri Dön") { _, _ ->
                finish()
            }
            .show()
    }

    private fun unlockVault() {
        isUnlocked = true
        binding.layoutVaultLocked.visibility = View.GONE
        binding.layoutVaultUnlocked.visibility = View.VISIBLE
        refreshVaultEntries()
    }

    private fun refreshVaultEntries() {
        val entries = SecureVaultManager.getAllEntries(this)
        vaultAdapter.submitList(entries)
        binding.cardVaultEmpty.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showAddEntryDialog() {
        val dialogBinding = DialogAddVaultEntryBinding.inflate(layoutInflater)

        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Kaydet", null)
            .setNegativeButton("İptal", null)
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                val title = dialogBinding.etVaultTitle.text?.toString().orEmpty().trim()
                val username = dialogBinding.etVaultUsername.text?.toString().orEmpty().trim()
                val secret = dialogBinding.etVaultSecret.text?.toString().orEmpty().trim()

                if (title.isEmpty()) {
                    dialogBinding.etVaultTitle.error = "Lütfen bir başlık yazın (örn. e-Devlet)"
                    return@setOnClickListener
                }
                if (secret.isEmpty()) {
                    dialogBinding.etVaultSecret.error = "Lütfen şifre veya notunuzu yazın"
                    return@setOnClickListener
                }

                SecureVaultManager.addEntry(this, title, username, secret)
                refreshVaultEntries()
                Toast.makeText(this, "✓ \"$title\" kasaya şifreli kaydedildi", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun copySecretToClipboard(entry: VaultEntry) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val clip = ClipData.newPlainText(entry.title, entry.secret)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "✓ ${entry.title} panoya kopyalandı", Toast.LENGTH_SHORT).show()
    }

    private fun confirmDeleteEntry(entry: VaultEntry) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Kaydı Sil")
            .setMessage("\"${entry.title}\" kaydını güvenli kasadan kalıcı olarak silmek istiyor musunuz?")
            .setPositiveButton("Evet, Sil") { _, _ ->
                SecureVaultManager.deleteEntry(this, entry.id)
                refreshVaultEntries()
                Toast.makeText(this, "\"${entry.title}\" silindi", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private class VaultAdapter(
        private var isSimpleMode: Boolean,
        private val onCopy: (VaultEntry) -> Unit,
        private val onDelete: (VaultEntry) -> Unit
    ) : RecyclerView.Adapter<VaultAdapter.VaultViewHolder>() {

        private val items = mutableListOf<VaultEntry>()
        private val revealedIds = mutableSetOf<String>()

        fun submitList(newItems: List<VaultEntry>) {
            items.clear()
            items.addAll(newItems)
            revealedIds.retainAll(newItems.map { it.id }.toSet())
            notifyDataSetChanged()
        }

        fun setSimpleMode(simple: Boolean) {
            if (isSimpleMode != simple) {
                isSimpleMode = simple
                notifyDataSetChanged()
            }
        }

        inner class VaultViewHolder(
            private val itemBinding: ItemVaultEntryBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(entry: VaultEntry) {
                val isRevealed = revealedIds.contains(entry.id)

                itemBinding.tvVaultItemTitle.text = entry.title
                itemBinding.tvVaultItemTitle.textSize = if (isSimpleMode) 22f else 20f

                if (entry.username.isNotBlank()) {
                    itemBinding.tvVaultItemUsername.visibility = View.VISIBLE
                    itemBinding.tvVaultItemUsername.text = "Kullanıcı / T.C.: ${entry.username}"
                    itemBinding.tvVaultItemUsername.textSize = if (isSimpleMode) 17f else 15.5f
                } else {
                    itemBinding.tvVaultItemUsername.visibility = View.GONE
                }

                if (isRevealed) {
                    itemBinding.tvVaultItemSecret.text = entry.secret
                    itemBinding.tvVaultItemSecret.letterSpacing = 0.02f
                    itemBinding.tvVaultItemSecret.textSize = if (isSimpleMode) 20f else 18f
                    itemBinding.btnVaultToggleReveal.text = "Gizle"
                    itemBinding.btnVaultToggleReveal.setIconResource(R.drawable.ic_visibility_off)
                } else {
                    itemBinding.tvVaultItemSecret.text = "••••••••"
                    itemBinding.tvVaultItemSecret.letterSpacing = 0.14f
                    itemBinding.tvVaultItemSecret.textSize = if (isSimpleMode) 22f else 20f
                    itemBinding.btnVaultToggleReveal.text = "Göster"
                    itemBinding.btnVaultToggleReveal.setIconResource(R.drawable.ic_visibility)
                }

                itemBinding.btnVaultToggleReveal.setOnClickListener {
                    if (revealedIds.contains(entry.id)) {
                        revealedIds.remove(entry.id)
                    } else {
                        revealedIds.add(entry.id)
                    }
                    val pos = bindingAdapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        notifyItemChanged(pos)
                    }
                }

                itemBinding.btnVaultCopy.setOnClickListener {
                    onCopy(entry)
                }

                itemBinding.btnVaultDelete.setOnClickListener {
                    onDelete(entry)
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VaultViewHolder {
            val binding = ItemVaultEntryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return VaultViewHolder(binding)
        }

        override fun onBindViewHolder(holder: VaultViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size
    }
}
