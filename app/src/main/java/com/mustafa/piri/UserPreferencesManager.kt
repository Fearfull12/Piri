package com.mustafa.piri

import android.content.Context
import android.content.SharedPreferences

/**
 * Kullanıcının "Sade Mod (Büyük Görünüm)", "Elle Seçilen Favoriler" ve
 * "Otomatik Sık Kullanılanlar (Ziyaret Sayısı)" tercihlerini kalıcı olarak yönetir.
 */
object UserPreferencesManager {

    private const val PREFS_NAME = "PiriUserPrefs"
    private const val KEY_SIMPLE_MODE = "key_simple_mode"
    private const val KEY_FAVORITE_IDS = "key_favorite_ids"
    private const val PREFIX_VISIT_COUNT = "visit_count_"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isSimpleMode(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_SIMPLE_MODE, false)
    }

    fun setSimpleMode(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_SIMPLE_MODE, enabled).apply()
    }

    fun toggleSimpleMode(context: Context): Boolean {
        val next = !isSimpleMode(context)
        setSimpleMode(context, next)
        return next
    }

    fun getFavoriteIds(context: Context): Set<String> {
        return prefs(context).getStringSet(KEY_FAVORITE_IDS, emptySet())?.toSet() ?: emptySet()
    }

    fun isFavorite(context: Context, id: String): Boolean {
        return getFavoriteIds(context).contains(id)
    }

    /**
     * Kurumu favorilere ekler veya çıkarır.
     * @return Yeni durumda favori ise `true`, çıkarıldıysa `false`.
     */
    fun toggleFavorite(context: Context, id: String): Boolean {
        val current = getFavoriteIds(context).toMutableSet()
        val added = if (current.contains(id)) {
            current.remove(id)
            false
        } else {
            current.add(id)
            true
        }
        prefs(context).edit().putStringSet(KEY_FAVORITE_IDS, current).apply()
        return added
    }

    fun incrementVisitCount(context: Context, id: String) {
        if (id == InstitutionRepository.ID_BANKS_CATEGORY ||
            id == InstitutionRepository.ID_GUIDES_CATEGORY
        ) {
            return
        }
        val current = getVisitCount(context, id)
        prefs(context).edit().putInt(PREFIX_VISIT_COUNT + id, current + 1).apply()
    }

    fun getVisitCount(context: Context, id: String): Int {
        return prefs(context).getInt(PREFIX_VISIT_COUNT + id, 0)
    }

    /**
     * Önce kullanıcının elle yıldızladığı favori kurumları, ardından favori olmayanlar arasından
     * en çok ziyaret edilenleri (ziyaret sayısı > 0 olanları yüksekten düşüğe) birleştirip
     * tekilleştirerek döndürür.
     */
    fun getTopFavoritesAndFrequent(
        context: Context,
        allItems: List<Institution>,
        limit: Int = 6
    ): List<Institution> {
        val eligibleItems = allItems
            .filter { !it.isBankCategory && !it.isGuideCategory }
            .distinctBy { it.id }

        val favoriteIds = getFavoriteIds(context)
        val favoritesList = eligibleItems
            .filter { favoriteIds.contains(it.id) }
            .sortedByDescending { getVisitCount(context, it.id) }

        val frequentList = eligibleItems
            .filter { !favoriteIds.contains(it.id) && getVisitCount(context, it.id) > 0 }
            .sortedByDescending { getVisitCount(context, it.id) }

        return (favoritesList + frequentList).take(limit)
    }
}
