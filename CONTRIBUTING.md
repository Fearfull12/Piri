# Katkıda Bulunma Rehberi

**Piri — Güvenli Rehber** projesine katkıda bulunmak istediğiniz için teşekkürler! Bu uygulama özellikle dolandırıcılığa karşı kullanıcıları korumayı amaçladığından, tüm değişikliklerde **doğruluk, gizlilik ve erişilebilirlik** en yüksek önceliğe sahiptir.

---

## Temel Kurallar

1. **İnternet izni eklenmez:** Uygulama %100 çevrimdışı çekirdek mimarisiyle çalışır. `AndroidManifest.xml` dosyasına `INTERNET`, konum, rehber, SMS veya gereksiz izin ekleyen PR'lar kabul edilmez.
2. **Üçüncü taraf takipçi / reklam yok:** Analitik, reklam SDK'sı veya telemetri eklenemez.
3. **Resmi kaynak doğrulaması zorunludur:**
   - Kurum ve banka URL'leri yalnızca ilgili kurumun **resmi `https://` adresinden** alınmalıdır.
   - Uygulama paket adları (`appPackages`) Google Play'deki resmi yayıncı sayfasından doğrulanıp `AndroidManifest.xml` içindeki `<queries>` bloğuna da eklenmelidir.
   - `PhoneNumberAnalyzer.kt` içindeki çağrı merkezi numaraları yalnızca resmi kurum/banka iletişim sayfasından doğrulanmalıdır.
4. **Erişilebilirlik (Büyük Mod):** Yeni ekran ve kartlarda büyük yazı tipi, yüksek kontrast ve sade Türkçe metin kullanılmalıdır.
5. **Güvenli veri saklama:** Yeni hassas veriler düz `SharedPreferences` içinde tutulmamalı; `SecureVaultManager` (Android Keystore AES-256-GCM) kullanılmalı ve yedekleme kuralları (`backup_rules.xml`, `data_extraction_rules.xml`) korunmalıdır.

---

## Değişiklik Süreci

1. Depoyu fork'layın ve `main` dalından yeni bir dal oluşturun:
   ```bash
   git checkout -b fix/kisa-aciklama
   # veya
   git checkout -b feat/yeni-kurum-ekleme
   ```
2. Değişikliklerinizi yapın ve yerelde doğrulayın:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
3. Anlamlı ve kısa commit mesajları yazın (tercihen Conventional Commits):
   - `feat: ...` (yeni özellik, kurum/banka veya rehber ekleme)
   - `fix: ...` (hata, bağlantı veya numara düzeltme)
   - `docs: ...` (dokümantasyon güncellemesi)
   - `chore: ...` (bakım, bağımlılık, CI)
4. Fork'unuzu push'layın ve **Pull Request** açın. Açıklamada:
   - Neyi neden değiştirdiğinizi belirtin.
   - URL, paket adı veya numara eklediyseniz doğruladığınız resmi kaynağı ekleyin.
   - Arayüz değişikliği varsa ekran görüntüsü ekleyin.

## Hata veya İyileştirme Bildirimi

- Hata bildirimi için **Bug Report** şablonunu kullanın.
- Yeni kurum/banka/numara önerisi için **Kurum / Banka Önerisi** şablonunu kullanın.
- **Güvenlik açıkları için** herkese açık issue açmayın; [SECURITY.md](SECURITY.md) dosyasını takip edin.

## Davranış Kuralları

Bu depoda etkileşimde bulunan herkesin [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) kurallarına uyması beklenir.
