package com.mustafa.piri

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mustafa.piri.databinding.ActivityGuidesBinding
import com.mustafa.piri.databinding.ItemGuideCardBinding

class GuidesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuidesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGuidesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.guidesRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbarGuides.setNavigationOnClickListener {
            finish()
        }

        setupGuidesList()
        setupDeveloperCard()
    }

    private fun setupGuidesList() {
        val guides = InstitutionRepository.safetyGuides
        binding.rvGuides.layoutManager = LinearLayoutManager(this)
        binding.rvGuides.adapter = GuideCardAdapter(guides) { guide ->
            if (guide.opensPhoneCheck) {
                startActivity(Intent(this, PhoneCheckActivity::class.java))
            } else {
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra(DetailActivity.EXTRA_INSTITUTION_ID, guide.id)
                }
                startActivity(intent)
            }
        }
    }

    private fun setupDeveloperCard() {
        binding.cardDeveloperInfoGuides.setOnClickListener {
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

    private class GuideCardAdapter(
        private val items: List<Institution>,
        private val onClick: (Institution) -> Unit
    ) : RecyclerView.Adapter<GuideCardAdapter.GuideViewHolder>() {

        inner class GuideViewHolder(
            private val itemBinding: ItemGuideCardBinding
        ) : RecyclerView.ViewHolder(itemBinding.root) {

            fun bind(item: Institution) {
                val context = itemBinding.root.context
                val accentColor = ContextCompat.getColor(context, item.accentColorRes)

                itemBinding.tvGuideTitle.text = item.title
                itemBinding.tvGuideSubtitle.text = item.shortSubtitle
                itemBinding.viewGuideAccent.setBackgroundColor(accentColor)
                itemBinding.ivGuideIcon.setImageDrawable(
                    OfficialIconRenderer.getAppOrOfficialBrandIcon(context, item)
                )

                itemBinding.cardGuide.setOnClickListener {
                    onClick(item)
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideViewHolder {
            val binding = ItemGuideCardBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return GuideViewHolder(binding)
        }

        override fun onBindViewHolder(holder: GuideViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size
    }
}
