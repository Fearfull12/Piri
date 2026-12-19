package com.mustafa.piri

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mustafa.piri.databinding.ItemInstitutionBinding
import com.mustafa.piri.databinding.ItemInstitutionSimpleBinding
import java.util.Locale

class InstitutionAdapter(
    allItems: List<Institution>,
    private var isSimpleMode: Boolean = false,
    private val onItemLongClick: ((Institution) -> Unit)? = null,
    private val onItemClick: (Institution) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_GRID = 0
        private const val VIEW_TYPE_SIMPLE = 1
    }

    private val sourceItems: MutableList<Institution> = allItems.toMutableList()
    private val visibleItems: MutableList<Institution> = allItems.toMutableList()
    private var currentQuery: String = ""

    fun setSimpleMode(simpleMode: Boolean) {
        if (this.isSimpleMode != simpleMode) {
            this.isSimpleMode = simpleMode
            notifyDataSetChanged()
        }
    }

    fun updateItems(newItems: List<Institution>) {
        sourceItems.clear()
        sourceItems.addAll(newItems)
        filter(currentQuery)
    }

    fun refreshBadges() {
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (isSimpleMode) VIEW_TYPE_SIMPLE else VIEW_TYPE_GRID
    }

    inner class GridViewHolder(
        private val binding: ItemInstitutionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Institution) {
            val context = binding.root.context
            val accentColor = ContextCompat.getColor(context, item.accentColorRes)

            binding.tvTitle.text = item.title
            binding.viewAccentStripe.setBackgroundColor(accentColor)

            val appIcon = OfficialIconRenderer.getAppOrOfficialBrandIcon(context, item)
            binding.ivIcon.clearColorFilter()
            binding.ivIcon.setImageDrawable(appIcon)

            val installedPkg = AppLaunchHelper.findInstalledPackage(context, item.appPackages)
            binding.viewInstalledDot.visibility =
                if (installedPkg != null) View.VISIBLE else View.GONE

            val isFav = UserPreferencesManager.isFavorite(context, item.id)
            binding.ivFavoriteStarBadge.visibility =
                if (isFav) View.VISIBLE else View.GONE

            binding.cardInstitution.setOnClickListener {
                onItemClick(item)
            }
            binding.cardInstitution.setOnLongClickListener {
                if (onItemLongClick != null && !item.isBankCategory && !item.isGuideCategory) {
                    onItemLongClick.invoke(item)
                    true
                } else {
                    false
                }
            }
        }
    }

    inner class SimpleViewHolder(
        private val binding: ItemInstitutionSimpleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Institution) {
            val context = binding.root.context
            val accentColor = ContextCompat.getColor(context, item.accentColorRes)

            binding.tvTitleSimple.text = item.title
            binding.tvSubtitleSimple.text = item.shortSubtitle
            binding.viewAccentStripeSimple.setBackgroundColor(accentColor)

            val appIcon = OfficialIconRenderer.getAppOrOfficialBrandIcon(context, item)
            binding.ivIconSimple.clearColorFilter()
            binding.ivIconSimple.setImageDrawable(appIcon)

            val installedPkg = AppLaunchHelper.findInstalledPackage(context, item.appPackages)
            binding.viewInstalledDotSimple.visibility =
                if (installedPkg != null) View.VISIBLE else View.GONE

            val isFav = UserPreferencesManager.isFavorite(context, item.id)
            binding.ivFavoriteStarSimple.visibility =
                if (isFav) View.VISIBLE else View.GONE

            binding.cardInstitutionSimple.setOnClickListener {
                onItemClick(item)
            }
            binding.cardInstitutionSimple.setOnLongClickListener {
                if (onItemLongClick != null && !item.isBankCategory && !item.isGuideCategory) {
                    onItemLongClick.invoke(item)
                    true
                } else {
                    false
                }
            }
        }
    }

    fun filter(query: String): Int {
        currentQuery = query
        val trimmed = query.trim()
        visibleItems.clear()
        if (trimmed.isEmpty()) {
            visibleItems.addAll(sourceItems)
        } else {
            val trLocale = Locale("tr", "TR")
            val normalizedQuery = trimmed.lowercase(trLocale)
            visibleItems.addAll(
                sourceItems.filter { item ->
                    item.title.lowercase(trLocale).contains(normalizedQuery) ||
                        item.shortSubtitle.lowercase(trLocale).contains(normalizedQuery) ||
                        item.description.lowercase(trLocale).contains(normalizedQuery)
                }
            )
        }
        notifyDataSetChanged()
        return visibleItems.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_SIMPLE) {
            val binding = ItemInstitutionSimpleBinding.inflate(inflater, parent, false)
            SimpleViewHolder(binding)
        } else {
            val binding = ItemInstitutionBinding.inflate(inflater, parent, false)
            GridViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = visibleItems[position]
        when (holder) {
            is GridViewHolder -> holder.bind(item)
            is SimpleViewHolder -> holder.bind(item)
        }
    }

    override fun getItemCount(): Int = visibleItems.size
}
