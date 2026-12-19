package com.mustafa.piri

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat

/**
 * Cihazda yüklü olan resmi uygulamanın gerçek ikonunu alır; uygulama cihazda yüklü değilse
 * kurumun veya bankanın resmi kurumsal renk ve amblemine sahip yüksek çözünürlüklü
 * Apple iOS Squircle uygulama simgesini üretir.
 */
object OfficialIconRenderer {

    private data class BrandSpec(
        val startColor: Int,
        val endColor: Int,
        val badgeText: String,
        val textColor: Int = Color.WHITE,
        val accentStripeColor: Int? = null
    )

    fun getAppOrOfficialBrandIcon(context: Context, item: Institution): Drawable {
        // 1. Önce cihazda resmi uygulama yüklüyse gerçek uygulama simgesini döndür
        val installedIcon = AppLaunchHelper.getInstalledAppIcon(context, item.appPackages)
        if (installedIcon != null) {
            return installedIcon
        }

        // 2. Yüklü değilse kurumun resmi kurumsal simgesini yüksek çözünürlüklü üret
        val spec = getBrandSpec(item)
        return createOfficialSquircleDrawable(context, spec, item)
    }

    private fun getBrandSpec(item: Institution): BrandSpec {
        return when (item.id) {
            // Bilgilendirme ve Güvenlik Rehberleri
            "guides_category" -> BrandSpec(0xFFD97706.toInt(), 0xFF1E3A8A.toInt(), "REHBER", Color.WHITE, 0xFFFDE68A.toInt())
            "guide_phone_check" -> BrandSpec(0xFFDC2626.toInt(), 0xFF991B1B.toInt(), "SORGULA", Color.WHITE, 0xFFFDE68A.toInt())
            "guide_password_autofill" -> BrandSpec(0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), "ŞİFRE", Color.WHITE, 0xFFFDE68A.toInt())
            "guide_car_buy_sell" -> BrandSpec(0xFFDC2626.toInt(), 0xFF1E3A8A.toInt(), "ARAÇ", Color.WHITE, 0xFFF59E0B.toInt())
            "guide_tapu_buy_sell" -> BrandSpec(0xFFEA580C.toInt(), 0xFF7C2D12.toInt(), "TAPU", Color.WHITE, 0xFFFDE68A.toInt())
            "guide_phone_bank_scams" -> BrandSpec(0xFFB91C1C.toInt(), 0xFF450A0A.toInt(), "112", Color.WHITE, 0xFFFCA5A5.toInt())
            "guide_rent_and_shopping" -> BrandSpec(0xFF15803D.toInt(), 0xFF064E3B.toInt(), "KİRA", Color.WHITE, 0xFF86EFAC.toInt())

            // Resmi Devlet Kurumları ve Çok Kullanılan Siteler
            "edevlet" -> BrandSpec(0xFFE11D48.toInt(), 0xFFB91C1C.toInt(), "e-D", Color.WHITE)
            "mhrs" -> BrandSpec(0xFF0D9488.toInt(), 0xFF115E59.toInt(), "MHRS", Color.WHITE, 0xFFEF4444.toInt())
            "enabiz" -> BrandSpec(0xFF0284C7.toInt(), 0xFF0369A1.toInt(), "e-N", Color.WHITE, 0xFFEF4444.toInt())
            "sgk" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), "SGK", Color.WHITE, 0xFFF59E0B.toInt())
            "webtapu" -> BrandSpec(0xFFEA580C.toInt(), 0xFF9A3412.toInt(), "TAPU", Color.WHITE, 0xFFFDE68A.toInt())
            "gib_vergi" -> BrandSpec(0xFF1E40AF.toInt(), 0xFF172554.toInt(), "GİB", Color.WHITE, 0xFFEF4444.toInt())
            "ptt_hgs" -> BrandSpec(0xFFF59E0B.toInt(), 0xFFD97706.toInt(), "HGS", 0xFF0F172A.toInt(), 0xFF1E3A8A.toInt())
            "noter_guvenli_odeme" -> BrandSpec(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), "TNB", Color.WHITE, 0xFFF59E0B.toInt())
            "sbm_tramer" -> BrandSpec(0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), "5664", Color.WHITE, 0xFFF59E0B.toInt())
            "tuvturk" -> BrandSpec(0xFFEA580C.toInt(), 0xFF1E3A8A.toInt(), "TÜV", Color.WHITE)
            "uyap_vatandas" -> BrandSpec(0xFF991B1B.toInt(), 0xFF450A0A.toInt(), "UYAP", Color.WHITE, 0xFFF59E0B.toInt())
            "toki" -> BrandSpec(0xFFEA580C.toInt(), 0xFFC2410C.toInt(), "TOKİ", Color.WHITE)
            "cimer" -> BrandSpec(0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), "CİMER", Color.WHITE)
            "iskur" -> BrandSpec(0xFF0284C7.toInt(), 0xFF0F766E.toInt(), "İŞKUR", Color.WHITE)
            "ptt_kargo" -> BrandSpec(0xFFFACC15.toInt(), 0xFFEAB308.toInt(), "PTT", 0xFF1E3A8A.toInt(), 0xFF1E3A8A.toInt())
            "sahibinden" -> BrandSpec(0xFFFACC15.toInt(), 0xFFEAB308.toInt(), "S", 0xFF0F172A.toInt(), 0xFF0F172A.toInt())
            "tcdd_bilet" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF991B1B.toInt(), "YHT", Color.WHITE)
            "thy_bilet" -> BrandSpec(0xFFDC2626.toInt(), 0xFF1E293B.toInt(), "THY", Color.WHITE)
            "operator_fatura" -> BrandSpec(0xFF0284C7.toInt(), 0xFF4338CA.toInt(), "GSM", Color.WHITE)
            "banks_category" -> BrandSpec(0xFF0F766E.toInt(), 0xFF115E59.toInt(), "₺", Color.WHITE, 0xFFF59E0B.toInt())

            // Resmi Bankalar (Kurumsal Renk ve Logoları)
            "bank_ziraat" -> BrandSpec(0xFFE11D48.toInt(), 0xFF991B1B.toInt(), "ZB", Color.WHITE)
            "bank_halkbank" -> BrandSpec(0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), "HB", Color.WHITE)
            "bank_vakifbank" -> BrandSpec(0xFFF59E0B.toInt(), 0xFFB45309.toInt(), "VB", 0xFF0F172A.toInt())
            "bank_isbank" -> BrandSpec(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), "İŞ", Color.WHITE)
            "bank_garanti" -> BrandSpec(0xFF16A34A.toInt(), 0xFF14532D.toInt(), "GB", Color.WHITE)
            "bank_akbank" -> BrandSpec(0xFFDC2626.toInt(), 0xFF991B1B.toInt(), "AK", Color.WHITE)
            "bank_yapikredi" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), "YK", Color.WHITE)
            "bank_qnb" -> BrandSpec(0xFF4338CA.toInt(), 0xFF1E1B4B.toInt(), "QNB", Color.WHITE, 0xFFE11D48.toInt())
            "bank_enpara" -> BrandSpec(0xFF9333EA.toInt(), 0xFF581C87.toInt(), "EN", Color.WHITE)
            "bank_denizbank" -> BrandSpec(0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), "DZ", Color.WHITE, 0xFFDC2626.toInt())
            "bank_teb" -> BrandSpec(0xFF059669.toInt(), 0xFF064E3B.toInt(), "TEB", Color.WHITE)
            "bank_ing" -> BrandSpec(0xFFF97316.toInt(), 0xFFC2410C.toInt(), "ING", Color.WHITE)
            "bank_hsbc" -> BrandSpec(0xFFDC2626.toInt(), 0xFF7F1D1D.toInt(), "HSBC", Color.WHITE)
            "bank_fibabanka" -> BrandSpec(0xFF16A34A.toInt(), 0xFF0284C7.toInt(), "FİBA", Color.WHITE)
            "bank_odeabank" -> BrandSpec(0xFF0D9488.toInt(), 0xFF134E4A.toInt(), "ODEA", Color.WHITE)
            "bank_sekerbank" -> BrandSpec(0xFF15803D.toInt(), 0xFF14532D.toInt(), "ŞB", Color.WHITE)
            "bank_anadolubank" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF172554.toInt(), "AB", Color.WHITE)
            "bank_alternatifbank" -> BrandSpec(0xFFBE123C.toInt(), 0xFF881337.toInt(), "AL", Color.WHITE)
            "bank_burgan" -> BrandSpec(0xFF0284C7.toInt(), 0xFF16A34A.toInt(), "ON", Color.WHITE)
            "bank_icbc" -> BrandSpec(0xFFDC2626.toInt(), 0xFF991B1B.toInt(), "ICBC", Color.WHITE)
            "bank_turkishbank" -> BrandSpec(0xFFB91C1C.toInt(), 0xFF7F1D1D.toInt(), "TB", Color.WHITE)
            "bank_citibank" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF1E3A8A.toInt(), "Citi", Color.WHITE, 0xFFDC2626.toInt())
            "bank_arap_turk" -> BrandSpec(0xFF047857.toInt(), 0xFF064E3B.toInt(), "A&T", Color.WHITE)
            "bank_ziraat_katilim" -> BrandSpec(0xFFDC2626.toInt(), 0xFF0F766E.toInt(), "ZK", Color.WHITE)
            "bank_vakif_katilim" -> BrandSpec(0xFFD97706.toInt(), 0xFF0284C7.toInt(), "VK", Color.WHITE)
            "bank_emlak_katilim" -> BrandSpec(0xFF0284C7.toInt(), 0xFF15803D.toInt(), "EK", Color.WHITE)
            "bank_kuveytturk" -> BrandSpec(0xFF047857.toInt(), 0xFF064E3B.toInt(), "KT", Color.WHITE, 0xFFF59E0B.toInt())
            "bank_turkiyefinans" -> BrandSpec(0xFF0D9488.toInt(), 0xFF115E59.toInt(), "TF", Color.WHITE)
            "bank_albaraka" -> BrandSpec(0xFFEA580C.toInt(), 0xFF991B1B.toInt(), "ALB", Color.WHITE)
            "bank_hayat_finans" -> BrandSpec(0xFF10B981.toInt(), 0xFF0369A1.toInt(), "HF", Color.WHITE)
            "bank_tombank" -> BrandSpec(0xFF7C3AED.toInt(), 0xFF4C1D95.toInt(), "TOM", Color.WHITE)
            "bank_colendi" -> BrandSpec(0xFF2563EB.toInt(), 0xFF1E1B4B.toInt(), "CLD", Color.WHITE)
            "bank_z_katilim_dijital" -> BrandSpec(0xFFE11D48.toInt(), 0xFF881337.toInt(), "ZD", Color.WHITE)
            "bank_ilbank" -> BrandSpec(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), "İL", Color.WHITE)
            "bank_eximbank" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF172554.toInt(), "EXM", Color.WHITE)
            "bank_kalkinma" -> BrandSpec(0xFF0369A1.toInt(), 0xFF1E3A8A.toInt(), "TKYB", Color.WHITE)
            "bank_tskb" -> BrandSpec(0xFF1E40AF.toInt(), 0xFF0F172A.toInt(), "TSKB", Color.WHITE)
            "bank_aktifbank" -> BrandSpec(0xFF0284C7.toInt(), 0xFF4338CA.toInt(), "NK", Color.WHITE)
            "bank_golden_global" -> BrandSpec(0xFFD97706.toInt(), 0xFF78350F.toInt(), "GG", Color.WHITE)
            "bank_q_yatirim" -> BrandSpec(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), "QY", Color.WHITE)
            "bank_nurol" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF172554.toInt(), "NB", Color.WHITE)
            "bank_gsd" -> BrandSpec(0xFF0F766E.toInt(), 0xFF134E4A.toInt(), "GSD", Color.WHITE)
            "bank_diler" -> BrandSpec(0xFF1E3A8A.toInt(), 0xFF172554.toInt(), "DB", Color.WHITE)
            "bank_pasha" -> BrandSpec(0xFF047857.toInt(), 0xFF064E3B.toInt(), "PSH", Color.WHITE)
            "bank_bankpozitif" -> BrandSpec(0xFFEA580C.toInt(), 0xFF9A3412.toInt(), "BP+", Color.WHITE)
            "bank_destekbank" -> BrandSpec(0xFF2563EB.toInt(), 0xFF1E3A8A.toInt(), "DST", Color.WHITE)
            "bank_misyon" -> BrandSpec(0xFF334155.toInt(), 0xFF0F172A.toInt(), "MSY", Color.WHITE)
            "bank_tera" -> BrandSpec(0xFF1D4ED8.toInt(), 0xFF1E1B4B.toInt(), "TERA", Color.WHITE)
            "bank_hediye_yatirim" -> BrandSpec(0xFF0284C7.toInt(), 0xFF1E3A8A.toInt(), "HDF", Color.WHITE)
            else -> {
                val initials = item.title.split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.take(1).uppercase() }
                BrandSpec(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), initials)
            }
        }
    }

    private fun createOfficialSquircleDrawable(
        context: Context,
        spec: BrandSpec,
        item: Institution
    ): Drawable {
        val sizePx = 192
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val rect = RectF(4f, 4f, sizePx - 4f, sizePx - 4f)
        val cornerRadius = 46f

        // Apple iOS Squircle Arka Plan Gradyanı
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                sizePx.toFloat(),
                sizePx.toFloat(),
                spec.startColor,
                spec.endColor,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, bgPaint)

        // Üst Cam Parlama Efekti (iOS Glossy Highlight)
        val glossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                sizePx * 0.55f,
                0x35FFFFFF,
                0x00FFFFFF,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, glossPaint)

        // Kurumsal Vurgu Halkası veya Şeridi
        spec.accentStripeColor?.let { stripeColor ->
            val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stripeColor
                style = Paint.Style.STROKE
                strokeWidth = 7f
            }
            val innerRect = RectF(14f, 14f, sizePx - 14f, sizePx - 14f)
            canvas.drawRoundRect(innerRect, 36f, 36f, accentPaint)
        }

        // Özel Sembol Çizimi (e-Devlet Ay-Yıldız, Numara Sorgula, Şifre Rehberi, Diğerleri Amblem)
        when (item.id) {
            "edevlet" -> drawCrescentAndStar(canvas)
            "guide_phone_check" -> drawCenteredVectorIcon(context, canvas, R.drawable.ic_phone_check)
            "guide_password_autofill" -> drawCenteredVectorIcon(context, canvas, R.drawable.ic_key_lock)
            else -> {
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = spec.textColor
                    typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    textSize = when (spec.badgeText.length) {
                        1 -> 86f
                        2 -> 72f
                        3 -> 54f
                        4 -> 42f
                        else -> 32f
                    }
                    setShadowLayer(6f, 0f, 3f, 0x40000000)
                }
                val fontMetrics = textPaint.fontMetrics
                val centerY = sizePx / 2f - (fontMetrics.ascent + fontMetrics.descent) / 2f
                canvas.drawText(spec.badgeText, sizePx / 2f, centerY, textPaint)
            }
        }

        return BitmapDrawable(context.resources, bitmap)
    }

    private fun drawCrescentAndStar(canvas: Canvas) {
        val sizePx = 192
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val redCutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFCE1836.toInt()
            style = Paint.Style.FILL
        }

        val cx = sizePx * 0.44f
        val cy = sizePx * 0.50f
        canvas.drawCircle(cx, cy, 44f, whitePaint)
        canvas.drawCircle(cx + 12f, cy, 35f, redCutPaint)

        // Yıldız
        val starPath = Path()
        val sx = sizePx * 0.69f
        val sy = sizePx * 0.50f
        val outerR = 17f
        val innerR = 7.2f
        for (i in 0 until 10) {
            val angle = Math.toRadians((i * 36.0) - 18.0)
            val r = if (i % 2 == 0) outerR else innerR
            val x = (sx + r * Math.cos(angle)).toFloat()
            val y = (sy + r * Math.sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        canvas.drawPath(starPath, whitePaint)
    }

    private fun drawCenteredVectorIcon(
        context: Context,
        canvas: Canvas,
        drawableRes: Int
    ) {
        val sizePx = 192
        val raw = ContextCompat.getDrawable(context, drawableRes) ?: return
        val drawable = DrawableCompat.wrap(raw.mutate())
        DrawableCompat.setTint(drawable, Color.WHITE)
        val iconSize = (sizePx * 0.50f).toInt()
        val left = (sizePx - iconSize) / 2
        val top = (sizePx - iconSize) / 2
        drawable.setBounds(left, top, left + iconSize, top + iconSize)
        drawable.draw(canvas)
    }
}
