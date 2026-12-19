# Piri — Güvenli Rehber

[![Android CI](https://github.com/Fearfull12/Piri/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Fearfull12/Piri/actions/workflows/android-ci.yml)
[![Lisans: MIT](https://img.shields.io/badge/Lisans-MIT-green.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Android%20Views-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)

**Piri**, Türkiye'deki vatandaşların — özellikle ileri yaş kullanıcıların — arama motorlarındaki sahte reklamlara, SMS/WhatsApp oltalama (phishing) linklerine ve telefon dolandırıcılığına düşmeden **resmi devlet kurumlarına**, **resmi bankalara**, **güvenlik rehberlerine** ve **çevrimdışı şifreli kasaya** tek noktadan güvenle ulaşabilmesini sağlayan, **%100 çevrimdışı çalışan** bir Android uygulamasıdır.

> **Önemli Gizlilik İlkesi:** Uygulamanın `AndroidManifest.xml` dosyasında **`INTERNET` izni yoktur.** Hiçbir veri toplanmaz, reklam gösterilmez, analitik/takipçi içermez. Tüm yönlendirmeler yalnızca kullanıcının varsayılan tarayıcısı veya cihazında yüklü resmi uygulama üzerinden yapılır.

---

## Özellikler

- **19 Resmi Devlet Kurumu ve Sık Kullanılan Hizmet (`Devlet` sekmesi)**
  - e-Devlet Kapısı, MHRS, e-Nabız, SGK, Web Tapu & Parsel Sorgu, GİB Dijital Vergi Dairesi, PTT & HGS, Noter & Güvenli Ödeme, SBM/Tramer, TÜVTÜRK, UYAP Vatandaş, TOKİ, CİMER, İŞKUR, PTT Kargo, Sahibinden.com, TCDD e-Bilet, THY ve operatör fatura/borç sorgulama.
  - Cihazda ilgili resmi uygulama yüklüyse doğrudan uygulamayı ve gerçek ikonunu kullanır; yüklü değilse kurumsal renkli özel simge gösterir ve resmi web adresine yönlendirir.
- **49 Resmi Banka (`Bankalar` sekmesi)**
  - Kamu mevduat, özel/yabancı sermayeli mevduat, katılım, dijital ve kalkınma/yatırım bankaları tek listede.
  - Her kartta bankaya özel güvenlik uyarısı ve adım adım kullanım rehberi.
- **6 Dolandırıcılık & Alım-Satım Güvenlik Rehberi (`Rehber` sekmesi)**
  - Şüpheli Numara Sorgula
  - Şifre Unutmama ve Otomatik Doldurma Ayar Kısayolu (`AutofillSettingsHelper`)
  - Araç Alırken & Satarken Dikkat Edilecekler (Sazan Sarmalı, Kapora, Noter Güvenli Ödeme)
  - Tapu Devri (Ev / Arsa Alım-Satım) Rehberi (Web Tapu, Tapu Takas, İşlem Yapılmaz Beyanı)
  - Telefon, SMS ve Banka Dolandırıcılığı Rehberi
  - Ev Kiralama ve İnternet Alışverişi Rehberi
- **Çevrimdışı Şüpheli Numara Analizi (`PhoneCheckActivity`)**
  - **35** kayıtlı resmi devlet ve banka çağrı merkezi numarasını internet olmadan anında kontrol eder (`PhoneNumberAnalyzer`).
  - Yurtdışı kaynaklı numaraları (`+90` / `0090` dışı) yüksek risk olarak işaretler.
  - Bilinmeyen numaralar için tek dokunuşla tarayıcıda Google dolandırıcılık ve Şikayetvar araması başlatır.
- **Biyometrik Korumalı Güvenli Kasa (`VaultActivity` & `SecureVaultManager`)**
  - Veriler yalnızca cihaz içinde **Android Keystore (AES-256-GCM)** ile şifrelenmiş olarak saklanır.
  - `BiometricPrompt` (parmak izi / yüz tanıma / cihaz kilidi) ile açılır.
  - `FLAG_SECURE` ile ekran görüntüsü ve ekran kaydı engellenir.
  - Android 13+ (API 33+) üzerinde kopyalanan gizli metinler `ClipDescription.EXTRA_IS_SENSITIVE` ile işaretlenir.
  - `piri_secure_vault_prefs.xml` dosyası bulut yedekleme ve cihaz aktarımından hariç tutulmuştur (`backup_rules.xml`, `data_extraction_rules.xml`).
- **Türkçe Sesli Okuma (`TurkishMaleVoiceHelper`)**
  - Detay ve numara kontrol sonuçlarını cihazdaki TTS motoru üzerinden doğal cümle duraklamalarıyla sesli okur.
- **Büyük Mod (Sade Görünüm) & Favoriler**
  - İleri yaş ve erişilebilirlik odaklı tek sütunlu büyük kart ve büyük yazı tipi desteği.
  - Elle yıldızlanan favoriler ve sık ziyaret edilen hizmetler (`UserPreferencesManager`).

---

## Teknik Altyapı

| Bileşen | Değer |
| --- | --- |
| Dil | Kotlin |
| Arayüz | Android Views, ViewBinding, Material 3, Edge-to-Edge |
| `applicationId` / `namespace` | `com.mustafa.piri` |
| `minSdk` / `targetSdk` / `compileSdk` | `26` (Android 8.0) / `37` / `37` |
| AGP / Gradle | `9.5.2` / `9.6.0` |
| Java Uyumluluğu | `11` (Gradle Daemon Toolchain: `25`) |
| Şifreleme & Doğrulama | Android Keystore (`AES/GCM/NoPadding`, 256-bit), `androidx.biometric:1.1.0` |

### Proje Yapısı

```text
app/src/main/java/com/mustafa/piri/
├── MainActivity.kt              # Ana ekran ve yüzen alt menü (Devlet, Bankalar, Rehber, Kasa, Favoriler)
├── DetailActivity.kt            # Kurum/banka/rehber detayları, adım adım anlatım ve TTS
├── PhoneCheckActivity.kt        # Çevrimdışı şüpheli numara sorgulama ekranı
├── PhoneNumberAnalyzer.kt       # Numara temizleme, resmi rehber (35 hat) ve risk analizi
├── VaultActivity.kt             # Biyometrik korumalı, FLAG_SECURE destekli kasa ekranı
├── SecureVaultManager.kt        # Android Keystore (AES-256-GCM) şifreli veri yöneticisi
├── Institution.kt               # Veri modeli ve 74 kayıtlık kurum/banka/rehber deposu
├── InstitutionAdapter.kt        # Izgara ve Büyük Mod (Sade Görünüm) RecyclerView adaptörü
├── OfficialIconRenderer.kt      # Yüklü uygulama simgesi veya özel Squircle ikon çizici
├── AppLaunchHelper.kt           # Güvenli uygulama başlatma ve ikon alma yardımcısı
├── AutofillSettingsHelper.kt    # Otomatik doldurma / şifre yöneticisi ayar yönlendiricisi
├── TurkishMaleVoiceHelper.kt    # Türkçe TTS ses seçimi ve doğal okuma yardımcısı
├── UserPreferencesManager.kt    # Büyük Mod, favoriler ve ziyaret sayacı tercihleri
├── BanksActivity.kt             # Bağımsız banka listesi ekranı (eski akış)
└── GuidesActivity.kt            # Bağımsız rehber listesi ekranı (eski akış)
```

---

## Kurulum ve Derleme

### Gereksinimler

- Android Studio (AGP `9.5.2` uyumlu güncel sürüm)
- Android SDK Platform `37`
- JDK `25` (veya `foojay-resolver-convention` üzerinden Gradle'ın otomatik indirmesi)

### Komut Satırı ile Derleme

```bash
git clone https://github.com/Fearfull12/Piri.git
cd Piri

# Debug APK derleme
./gradlew assembleDebug

# Birim testlerini çalıştırma
./gradlew testDebugUnitTest

# Windows PowerShell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

---

## Katkıda Bulunma

Yeni bir resmi kurum/banka bağlantısı eklemek, hatalı bir telefon numarasını güncellemek veya bir hata düzeltmek isterseniz lütfen önce [CONTRIBUTING.md](CONTRIBUTING.md) dosyasını okuyun.

> **Doğruluk Kuralı:** Kurum web adresleri (`*.gov.tr`, resmi banka alan adları), Android paket adları ve resmi çağrı merkezi numaraları yalnızca **birincil resmi kaynaklardan** doğrulanarak eklenir.

---

## Güvenlik ve Sorumluluk Reddi

- Güvenlik açığı bildirmek için lütfen herkese açık issue açmak yerine [SECURITY.md](SECURITY.md) dosyasındaki yolu izleyin.
- Piri, hiçbir resmi devlet kurumunun veya bankanın resmi uygulaması değildir; kullanıcıları doğru resmi adres ve uygulamalara yönlendiren bağımsız bir rehber uygulamasıdır.
- Uygulama içindeki bağlantılar ve telefon numaraları zamanla değişebilir. Herhangi bir finansal işlem öncesinde adresi/numarayı kontrol ediniz ve **hiç kimseyle SMS onay kodunuzu veya şifrenizi paylaşmayınız.**

---

## Lisans

Bu proje [MIT Lisansı](LICENSE) altında lisanslanmıştır.

**Geliştirici:** Mustafa Kahraman — `kahramanmstf@gmail.com`
