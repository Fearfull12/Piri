# Güvenlik Politikası

Piri, kullanıcıları dolandırıcılıktan korumaya ve kişisel verileri cihaz içinde güvenle saklamaya odaklanır. Güvenlik sorunlarını sorumlu bir şekilde bildirmeniz bizim için çok önemlidir.

## Güvenlik Açığı Bildirimi

**Lütfen güvenlik açıkları için herkese açık Issue veya Pull Request açmayın.**

Bunun yerine aşağıdaki kanallardan birini kullanabilirsiniz:

1. **GitHub Private Vulnerability Reporting (Önerilen):** Deponun **Security → Advisories → Report a vulnerability** sekmesinden özel bildirim oluşturun.
2. **E-posta:** `kahramanmstf@gmail.com` adresine konu satırında `[Piri Güvenlik]` ifadesiyle detayları gönderin.

Bildiriminizde mümkünse şunlara yer verin:
- Sorunun kısa özeti ve olası etkisi
- Tekrar üretme adımları veya ilgili dosya/sınıf adı
- Android sürümü ve cihaz bilgisi (varsa)
- Varsa önerdiğiniz çözüm

## Kapsam

Aşağıdaki konular doğrudan güvenlik önceliği kapsamındadır:

- `Institution.kt` içinde sahte, ele geçirilmiş veya yanlış resmi URL / paket adı
- `PhoneNumberAnalyzer.kt` içinde hatalı veya sahte çağrı merkezi numarası
- `SecureVaultManager.kt` veya `VaultActivity.kt` içindeki şifreleme, biyometrik doğrulama, ekran koruması (`FLAG_SECURE`) veya yedekleme zafiyetleri
- `AndroidManifest.xml` üzerinden yetkisiz component erişimi veya gereksiz izinler

## Yanıt Süreci

Bildirimler genellikle **3–5 iş günü** içinde incelenir, doğrulanır ve düzeltme yayınlanana kadar gizli tutulur.

## Desteklenen Sürümler

| Sürüm | Durum |
| --- | --- |
| `main` (en güncel) | Destekleniyor |
| Eski commit / sürümler | Desteklenmiyor |
