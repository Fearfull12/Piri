package com.mustafa.piri

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class Institution(
    val id: String,
    val title: String,
    val shortSubtitle: String,
    val description: String,
    val steps: List<String>,
    val fraudWarning: String,
    val primaryUrl: String,
    val primaryButtonText: String = "Resmi Siteye Güvenle Git",
    val appPackages: List<String> = emptyList(),
    val openAppButtonText: String = "Resmi Uygulamayı Güvenle Aç",
    val secondaryUrl: String? = null,
    val secondaryButtonText: String? = null,
    @param:ColorRes val accentColorRes: Int,
    @param:DrawableRes val iconRes: Int,
    val isBankCategory: Boolean = false,
    val isGuideCategory: Boolean = false,
    val opensAutofillSettings: Boolean = false,
    val opensPhoneCheck: Boolean = false
)

object InstitutionRepository {

    const val ID_BANKS_CATEGORY = "banks_category"
    const val ID_GUIDES_CATEGORY = "guides_category"
    const val ID_PHONE_CHECK = "guide_phone_check"

    /**
     * 1. SEKME (DEVLET): Resmi Devlet Kurumları ve Çok Kullanılan Kamu / Ulaşım Hizmetleri
     */
    val stateInstitutions: List<Institution> = listOf(
        Institution(
            id = "edevlet",
            title = "e-Devlet Kapısı",
            shortSubtitle = "Tüm resmi devlet işlemleri (turkiye.gov.tr)",
            description = "Türkiye Cumhuriyeti devlet kurumlarının sunduğu tüm resmi sorgulama, belge alma ve başvuru işlemlerini tek noktadan güvenle yapmanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna veya üstteki uygulama simgesine dokunun.",
                "Açılan resmi ekranda 'Giriş Yap' düğmesine dokunun.",
                "T.C. Kimlik Numaranızı ve e-Devlet şifrenizi yazarak giriş yapın.",
                "Arama kutusuna yapmak istediğiniz işlemi (örneğin: İkametgah, Tapu, Adli Sicil) yazın."
            ),
            fraudWarning = "e-Devlet adresi sadece turkiye.gov.tr ile biter. SMS ile gelen 'yardım kazandınız' veya 'borcunuz var' linklerine asla tıklamayın.",
            primaryUrl = "https://www.turkiye.gov.tr",
            appPackages = listOf("tr.gov.turkiye.edevlet.kapisi"),
            openAppButtonText = "e-Devlet Uygulamasını Güvenle Aç",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_edevlet
        ),
        Institution(
            id = "mhrs",
            title = "Hastane Randevusu (MHRS)",
            shortSubtitle = "Devlet hastanelerinden doktor randevusu (mhrs.gov.tr)",
            description = "Sağlık Bakanlığı'na bağlı devlet hastaneleri, şehir hastaneleri ve aile hekimlerinden ücretsiz muayene randevusu almanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna veya uygulama simgesine dokunun.",
                "'Randevu Al' butonuna dokunun ve e-Devlet şifrenizle giriş yapın.",
                "Hastane veya Aile Hekimi randevu seçeneğinden birini seçin.",
                "İl, ilçe, poliklinik (bölüm) ve doktor seçerek randevunuzu onaylayın."
            ),
            fraudWarning = "Hastane randevusu tamamen ücretsizdir. Randevu için kredi kartı bilgisi veya ücret isteyen siteler sahtedir.",
            primaryUrl = "https://mhrs.gov.tr",
            appPackages = listOf("tr.gov.saglik.mhrs"),
            openAppButtonText = "MHRS Uygulamasını Güvenle Aç",
            accentColorRes = R.color.accent_mhrs,
            iconRes = R.drawable.ic_hospital
        ),
        Institution(
            id = "enabiz",
            title = "e-Nabız (Tahlil ve Reçete)",
            shortSubtitle = "Tahlil sonuçları, röntgenler ve reçeteler (enabiz.gov.tr)",
            description = "Hastanelerde yaptırdığınız kan tahlillerini, röntgen/MR görüntülerini, doktorların yazdığı reçeteleri ve kullandığınız ilaçları görmenizi sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna veya uygulama simgesine dokunun.",
                "'e-Devlet üzerinden Giriş' seçeneğine dokunun.",
                "T.C. Kimlik Numaranız ve e-Devlet şifrenizle sisteme girin.",
                "Menüden 'Tahlillerim', 'Reçetelerim' veya 'Radyoloji Görüntülerim' bölümünü seçin."
            ),
            fraudWarning = "Tahlil ve reçete sonuçlarınıza sadece resmi e-Nabız veya e-Devlet şifrenizle giriş yapın.",
            primaryUrl = "https://enabiz.gov.tr",
            appPackages = listOf("tr.gov.saglik.enabiz"),
            openAppButtonText = "e-Nabız Uygulamasını Güvenle Aç",
            accentColorRes = R.color.accent_enabiz,
            iconRes = R.drawable.ic_health_pulse
        ),
        Institution(
            id = "sgk",
            title = "SGK Emekli Maaşı",
            shortSubtitle = "Emekli maaşı, ikramiye ve prim sorgulama",
            description = "Sosyal Güvenlik Kurumu (SGK) üzerinden emekli maaş bilginizi, maaş kesintilerinizi, banka değişikliği ve prim borcu işlemlerinizi resmi olarak takip etmenizi sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basın.",
                "e-Devlet üzerindeki resmi SGK ekranında 'Giriş Yap' düğmesine dokunun.",
                "4A (SSK), 4B (Bağ-Kur) veya 4C (Emekli Sandığı) emekli aylık bilgisi hizmetini seçin.",
                "Emekli maaş tutarınızı ve ödeme gününüzü ekrandan güvenle inceleyin."
            ),
            fraudWarning = "Emekli maaşı, promosyon veya prim borcu işlemleri için telefonla arayıp şifre veya kart numarası isteyenlere inanmayın.",
            primaryUrl = "https://www.turkiye.gov.tr/sosyal-guvenlik-kurumu",
            appPackages = listOf("tr.gov.turkiye.edevlet.kapisi"),
            openAppButtonText = "e-Devlet Uygulamasıyla Güvenle Aç",
            accentColorRes = R.color.accent_sgk,
            iconRes = R.drawable.ic_sgk
        ),
        Institution(
            id = "webtapu",
            title = "Web Tapu & Parsel Sorgu",
            shortSubtitle = "Tapu devir randevusu, tapu kilitleme ve parsel sorgu",
            description = "Tapu ve Kadastro Genel Müdürlüğü (TKGM) resmi Web Tapu sistemi üzerinden tapu satış/devir başvurusu yapmanızı, tapunuzu sahte vekaletlere karşı kilitlemenizi (İşlem Yapılmaz Beyanı) ve ada/parsel sorgulamanızı sağlar.",
            steps = listOf(
                "Web Tapu resmi sistemine gitmek için aşağıdaki yeşil butona basın ve e-Devlet şifrenizle giriş yapın.",
                "Tapu satışı için 'Başvuru Yap' menüsünden satış başvurusu oluşturup harç ve randevu SMS'ini bekleyin.",
                "Tapu güvenliğiniz için 'Beyan İşlemleri' menüsünden 'İşlem Yapılmaz Beyanı Tesis Et' seçeneğini aktif ederek tapunuzu kilitleyin.",
                "Harita üzerinde arsa veya tarla yeri görmek için aşağıdaki ikincil 'TKGM Parsel Sorgu' butonunu kullanın."
            ),
            fraudWarning = "Tapu harcı sadece resmi devlet bankalarına veya e-Ödeme (tahsilat.tkgm.gov.tr) üzerinden ödenir. Şahıs IBAN'ına tapu harcı veya dosya masrafı gönderilmez.",
            primaryUrl = "https://webtapu.tkgm.gov.tr",
            primaryButtonText = "Resmi Web Tapu Sistemine Git",
            appPackages = listOf("tr.gov.tkgm.parselsorgu"),
            openAppButtonText = "TKGM Parsel Sorgu Uygulamasını Aç",
            secondaryUrl = "https://parselsorgu.tkgm.gov.tr",
            secondaryButtonText = "TKGM Resmi Parsel Sorgulama (Harita)",
            accentColorRes = R.color.accent_toki,
            iconRes = R.drawable.ic_home_building
        ),
        Institution(
            id = "gib_vergi",
            title = "Vergi Dairesi (GİB / MTV)",
            shortSubtitle = "MTV, trafik cezası, emlak ve vergi borcu ödeme",
            description = "Gelir İdaresi Başkanlığı (GİB) Dijital Vergi Dairesi üzerinden Motorlu Taşıtlar Vergisi (MTV), trafik para cezası, tapu harcı ve diğer resmi vergi borçlarınızı güvenle sorgulayıp ödemenizi sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi Dijital Vergi Dairesi'ni açın.",
                "e-Devlet şifrenizle giriş yapın veya 'Hızlı Ödeme' menüsünden MTV / Trafik Cezası ödeme adımını seçin.",
                "Plakanızı ve T.C. Kimlik numaranızı girerek borcunuzu görüntüleyin.",
                "Ödemenizi yalnızca kamu bankaları veya resmi GİB ekranı üzerinden tamamlayın."
            ),
            fraudWarning = "'Vergi borcunuz var, bugün ödenmezse haciz gelecek' şeklindeki SMS linkleri sahtedir. GİB adresi sadece gib.gov.tr ile biter.",
            primaryUrl = "https://dijital.gib.gov.tr",
            appPackages = listOf("tr.gov.gib.dijitalvergidaire", "tr.gov.gib.ivd"),
            openAppButtonText = "Dijital Vergi Dairesi Uygulamasını Aç",
            accentColorRes = R.color.accent_sgk,
            iconRes = R.drawable.ic_edevlet
        ),
        Institution(
            id = "ptt_hgs",
            title = "PTT & HGS Geçiş İhlali",
            shortSubtitle = "HGS bakiye ve Karayolları geçiş ihlali sorgulama",
            description = "Otoyol ve köprü geçişleriniz için PTT resmi HGS bakiye sorgulama işlemlerini ve Karayolları Genel Müdürlüğü (KGM) plaka ile geçiş ihlali sorgulamasını yapmanızı sağlar.",
            steps = listOf(
                "HGS bakiye işlemleri için aşağıdaki yeşil PTT HGS butonuna basın.",
                "Plakanızla cezalı geçiş ihlali sorgulamak için lacivert 'KGM Geçiş İhlali Sorgula (Resmi)' butonuna basın.",
                "Sadece resmi gov.tr adreslerinde araç plakanızı yazarak sorgulama yapın."
            ),
            fraudWarning = "'HGS borcunuz var, icra başlatılacak' veya 'Kargonuz teslim edilemedi' şeklinde gelen SMS linklerine kesinlikle tıklamayın.",
            primaryUrl = "https://hgsmusteri.ptt.gov.tr",
            primaryButtonText = "Resmi Siteye Güvenle Git (PTT HGS)",
            appPackages = listOf("tr.gov.ptt.hgs"),
            openAppButtonText = "PTT HGS Uygulamasını Güvenle Aç",
            secondaryUrl = "https://webihlaltakip.kgm.gov.tr",
            secondaryButtonText = "KGM Geçiş İhlali Sorgula (Resmi)",
            accentColorRes = R.color.accent_ptt_hgs,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "noter_guvenli_odeme",
            title = "Noter & Güvenli Ödeme",
            shortSubtitle = "Araç satışında Türkiye Noterler Birliği resmi sistemi",
            description = "Türkiye Noterler Birliği (TNB) resmi sayfası üzerinden nöbetçi noterleri sorgulamanızı ve 2. el araç alım-satımında zorunlu olan Güvenli Ödeme Sistemi hakkında resmi işlem yapmanızı sağlar.",
            steps = listOf(
                "Araç satışı öncesinde satıcı ve alıcı kendi bankalarının mobil uygulamasından veya e-Devlet'ten 'Araç Güvenli Ödeme' referans numarası oluşturur.",
                "Alıcı, araç bedelini satıcının şahsi hesabına değil, Güvenli Ödeme Sistemi'ndeki bloke hesabına referans numarasıyla aktarır.",
                "Noterde satış imzası atıldığı saniye para otomatik olarak satıcının hesabına geçer; satış iptal olursa alıcıya iade edilir."
            ),
            fraudWarning = "Noterde imza atılmadan önce 'kaporayı gönder, ilanı kaldırayım' veya 'parayı eşimin/oğlumun hesabına at' diyenlere kesinlikle para göndermeyin!",
            primaryUrl = "https://portal.tnb.org.tr",
            primaryButtonText = "Türkiye Noterler Birliği Resmi Sitesi",
            secondaryUrl = "https://www.turkiye.gov.tr/tnb-nobetci-noter-sorgulama",
            secondaryButtonText = "Nöbetçi Noter Sorgula (e-Devlet)",
            accentColorRes = R.color.accent_sgk,
            iconRes = R.drawable.ic_shield_check
        ),
        Institution(
            id = "sbm_tramer",
            title = "Araç Hasar Kaydı (SBM)",
            shortSubtitle = "Sigorta Bilgi Merkezi (Tramer) kaza ve hasar sorgulama",
            description = "Sigorta Bilgi ve Gözetim Merkezi (SBM) resmi sistemi ve e-Devlet üzerinden alacağınız aracın geçmiş trafik kazalarını, değişen parçalarını ve sigorta poliçelerini sorgulamanızı sağlar.",
            steps = listOf(
                "Ücretsiz poliçe ve kaza tutanağı sorgusu için aşağıdaki yeşil butonla e-Devlet SBM sayfasına gidin.",
                "SMS ile detaylı Tramer sorgulamak için telefonunuzun mesaj bölümünden 'DETAY boşluk PLAKA' yazıp 5664'e gönderebilirsiniz.",
                "Sadece plaka ile yetinmeyin; ruhsattaki Şasi Numarası ile de mutlaka sorgulama yapın."
            ),
            fraudWarning = "İnternette 'Ücretsiz Plaka Hasar Sorgulama' başlığıyla çıkan reklamlı sitelere kredi kartı bilgilerinizi asla girmeyin.",
            primaryUrl = "https://www.turkiye.gov.tr/sigorta-bilgi-ve-gozetim-merkezi-hizmetleri",
            primaryButtonText = "e-Devlet SBM Hasar Sorgulama",
            secondaryUrl = "https://www.sbm.org.tr",
            secondaryButtonText = "SBM (Sigorta Bilgi Merkezi) Resmi Sitesi",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "tuvturk",
            title = "TÜVTÜRK Araç Muayene",
            shortSubtitle = "Ücretsiz resmi araç muayene randevusu (tuvturk.com.tr)",
            description = "TÜVTÜRK resmi internet sitesi üzerinden aracınızın periyodik muayene ve egzoz gazı emisyon ölçümü randevusunu tamamen ücretsiz olarak almanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi tuvturk.com.tr adresini açın.",
                "Plaka numaranızı, ruhsat seri/no bilginizi ve şehrinizi yazarak ücretsiz randevu alın.",
                "Randevu alırken hiçbir ücret ödenmez; muayene ücreti yalnızca istasyonda muayene günü ödenir."
            ),
            fraudWarning = "Arama motorlarında en üstte çıkan ve 'TÜVTÜRK Randevu Danışmanlık Ücreti' adı altında kredi kartınızdan 500-1500 TL çeken aracı siteler sahtedir! TÜVTÜRK randevusu tamamen ÜCRETSİZDİR.",
            primaryUrl = "https://www.tuvturk.com.tr",
            primaryButtonText = "TÜVTÜRK Resmi Ücretsiz Randevu",
            accentColorRes = R.color.accent_toki,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "uyap_vatandas",
            title = "UYAP Vatandaş Portal",
            shortSubtitle = "Mahkeme dava dosyası ve icra takibi sorgulama",
            description = "Adalet Bakanlığı resmi UYAP Vatandaş Portalı üzerinden adınıza açılmış mahkeme davalarını, duruşma günlerini ve icra dosyalarını doğrudan resmi kaynağından görmenizi sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basın.",
                "'e-Devlet Aracılığıyla Giriş' düğmesine dokunarak T.C. Kimlik numaranız ve şifrenizle girin.",
                "'Dosya Sorgulama' menüsünden mahkeme veya icra dosyalarınızı inceleyin."
            ),
            fraudWarning = "'Hakkınızda uzlaştırma / icra dosyası açıldı, bugün ödemezseniz tutuklama çıkacak' diye SMS atan sahte avukatlara asla inanmayın ve UYAP'tan kendiniz kontrol edin.",
            primaryUrl = "https://vatandas.uyap.gov.tr",
            appPackages = listOf("tr.gov.adalet.uyapvatandas"),
            openAppButtonText = "UYAP Vatandaş Uygulamasını Aç",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_edevlet
        ),
        Institution(
            id = "toki",
            title = "TOKİ Resmi Başvuru",
            shortSubtitle = "Sosyal konut duyuruları ve resmi başvuru (toki.gov.tr)",
            description = "Toplu Konut İdaresi Başkanlığı (TOKİ) resmi konut projeleri, kura sonuçları ve başvuru şartlarını doğrudan resmi kaynağından öğrenmenizi sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil 'Resmi Siteye Güvenle Git' butonuna basın.",
                "TOKİ resmi sayfasındaki güncel satış ve proje duyurularını inceleyin.",
                "Başvurular yalnızca e-Devlet üzerinden veya yetkili kamu bankası şubelerinden yapılır."
            ),
            fraudWarning = "TOKİ başvurularında asla şahıs IBAN'ına teminat, sigorta veya başvuru ücreti yatırılmaz.",
            primaryUrl = "https://www.toki.gov.tr",
            accentColorRes = R.color.accent_toki,
            iconRes = R.drawable.ic_home_building
        ),
        Institution(
            id = "cimer",
            title = "CİMER Başvuru & Şikayet",
            shortSubtitle = "Cumhurbaşkanlığı İletişim Merkezi resmi başvuru",
            description = "Cumhurbaşkanlığı İletişim Merkezi (CİMER) üzerinden tüm kamu kurumlarına resmi şikayet, ihbar, görüş ve bilgi edinme başvurusu yapmanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi cimer.gov.tr adresine gidin.",
                "'e-Devlet ile Başvuru Yap' seçeneğine dokunun.",
                "Şikayet veya talebinizi yazıp ilgili kurumu seçerek başvurunuzu tamamlayın."
            ),
            fraudWarning = "CİMER başvuruları tamamen ücretsizdir. Şikayet takibi veya dosya silme bahanesiyle para isteyenlere inanmayın.",
            primaryUrl = "https://www.cimer.gov.tr",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_edevlet
        ),
        Institution(
            id = "iskur",
            title = "İŞKUR Resmi İş İlanları",
            shortSubtitle = "Türkiye İş Kurumu iş başvurusu ve işsizlik ödeneği",
            description = "Türkiye İş Kurumu (İŞKUR) resmi e-Şube üzerinden kamu ve özel sektör iş ilanlarına başvurmanızı ve işsizlik maaşı başvurusu yapmanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi İŞKUR sayfasını açın.",
                "'İş Arayan Girişi' bölümünden e-Devlet şifrenizle giriş yapın.",
                "Açık iş ilanlarını aratıp resmi olarak başvurunuzu tamamlayın."
            ),
            fraudWarning = "Sosyal medyada 'Evde paketleme işi, İŞKUR onaylı sabun/çorap paketleme' adı altında kapora veya dosya parası isteyen ilanların tamamı dolandırıcıdır!",
            primaryUrl = "https://esube.iskur.gov.tr",
            appPackages = listOf("tr.gov.iskur.mobil"),
            openAppButtonText = "İŞKUR Mobil Uygulamasını Aç",
            accentColorRes = R.color.accent_enabiz,
            iconRes = R.drawable.ic_sgk
        ),
        Institution(
            id = "ptt_kargo",
            title = "PTT Kargo Takip",
            shortSubtitle = "Resmi PTT gönderi ve kargo sorgulama (ptt.gov.tr)",
            description = "PTT Kargo resmi sayfası üzerinden barkod numaranızla kargonuzun veya resmi tebligatınızın nerede olduğunu güvenle sorgulamanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi PTT Kargo takip sayfasını açın.",
                "13 haneli barkod/takip numaranızı kutucuğa yazıp 'Sorgula' düğmesine basın.",
                "Kargonuzun hangi şubede veya dağıtımda olduğunu inceleyin."
            ),
            fraudWarning = "'Kargonuz adres hatası nedeniyle teslim edilemedi, 15 TL güncelleme ücretini kartla ödeyin' diye gelen SMS linkleri kredi kartı hırsızlığıdır!",
            primaryUrl = "https://gonderitakip.ptt.gov.tr",
            appPackages = listOf("com.pttkargo.mobile"),
            openAppButtonText = "PTT Kargo Uygulamasını Aç",
            accentColorRes = R.color.accent_ptt_hgs,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "sahibinden",
            title = "Sahibinden.com (Resmi)",
            shortSubtitle = "Emlak ve vasıta ilanları resmi sitesi (sahibinden.com)",
            description = "Türkiye'de araç ve gayrimenkul ilanlarına bakarken sahte kopya sitelere ('Param Güvende' oltalama tuzaklarına) düşmeden doğrudan gerçek sahibinden.com adresine veya resmi uygulamasına gitmenizi sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak doğrudan resmi Sahibinden uygulamasını veya sahibinden.com sitesini açın.",
                "Araç veya ev ilanlarında satıcıyı görmeden, notere veya tapuya gitmeden asla 'Kapora' göndermeyin.",
                "WhatsApp üzerinden size gönderilen 'Param Güvende ödeme linki' bağlantılarına kesinlikle tıklamayın!"
            ),
            fraudWarning = "Dolandırıcılar WhatsApp'tan sahte 'sahibinden-paramguvende...' linki gönderip kart bilgilerinizi veya IBAN'la paranızı çalar. Sahibinden.com asla WhatsApp'tan ödeme linki göndermez!",
            primaryUrl = "https://www.sahibinden.com",
            appPackages = listOf("com.sahibinden"),
            openAppButtonText = "Sahibinden Uygulamasını Güvenle Aç",
            accentColorRes = R.color.accent_ptt_hgs,
            iconRes = R.drawable.ic_home_building
        ),
        Institution(
            id = "tcdd_bilet",
            title = "TCDD YHT Tren Bileti",
            shortSubtitle = "Yüksek Hızlı Tren ve anahat resmi bilet (ebilet.tcddtasimacilik.gov.tr)",
            description = "TCDD Taşımacılık resmi e-Bilet sistemi üzerinden Yüksek Hızlı Tren (YHT) ve anahat tren biletlerinizi komisyonsuz, resmi fiyatıyla almanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi TCDD e-Bilet uygulamasını veya sitesini açın.",
                "Nereden - Nereye istasyonlarını ve yolculuk tarihini seçin.",
                "65 yaş üstü ve emekli indirimli tarifelerinizi seçerek resmi biletinizi alın."
            ),
            fraudWarning = "Arama motorlarında 'Tren Bileti Al' diye çıkan özel acente siteleri fazladan komisyon alır. Yalnızca tcddtasimacilik.gov.tr adresini kullanın.",
            primaryUrl = "https://ebilet.tcddtasimacilik.gov.tr",
            appPackages = listOf("tr.gov.tcdd.tasimacilik"),
            openAppButtonText = "TCDD e-Bilet Uygulamasını Aç",
            accentColorRes = R.color.accent_sgk,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "thy_bilet",
            title = "Türk Hava Yolları (THY)",
            shortSubtitle = "Resmi THY uçak bileti ve check-in (turkishairlines.com)",
            description = "Türk Hava Yolları (THY) resmi uygulaması veya internet sitesi üzerinden sahte bilet acentelerine komisyon ödemeden doğrudan uçak bileti almanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna basarak resmi THY uygulamasını veya turkishairlines.com adresini açın.",
                "Kalkış, varış havalimanı ve tarih seçerek uçuşları listeleyin.",
                "Bilet iptal veya değişiklik işlemlerinde Google'daki sahte çağrı merkezi numaralarını değil, yalnızca 444 0 849 numaralı resmi hattı arayın."
            ),
            fraudWarning = "İnternette 'THY Bilet Değişim Hattı' diye reklam veren 0850'li sahte numaralar bileti iptal etmek yerine kartınızdan binlerce lira çeker!",
            primaryUrl = "https://www.turkishairlines.com",
            appPackages = listOf("com.turkishairlines.mobile"),
            openAppButtonText = "THY Mobil Uygulamasını Aç",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "operator_fatura",
            title = "Telefon Fatura (Turkcell/TT/VF)",
            shortSubtitle = "Resmi cep telefonu ve internet fatura sorgulama",
            description = "Sahte 'Fatura Ödeme Merkezi' sitelerine kredi kartınızı kaptırmadan doğrudan kendi operatörünüzün resmi sayfasından veya e-Devlet'ten fatura ve abonelik sorgulamanızı sağlar.",
            steps = listOf(
                "Fatura ödemelerinizi arama motorundaki sitelerden değil, yalnızca kendi bankanızın mobil uygulamasındaki 'Fatura Öde' menüsünden veya operatörünüzün resmi uygulamasından yapın.",
                "Adınıza bilginiz dışında açılmış telefon hattı veya borç olup olmadığını aşağıdaki e-Devlet resmi sorgulama ekranından kontrol edin."
            ),
            fraudWarning = "Google'da 'Faturasız TL Yükle / Fatura Öde' diye çıkan sitelerin çoğu kredi kartı kopyalama (phishing) tuzağıdır!",
            primaryUrl = "https://www.turkiye.gov.tr/btk-mobil-sabit-internet-kablo-tv-uydu-isletmecilerinden-borc-ve-alacak-sorgulama",
            primaryButtonText = "e-Devlet Hat & Fatura Borç Sorgula",
            appPackages = listOf("com.ttech.android.onlineislem", "com.vodafone.selfservis", "com.avea.oim"),
            openAppButtonText = "Operatör Resmi Uygulamasını Aç",
            accentColorRes = R.color.accent_enabiz,
            iconRes = R.drawable.ic_shield_check
        )
    )

    /**
     * 3. SEKME (REHBERLER): Araç Alım-Satım, Tapu Devri, Kapora ve Dijital Güvenlik Rehberleri
     */
    val safetyGuides: List<Institution> = listOf(
        Institution(
            id = ID_PHONE_CHECK,
            title = "Şüpheli Numara Sorgula",
            shortSubtitle = "Arayan 0850 / 444 / yurtdışı numarayı internetsiz kontrol et ve araştır",
            description = "Sizi arayan 0850, 444, sabit hat veya yurtdışı numaraların resmi devlet/banka çağrı merkezi olup olmadığını anında kontrol etmenizi ve tek tıkla şikayet kayıtlarını araştırmanızı sağlar.",
            steps = listOf(
                "Sizi arayan telefon numarasını yazın veya kopyalayıp yapıştırın.",
                "Numarayı Kontrol Et butonuna basarak resmi kurum olup olmadığını anında öğrenin.",
                "Kayıtlı olmayan numaraları Google ve Şikayetvar butonlarıyla tek tıkla araştırın."
            ),
            fraudWarning = "Kayıtlı resmi hat gibi görünen aramalarda dahi SMS şifrenizi kimseyle paylaşmayın; şüphelenirseniz kapatıp resmi numarayı kendiniz geri arayın.",
            primaryUrl = "",
            primaryButtonText = "Şüpheli Numara Sorgula",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_phone_check,
            opensPhoneCheck = true
        ),
        Institution(
            id = "guide_password_autofill",
            title = "Şifre Unutmama ve Otomatik Doldurma",
            shortSubtitle = "Google Şifre Yöneticisi, Samsung Pass ve Parmak İzi ile güvenli giriş",
            description = "e-Devlet, MHRS ve banka şifrelerinizi kağıda yazıp kaybetmek veya unutmak yerine telefonunuzun kendi güvenli şifre sistemine kaydedip parmak izinizle tek dokunuşla giriş yapmanızı sağlar.",
            steps = listOf(
                "1. ŞİFREYİ KAYDET SEÇENEĞİNİ KULLANIN: Chrome veya resmi siteye ilk kez giriş yaptığınızda ekranda çıkan 'Şifreyi Kaydet' seçeneğine dokunun. Bir sonraki girişinizde telefonunuz şifrenizi kendisi otomatik doldurur.",
                "2. PARMAK İZİ VE YÜZ TANIMA AÇIN: Banka ve e-Devlet uygulamalarının ayarlarından 'Parmak İzi / Yüz Tanıma ile Giriş' özelliğini açın. Böylece her seferinde uzun şifre yazmanıza gerek kalmaz.",
                "3. ŞİFRELERİNİZ SADECE TELEFONUNUZDA SAKLANIR: Piri hiçbir şifrenizi kaydetmez; şifreleriniz sadece telefonunuzun kendi güvenli sisteminde (Google Şifre Yöneticisi veya Samsung Pass) ekran kilidiniz ve parmak izinizle korunur.",
                "4. OTOMATİK DOLDURMA AYARINI AÇIN: Aşağıdaki 'Otomatik Doldurma Ayarlarını Aç' butonuna dokunarak telefonunuzun şifre yöneticisini kontrol edin ve Google veya Samsung seçeneğinin açık olduğundan emin olun."
            ),
            fraudWarning = "Piri uygulaması hiçbir şifrenizi istemez ve kaydetmez. Şifrelerinizi yalnızca telefonunuzun kendi güvenli sistemine kaydedin; telefonda şifrenizi soran hiç kimseye söylemeyin.",
            primaryUrl = "",
            primaryButtonText = "Otomatik Doldurma Ayarlarını Aç",
            accentColorRes = R.color.accent_enabiz,
            iconRes = R.drawable.ic_key_lock,
            opensAutofillSettings = true
        ),
        Institution(
            id = "guide_car_buy_sell",
            title = "Araç Alırken & Satarken Dikkat Edilecekler",
            shortSubtitle = "Kapora tuzağı, Ekspertiz, Noter Güvenli Ödeme ve Sazan Sarmalı",
            description = "İkinci el araba alırken veya aracınızı satarken birikiminizi dolandırıcılara kaptırmamak için baştan sona uygulamanız gereken resmi işlem sırası ve altın kurallar.",
            steps = listOf(
                "1. ASLA KAPORA GÖNDERMEYİN: Aracı gözünüzle görmeden, ruhsat sahibiyle yüz yüze gelmeden 'Çok soran var, 5 bin lira kapora at ilanı kaldırayım' diyen hiç kimseye 1 TL bile göndermeyin. Piyasanın çok altında yazılan kelepir ilanların %99'u kapora tuzağıdır.",
                "2. SAZAN SARMALI TUZAĞINA DİKKAT: Dolandırıcı kendisini galerici veya alıcının yakını gibi tanıtıp, hem gerçek satıcıyı hem gerçek alıcıyı noterde buluşturur. 'Benim kuzenim fiyattan bahsetme üzülür, parayı benim IBAN'ıma atacaksın' der. KURAL: Noterde ruhsat kimin adına kayıtlıysa ve imzayı kim atıyorsa, para SADECE o kişinin kendi adına olan banka hesabına gönderilir! Başkasının IBAN'ına atılan para hukuken geçersizdir.",
                "3. PLAKA VE ŞASİ NUMARASIYLA TRAMER SORGUSU: Sadece plakaya güvenmeyin (sahte/ikiz plaka takılmış olabilir). Ruhsattaki 17 haneli ŞASİ numarasını arabanın ön camındaki ve kapı içindeki şasi numarasıyla karşılaştırın. 5664'e SMS atarak veya e-Devlet SBM üzerinden hasar ve kilometre kaydını kontrol edin.",
                "4. EKSPERTİZİ KENDİNİZ SEÇİN: Satıcının 'Ben dün ekspertiz yaptırdım, raporu burada' dediği kağıda veya satıcının tanıdığı ekspertize güvenmeyin. Kendinizin seçtiği TSE belgeli kurumsal bir ekspertize götürün; özellikle airbag (hava yastığı), şasi, podye ve kilometre beyni kontrolü yaptırın.",
                "5. NOTERDE ZORUNLU GÜVENLİ ÖDEME SİSTEMİ: Araç satışında elden nakit para veya sıradan EFT yapmayın. Satıcı kendi bankasının mobil uygulamasından veya Türkiye Noterler Birliği sisteminden 'Güvenli Ödeme' kaydı açar ve alıcıya bir referans numarası gelir. Alıcı parayı kendi bankasındaki 'Araç Güvenli Ödeme' menüsünden bu referansla bloke hesabına yatırır. Noterde satış imzası atıldığı an para satıcıya geçer; imza atılmazsa para alıcıya geri döner.",
                "6. NOTERDE İMZA ANI (SATICILAR İÇİN): Aracınızı satarken noter katibi 'Satış bedelini aldınız mı?' diye sorduğunda, kendi banka uygulamanıza girip paranın hesabınıza geçtiğini (veya Güvenli Ödeme onayını) kendi gözünüzle görmeden asla 'Aldım' deyip imza atmayın. Sahte banka dekontu (PDF) gösterenlere inanmayın!"
            ),
            fraudWarning = "EN KRİTİK KURAL: Ruhsat sahibi kimse para SADECE onun kendi adına kayıtlı IBAN'ına ve Noter Güvenli Ödeme Sistemi ile gönderilir. 'Eşimin, kardeşimin, ortağımın hesabına at' diyen kişi %100 dolandırıcıdır!",
            primaryUrl = "https://portal.tnb.org.tr",
            primaryButtonText = "Türkiye Noterler Birliği Resmi Sitesi",
            secondaryUrl = "https://www.turkiye.gov.tr/sigorta-bilgi-ve-gozetim-merkezi-hizmetleri",
            secondaryButtonText = "e-Devlet Araç Hasar (SBM) Sorgula",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_road_car
        ),
        Institution(
            id = "guide_tapu_buy_sell",
            title = "Tapu Devri (Ev / Arsa Alım-Satım) Rehberi",
            shortSubtitle = "Web Tapu başvurusu, Takbis/İpotek kontrolü, Tapu Takas ve Harç",
            description = "Ev, dükkan, tarla veya arsa alıp satarken tapu müdürlüğünde işlemin nasıl yapıldığı, paranın nasıl güvenle ödeneceği ve sahte tapu/vekalet tuzaklarından korunma rehberi.",
            steps = listOf(
                "1. HARİTADAN GERÇEK YERİ KONTROL EDİN: Size gösterilen ev veya arsa ile tapudaki yer aynı mı? Tapu senedindeki İl, İlçe, Mahalle, Ada ve Parsel numarasını TKGM Parsel Sorgu uygulamasına girerek haritadan tam konumunu kontrol edin. Başka bir arsayı gösterip değersiz veya hisseli başka bir yeri satabilirler.",
                "2. TAPU KAYDI (ŞERH, İPOTEK, HACİZ) KONTROLÜ: Satıcıdan Web Tapu üzerinden güncel 'Tapu Kayıt Belgesi' isteyin. Taşınmazın üzerinde banka ipoteği, icra haczi, aile konutu şerhi, intifa (oturma) hakkı veya hissedar önalım hakkı olup olmadığını Tapu memuruna mutlaka sorun.",
                "3. WEB TAPU ÜZERİNDEN RESMİ BAŞVURU: Tapu satış başvurusu artık tapu dairesine gitmeden, satıcı tarafından e-Devlet şifresiyle 'webtapu.tkgm.gov.tr' adresinden yapılır. Başvuru yapılınca alıcı ve satıcının cep telefonuna Tapu Harcı tutarı, Döner Sermaye ücreti ve resmi randevu saati SMS olarak gelir.",
                "4. TAPU TAKAS (GÜVENLİ ÖDEME) SİSTEMİ KULLANIN: Çantayla nakit para taşımayın ve imzadan önce sıradan IBAN transferi yapmayın. Tapu ve Kadastro Genel Müdürlüğü ile Takasbank'ın resmi sistemi olan 'Tapu Takas' (taputakas.com.tr) veya bankaların 'Tapu Güvenli Ödeme' sistemini kullanın. Alıcı parayı Takasbank havuzuna yatırır; tapuda imzalar atıldığı saniye para otomatik olarak satıcının hesabına aktarılır.",
                "5. GERÇEK SATIŞ BEDELİNİ GÖSTERİN: Vergi az çıksın diye evi gerçek aldığınız fiyattan değil de düşük belediye rayiç bedelinden gösterirseniz; hem Maliye'den ağır vergi cezası gelir hem de diğer hissedarlar veya eski malik tapu iptal davası açarsa sadece tapuda yazan düşük parayı geri alabilirsiniz!",
                "6. TAPUNUZU SAHTE VEKALETLERE KARŞI KİLİTLEYİN: Kendi evinizin veya arsanızın sizden habersiz sahte vekaletname ile satılmasını önlemek için Web Tapu'ya girip 'Beyan İşlemleri' menüsünden ücretsiz olarak 'İşlem Yapılmaz Beyanı' koyun. Siz kilidi açmadan hiç kimse tapunuzda işlem yapamaz."
            ),
            fraudWarning = "Tapu dairesinde memurun karşısında resmi akit tablosuna imza atılmadan veya Tapu Takas bloke sistemi kullanılmadan satıcıya/emlakçıya elden ya da IBAN'la ev parasını göndermeyin!",
            primaryUrl = "https://webtapu.tkgm.gov.tr",
            primaryButtonText = "Resmi Web Tapu Sistemini Aç",
            secondaryUrl = "https://parselsorgu.tkgm.gov.tr",
            secondaryButtonText = "TKGM Resmi Ada/Parsel Harita Sorgu",
            accentColorRes = R.color.accent_toki,
            iconRes = R.drawable.ic_home_building
        ),
        Institution(
            id = "guide_phone_bank_scams",
            title = "Telefon, SMS ve Banka Dolandırıcılığı Rehberi",
            shortSubtitle = "Sahte Polis/Savcı, Emekli Promosyonu, İcra SMS'i ve Kredi Tuzakları",
            description = "Yaşı büyük vatandaşlarımızı hedef alan telefon, WhatsApp ve SMS dolandırıcılıklarını saniyeler içinde tanımanızı sağlayan güvenlik rehberi.",
            steps = listOf(
                "1. SAHTE POLİS, SAVCI VE JANDARMA ARAMASI: Telefonda kendisini Polis, Başkomiser, Savcı veya MİT görevlisi olarak tanıtıp 'Kimliğiniz terör örgütü / kuyumcu soygununda bulundu, operasyon yapıyoruz, gizlilik kararı var kimseye söylemeyin, evdeki altınları ve bankadaki parayı inceleyip geri vereceğiz' diyen kişi %100 DOLANDIRICIDIR. Devletin hiçbir polisi veya savcısı vatandaştan para ya da altın istemez! Telefonu derhal yüzüne kapatıp 112'yi arayın.",
                "2. SAHTE BANKA GÖREVLİSİ VE EMEKLİ PROMOSYONU: 'Bankanızdan arıyoruz, emekli promosyonunuz iki katına çıktı / hesabınızdan şüpheli kredi çekiliyor, iptal etmek için telefonunuza gelen 6 haneli SMS kodunu söyleyin' diyenlere asla o kodu söylemeyin. O kod işlemi iptal etmez; hesabınızdaki tüm parayı dolandırıcıya gönderir!",
                "3. SAHTE AVUKAT VE UZLAŞTIRMA SMS'LERİ: 'Sn. Vatandaşımız, hakkınızda cinsel taciz / yasa dışı bahis / kargo teslim almama nedeniyle icra ve hapis cezası dosyası açılmıştır, uzlaşma için hemen bu numarayı arayın' şeklindeki SMS'lerin tamamı yalandır. Panik yapmayın, UYAP Vatandaş veya e-Devlet'ten kendi dosyanıza bakın.",
                "4. SOSYAL MEDYA YATIRIM VE DEVLET YARDIMI REKLAMLARI: Facebook, Instagram veya YouTube'da devlet büyüklerinin, ünlü gazetecilerin montajlanmış videolarıyla çıkan 'TPAO, BOTAŞ, Baykar hisseleriyle ayda 80 bin TL kazanın' veya 'e-Devlet kart aidatı / elektrik desteği iadesi' reklamlarına asla tıklamayın."
            ),
            fraudWarning = "UNUTMAYIN: Polis, Savcı, Hakim veya Banka Görevlisi telefonda sizden ASLA şifre, SMS onay kodu, altın veya IBAN'a para istemez. İsteyen herkes dolandırıcıdır!",
            primaryUrl = "https://www.turkiye.gov.tr",
            primaryButtonText = "Resmi e-Devlet Kapısı'na Git",
            secondaryUrl = "https://vatandas.uyap.gov.tr",
            secondaryButtonText = "Resmi UYAP Dava/İcra Sorgulama",
            accentColorRes = R.color.accent_edevlet,
            iconRes = R.drawable.ic_warning_alert
        ),
        Institution(
            id = "guide_rent_and_shopping",
            title = "Ev Kiralama ve İnternet Alışverişi Rehberi",
            shortSubtitle = "e-Devlet kira sözleşmesi, sahte kiralık ev ve güvenli alışveriş",
            description = "Ev kiralarken, evinizi kiraya verirken veya internetten alışveriş yaparken dikkat etmeniz gereken resmi kurallar.",
            steps = listOf(
                "1. e-DEVLET RESMİ KİRA SÖZLEŞMESİ: Kira kontratınızı artık e-Devlet üzerinden 'Kira Sözleşmesi İşlemleri' hizmetiyle resmi ve barkodlu olarak yapabilirsiniz. Böylece sahte ev sahibi (evi günlük kiralayıp başkalarına yıllık kiraya veren dolandırıcı) tuzağına düşmezsiniz.",
                "2. EVİ GÖRMEDEN DEPOZİTO GÖNDERMEYİN: İlanda fiyatı çok uygun olan kiralık evler için 'Evi görmek isteyen çok kişi var, kapora/depozito gönderin size ayırayım' diyenlere asla para göndermeyin. Ev sahibinin tapu kaydını ve kimliğini görmeden sözleşme imzalamayın.",
                "3. KİRA ÖDEMELERİNİ BANKADAN YAPIN: Kira ve depozito ödemelerini elden nakit vermeyin; mutlaka ev sahibinin kendi adına kayıtlı banka hesabına '.... Ayı Kira Bedeli' açıklamasıyla gönderin.",
                "4. İNTERNET ALIŞVERİŞİNDE 3D SECURE KONTROLÜ: İnternetten bir ürün alırken telefonunuza gelen banka onay SMS'indeki 'Harcama Tutarı' ve 'İşyeri Adı' kısmını mutlaka okuyun. 500 TL'lik ürün alırken SMS'te 50.000 TL yazıyorsa kodu asla girmeyin."
            ),
            fraudWarning = "WhatsApp üzerinden gönderilen 'Sarı Site Param Güvende' veya 'PTT Kargo Güvenli Ödeme' linklerinin tamamı sahtedir. Resmi uygulama dışındaki hiçbir linke kart bilginizi yazmayın.",
            primaryUrl = "https://www.turkiye.gov.tr/hmb-kira-sozlesmesi-islemleri",
            primaryButtonText = "e-Devlet Resmi Kira Sözleşmesi",
            accentColorRes = R.color.accent_mhrs,
            iconRes = R.drawable.ic_shield_check
        )
    )

    /**
     * 2. SEKME (BANKALAR): Türkiye'de faaliyet gösteren tüm resmi bankalar
     */
    val banks: List<Institution> = listOf(
        // 1. Kamu Mevduat Bankaları
        createBank(
            id = "bank_ziraat",
            name = "Ziraat Bankası",
            subtitle = "Kamu Bankası • ziraatbank.com.tr",
            url = "https://www.ziraatbank.com.tr",
            appPackages = listOf("com.ziraat.ziraatmobil"),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_halkbank",
            name = "Halkbank",
            subtitle = "Kamu Bankası • halkbank.com.tr",
            url = "https://www.halkbank.com.tr",
            appPackages = listOf("com.tmobtech.halkbank", "com.halkbank.mobil"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_vakifbank",
            name = "VakıfBank",
            subtitle = "Kamu Bankası • vakifbank.com.tr",
            url = "https://www.vakifbank.com.tr",
            appPackages = listOf("com.vakifbank.mobile"),
            accentColorRes = R.color.accent_ptt_hgs
        ),

        // 2. Özel ve Yabancı Sermayeli Mevduat Bankaları
        createBank(
            id = "bank_isbank",
            name = "Türkiye İş Bankası",
            subtitle = "İşCep • isbank.com.tr",
            url = "https://www.isbank.com.tr",
            appPackages = listOf("com.pozitron.iscep"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_garanti",
            name = "Garanti BBVA",
            subtitle = "Garanti BBVA Mobil • garantibbva.com.tr",
            url = "https://www.garantibbva.com.tr",
            appPackages = listOf("com.garanti.cepsubesi"),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_akbank",
            name = "Akbank",
            subtitle = "Akbank Mobil • akbank.com",
            url = "https://www.akbank.com",
            appPackages = listOf("com.akbank.android.apps.akbank_direkt"),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_yapikredi",
            name = "Yapı Kredi",
            subtitle = "Yapı Kredi Mobil • yapikredi.com.tr",
            url = "https://www.yapikredi.com.tr",
            appPackages = listOf("com.ykb.android"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_qnb",
            name = "QNB (QNB Finansbank)",
            subtitle = "QNB Mobil • qnb.com.tr",
            url = "https://www.qnb.com.tr",
            appPackages = listOf("com.finansbank.mobile.cepsube"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_enpara",
            name = "Enpara Bank",
            subtitle = "Enpara.com Cep Şubesi • enpara.com",
            url = "https://www.enpara.com",
            appPackages = listOf("com.finansbank.enpara", "com.enpara.sirketim"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_denizbank",
            name = "DenizBank",
            subtitle = "MobilDeniz • denizbank.com",
            url = "https://www.denizbank.com",
            appPackages = listOf("com.tmob.denizbank"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_teb",
            name = "TEB (Türk Ekonomi Bankası)",
            subtitle = "CEPTETEB • teb.com.tr",
            url = "https://www.teb.com.tr",
            appPackages = listOf("com.teb"),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_ing",
            name = "ING Türkiye",
            subtitle = "ING Mobil • ing.com.tr",
            url = "https://www.ing.com.tr",
            appPackages = listOf("com.ingbanktr.ingmobil"),
            accentColorRes = R.color.accent_toki
        ),
        createBank(
            id = "bank_hsbc",
            name = "HSBC Türkiye",
            subtitle = "HSBC Mobil • hsbc.com.tr",
            url = "https://www.hsbc.com.tr",
            appPackages = listOf("tr.com.hsbc.hsbcturkey"),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_fibabanka",
            name = "Fibabanka",
            subtitle = "Fibabanka Mobil • fibabanka.com.tr",
            url = "https://www.fibabanka.com.tr",
            appPackages = listOf("com.fibabanka.mobile"),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_odeabank",
            name = "Odeabank",
            subtitle = "Odea Mobil • odeabank.com.tr",
            url = "https://www.odeabank.com.tr",
            appPackages = listOf("com.magiclick.odeabank"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_sekerbank",
            name = "Şekerbank",
            subtitle = "Şeker Mobil • sekerbank.com.tr",
            url = "https://www.sekerbank.com.tr",
            appPackages = listOf("tr.com.sekerbank.sekermobil"),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_anadolubank",
            name = "Anadolubank",
            subtitle = "Anadolubank Mobil • anadolubank.com.tr",
            url = "https://www.anadolubank.com.tr",
            appPackages = listOf("com.anadolubank.android"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_alternatifbank",
            name = "Alternatif Bank",
            subtitle = "Alternatif Bank Mobil • alternatifbank.com.tr",
            url = "https://www.alternatifbank.com.tr",
            appPackages = listOf("com.alternatifbank.mobil"),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_burgan",
            name = "Burgan Bank (ON Dijital)",
            subtitle = "ON Mobil / Burgan • burgan.com.tr",
            url = "https://www.burgan.com.tr",
            appPackages = listOf("com.burgan.on", "com.burganbank.mobil"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_icbc",
            name = "ICBC Turkey Bank",
            subtitle = "ICBC Turkey Mobil • icbc.com.tr",
            url = "https://www.icbc.com.tr",
            appPackages = listOf("com.icbc.turkey.mobile"),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_turkishbank",
            name = "TurkishBank",
            subtitle = "Resmi TurkishBank • turkishbank.com",
            url = "https://www.turkishbank.com",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_citibank",
            name = "Citibank Türkiye",
            subtitle = "Resmi Citibank A.Ş. • citibank.com.tr",
            url = "https://www.citibank.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_arap_turk",
            name = "A&T Bank (Arap Türk Bankası)",
            subtitle = "Resmi A&T Bank • atbank.com.tr",
            url = "https://www.atbank.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_mhrs
        ),

        // 3. Katılım Bankaları
        createBank(
            id = "bank_ziraat_katilim",
            name = "Ziraat Katılım",
            subtitle = "Kamu Katılım Bankası • ziraatkatilim.com.tr",
            url = "https://www.ziraatkatilim.com.tr",
            appPackages = listOf("tr.com.ziraatkatilim.mobil"),
            accentColorRes = R.color.accent_edevlet
        ),
        createBank(
            id = "bank_vakif_katilim",
            name = "Vakıf Katılım",
            subtitle = "Kamu Katılım Bankası • vakifkatilim.com.tr",
            url = "https://www.vakifkatilim.com.tr",
            appPackages = listOf("tr.com.vakifkatilim.mobil"),
            accentColorRes = R.color.accent_ptt_hgs
        ),
        createBank(
            id = "bank_emlak_katilim",
            name = "Türkiye Emlak Katılım Bankası",
            subtitle = "Kamu Katılım Bankası • emlakkatilim.com.tr",
            url = "https://www.emlakkatilim.com.tr",
            appPackages = listOf("com.emlakkatilim.mobil"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_kuveytturk",
            name = "Kuveyt Türk Katılım Bankası",
            subtitle = "Kuveyt Türk Mobil • kuveytturk.com.tr",
            url = "https://www.kuveytturk.com.tr",
            appPackages = listOf("com.kuveytturk.mobil"),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_turkiyefinans",
            name = "Türkiye Finans Katılım Bankası",
            subtitle = "Türkiye Finans Mobil • turkiyefinans.com.tr",
            url = "https://www.turkiyefinans.com.tr",
            appPackages = listOf("com.tfkb"),
            accentColorRes = R.color.accent_banks
        ),
        createBank(
            id = "bank_albaraka",
            name = "Albaraka Türk Katılım Bankası",
            subtitle = "Albaraka Mobil • albaraka.com.tr",
            url = "https://www.albaraka.com.tr",
            appPackages = listOf("com.albaraka.albarakamobil"),
            accentColorRes = R.color.accent_toki
        ),

        // 4. Dijital Bankalar
        createBank(
            id = "bank_hayat_finans",
            name = "Hayat Finans Katılım Bankası",
            subtitle = "Dijital Katılım Bankası • hayatfinans.com.tr",
            url = "https://www.hayatfinans.com.tr",
            appPackages = listOf("com.hayatfinans.mobile"),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_tombank",
            name = "TOM Bank (Hadi)",
            subtitle = "Dijital Katılım Bankası • tombank.com.tr",
            url = "https://www.tombank.com.tr",
            appPackages = listOf("com.tombank.hadi"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_colendi",
            name = "Colendi Bank",
            subtitle = "Dijital Mevduat Bankası • colendibank.com",
            url = "https://www.colendibank.com",
            appPackages = listOf("com.colendi.bank"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_z_katilim_dijital",
            name = "Ziraat Dinamik Banka",
            subtitle = "Dijital Banka • ziraatdinamik.com.tr",
            url = "https://www.ziraatdinamik.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_edevlet
        ),

        // 5. Kalkınma ve Yatırım Bankaları
        createBank(
            id = "bank_ilbank",
            name = "İller Bankası (İLBANK)",
            subtitle = "Kamu Kalkınma ve Yatırım • ilbank.gov.tr",
            url = "https://www.ilbank.gov.tr",
            appPackages = listOf("tr.gov.ilbank.mobil"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_eximbank",
            name = "Türk Eximbank",
            subtitle = "Türkiye İhracat Kredi Bankası • eximbank.gov.tr",
            url = "https://www.eximbank.gov.tr",
            appPackages = listOf("com.turkeximbank.mobile"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_kalkinma",
            name = "Türkiye Kalkınma ve Yatırım Bankası",
            subtitle = "Kamu Kalkınma Bankası • kalkinma.com.tr",
            url = "https://www.kalkinma.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_tskb",
            name = "TSKB (Türkiye Sınai Kalkınma Bankası)",
            subtitle = "Kalkınma ve Yatırım • tskb.com.tr",
            url = "https://www.tskb.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_aktifbank",
            name = "Aktif Yatırım Bankası (N Kolay)",
            subtitle = "Yatırım Bankası • aktifbank.com.tr",
            url = "https://www.aktifbank.com.tr",
            appPackages = listOf("com.aktifbank.npay"),
            accentColorRes = R.color.accent_enabiz
        ),
        createBank(
            id = "bank_golden_global",
            name = "Golden Global Yatırım Bankası",
            subtitle = "Yatırım Bankası • goldenglobalbank.com.tr",
            url = "https://www.goldenglobalbank.com.tr",
            appPackages = listOf("com.golden.global.mobile"),
            accentColorRes = R.color.accent_ptt_hgs
        ),
        createBank(
            id = "bank_q_yatirim",
            name = "Q Yatırım Bankası",
            subtitle = "Yatırım Bankası • qyatirimbankasi.com.tr",
            url = "https://www.qyatirimbankasi.com.tr",
            appPackages = listOf("com.qyatirimbankasi.mobile"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_nurol",
            name = "Nurol Yatırım Bankası",
            subtitle = "Yatırım Bankası • nurolbank.com.tr",
            url = "https://www.nurolbank.com.tr",
            appPackages = listOf("com.nurolbank.mobile"),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_gsd",
            name = "GSD Yatırım Bankası",
            subtitle = "Yatırım Bankası • gsdbank.com.tr",
            url = "https://www.gsdbank.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_diler",
            name = "Diler Yatırım Bankası",
            subtitle = "Yatırım Bankası • dilerbank.com.tr",
            url = "https://www.dilerbank.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_pasha",
            name = "PASHA Yatırım Bankası",
            subtitle = "Yatırım Bankası • pashabank.com.tr",
            url = "https://www.pashabank.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_mhrs
        ),
        createBank(
            id = "bank_bankpozitif",
            name = "BankPozitif Kredi ve Kalkınma Bankası",
            subtitle = "Yatırım Bankası • bankpozitif.com.tr",
            url = "https://www.bankpozitif.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_toki
        ),
        createBank(
            id = "bank_destekbank",
            name = "Destek Yatırım Bankası",
            subtitle = "Yatırım Bankası • destekbank.com",
            url = "https://www.destekbank.com",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_misyon",
            name = "Misyon Yatırım Bankası",
            subtitle = "Yatırım Bankası • misyon.com",
            url = "https://www.misyon.com",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_tera",
            name = "Tera Yatırım Bankası",
            subtitle = "Yatırım Bankası • terayatirimbankasi.com.tr",
            url = "https://www.terayatirimbankasi.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        ),
        createBank(
            id = "bank_hediye_yatirim",
            name = "Hedef Yatırım Bankası",
            subtitle = "Yatırım Bankası • hedefyatirimbankasi.com.tr",
            url = "https://www.hedefyatirimbankasi.com.tr",
            appPackages = emptyList(),
            accentColorRes = R.color.accent_sgk
        )
    )

    val allItems: List<Institution>
        get() = stateInstitutions + banks + safetyGuides

    private fun createBank(
        id: String,
        name: String,
        subtitle: String,
        url: String,
        appPackages: List<String>,
        @ColorRes accentColorRes: Int
    ): Institution {
        return Institution(
            id = id,
            title = name,
            shortSubtitle = subtitle,
            description = "$name resmi mobil uygulamasına veya resmi internet sitesine arama motorlarındaki sahte reklamlara tıklamadan doğrudan ve güvenli bir şekilde ulaşmanızı sağlar.",
            steps = listOf(
                "Aşağıdaki yeşil güvenlik butonuna veya üstteki banka simgesine dokunun (Telefonunuzda $name resmi uygulaması yüklüyse doğrudan uygulama, yüklü değilse resmi internet sitesi açılır).",
                "Yalnızca kendi müşteri/T.C. kimlik numaranız ve şifrenizle giriş yapın.",
                "Telefonda kendisini banka görevlisi, polis veya savcı olarak tanıtan kişilere asla SMS kodunuzu vermeyin."
            ),
            fraudWarning = "Bankanız sizi arayıp SMS şifresi sormaz. 'Emekli promosyonu kazandınız' veya 'Hesabınız bloke oldu' diyerek gelen SMS linklerine asla tıklamayın.",
            primaryUrl = url,
            appPackages = appPackages,
            openAppButtonText = "$name Uygulamasını Güvenle Aç",
            accentColorRes = accentColorRes,
            iconRes = R.drawable.ic_bank
        )
    }

    fun findById(id: String): Institution? {
        return allItems.find { it.id == id }
    }
}
