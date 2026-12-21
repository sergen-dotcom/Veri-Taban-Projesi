# Test Senaryoları

Senaryolar Postman koleksiyonundaki isteklerle birebir eşleşir. **(V)** işaretliler videoda gösterilecektir.
Trigger/prosedür hataları (`SQLSTATE 45000`) API'den **409** ve `message` alanında veritabanının hata metniyle döner.

Test hesapları (şifre: `password`): yönetici `ahmet.celik@otel.com`, resepsiyon `selin.aksoy@otel.com`, misafir `ayse.demir@gmail.com`

## 1. Kimlik Doğrulama ve Yetkilendirme

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 1.1 | Başarılı giriş | Doğru e-posta ve şifreyle giriş | 200, token ve rol döner | Geçti |
| 1.2 | Hatalı şifre | Yanlış şifreyle giriş | 401, `E-posta veya şifre hatalı` | Geçti |
| 1.3 | Token'sız istek | Token olmadan korumalı bir uca istek | 401 | Geçti |
| 1.4 | Misafir kaydı | Yeni e-postayla kayıt | 201, token yerine onay mesajı döner; `Kullanici` (`eposta_onayli` = 0, `onay_kodu` dolu) + `Misafir` oluşur, "Hesabınız oluşturuldu" e-postası onay linkiyle gider | Geçti |
| 1.5 | Tekrarlı e-posta | Aynı e-postayla tekrar kayıt | 409, `Bu e-posta zaten kayıtlı` | Geçti |
| 1.6 | Rol kısıtı | Misafir token'ıyla yönetici ucuna istek | 403 | Geçti |
| 1.7 | Onaylanmamış hesapla giriş | 1.4'teki hesapla, linke tıklamadan giriş | 403, `E-posta adresinizi onaylamadan giriş yapamazsınız` (şifre yanlışsa yine 401) | Geçti |
| 1.8 | Geçersiz onay linki | `GET /api/auth/onay?kod=yanlis-kod` | 404, `Onay linki geçersiz veya daha önce kullanılmış` | Geçti |
| 1.9 | Hesap onayı | E-postadaki linke tıkla, sonra giriş yap | 200; `eposta_onayli` = 1, kod silinir, giriş token döner; aynı link ikinci kez 404 | Geçti |
| 1.10 | KVKK onayı olmadan kayıt | Kayıtta `kvkkOnay` = false veya hiç gönderilmez | 400; `Kullanici` ve `Misafir` oluşmaz. Onaylı kayıtta onay anı `Misafir.kvkk_onay_zamani`'na yazılır | Geçti |

## 2. Rezervasyon

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 2.1 | Boş oda arama | Misafir: tarih aralığı ve oda tipiyle arama (`sp_bos_odalari_listele`) | O tarihlerde rezervasyonu olmayan odalar listelenir | Geçti (uygun 3 oda listelendi) |
| 2.2 | Rezervasyon oluşturma | Misafir: 2.1'deki bir odaya rezervasyon (`sp_rezervasyon_olustur`) | 201; toplam fiyat her gecenin sezon fiyatı toplanarak hesaplanır | Geçti (1500 + 2100 + 2100 = 5700 TL) |
| 2.3 | **(V)** Çakışan rezervasyon | 2.2'deki oda ve tarihlerle tekrar rezervasyon | 409, `HATA: Seçilen tarihlerde oda rezerve edilmiştir.` | Geçti |
| 2.4 | **(V)** Kısmi çakışma | Aynı odaya, 2.2'nin içine taşan tarihlerle rezervasyon | 409, aynı mesaj | Geçti |
| 2.5 | Geçersiz tarih | Çıkış tarihi girişten önce olan rezervasyon | 409, `HATA: Çıkış tarihi giriş tarihinden sonra olmalıdır.` | Geçti |
| 2.6 | Kapasite aşımı | Standart odaya 5 kişilik rezervasyon | 409, `HATA: Kisi sayisi odanın maksimum kapasitesini aşamaz.` | Geçti |
| 2.7 | Geçersiz kampanya kodu | Süresi dolmuş `YAZ2026` koduyla rezervasyon | 409, `HATA: Kampanya kodu geçersiz, süresi dolmuş veya kullanım limiti dolmuş.` | Geçti |
| 2.8 | Rezervasyon iptali | Misafir: 2.2'deki rezervasyonu iptal (`sp_rezervasyon_iptal`) | 200; durum `iptal`, iptal politikasına göre ücret döner | Geçti (9 gün kala ücretsiz, 5 gün kala %50) |
| 2.9 | Online rezervasyon direkt onaylı | Misafir: yeni rezervasyon oluştur | 201; durum resepsiyon onayı beklemeden `onaylı` | Geçti |
| 2.10 | Fiyat teklifinde indirim kırılımı | Platin misafir: 70 gün sonrası için 7 gece, `KTU2026` kodlu fiyat teklifi | İndirimler ayrı ayrı döner, toplam %50 sınırına takılır | Geçti (erken %15 + uzun %10 + sadakat %15 + kampanya %10 = %50; 10500 → 5250 TL) |
| 2.11 | Misafir kendi puanı | Misafir: `GET /api/misafir/puan` | Toplam puan, sadakat seviyesi ve seviyenin indirim oranı döner | Geçti (6161 puan, Platin, %15) |
| 2.12 | Yetkisiz puan sorgusu | Resepsiyon token'ıyla misafir puanı | 403 | Geçti |
| 2.13 | Rezervasyon e-postası | Misafir: online rezervasyon | Misafire rezervasyon no, oda, tarihler, kişi, indirim ve toplam tutarı içeren "Rezervasyonunuz onaylandı" e-postası gider | Geçti |
| 2.14 | E-posta gönderilemezse | Mail sunucusuna ulaşılamıyorken rezervasyon | Rezervasyon yine oluşur (201), hata sadece loga yazılır (e-posta adresi maskeli, ör. `a***@gmail.com`) | Geçti |
| 2.15 | Kendi kişisel verileri (KVKK) | Misafir: `GET /api/misafir/bilgilerim` | 200; ad, soyad, e-posta, telefon, doğum tarihi, TC/pasaport, puan ve KVKK onay zamanı döner; şifre dönmez | Geçti |
| 2.16 | Yetkisiz bilgi sorgusu | Resepsiyon token'ıyla `GET /api/misafir/bilgilerim` | 403 | Geçti |

## 3. Check-in, Ek Hizmet ve Check-out

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 3.1 | **(V)** Check-in | Resepsiyon: bugün girişi olan rezervasyona check-in | 201; oda durumu `dolu` olur (trigger) | Geçti |
| 3.2 | Uygunsuz check-in | İptal edilmiş rezervasyona check-in | 409, `HATA: Rezervasyon check-in için uygun değil (iptal/tamamlanmış ya da tarihi gelmemiş).` | Geçti |
| 3.3 | Ek hizmet ekleme | Resepsiyon: 3.1'deki konaklamaya 2 adet ek hizmet | 201; hizmet envanterinden stok 2 düşer (trigger) | Geçti (stok 150 → 148) |
| 3.4 | Yetersiz stok | 500 adet ek hizmet | 409, `HATA: Envanterde yeterli ürün yok.` | Geçti (stok değişmedi) |
| 3.5 | Tutar hesaplama | Konaklama tutarı (`sp_konaklama_tutari_hesapla`) | Oda tutarı + hizmet tutarı = toplam | Geçti (4500 + 70 = 4570 TL) |
| 3.6 | **(V)** Başarısız check-out (ROLLBACK) | Geçersiz ödeme türüyle (`havale`) check-out (`sp_checkout`) | 409, `HATA: Geçersiz ödeme türü. İşlem geri alındı.`; konaklama hâlâ açık, ödeme kaydı yok, oda hâlâ `dolu` | Geçti (konaklama açık, ödeme yok, oda `dolu`) |
| 3.7 | **(V)** Başarılı check-out | `kart` ile check-out | 200; ödeme kaydedilir, oda `temizlikte`, rezervasyon `tamamlandı`, temizlik görevi açılır | Geçti (4570 TL ödeme) |
| 3.8 | Tekrarlı check-out | Aynı konaklamaya tekrar check-out | 409, `HATA: Konaklama bulunamadı veya check-out zaten yapılmış.` | Geçti |
| 3.9 | Check-out sonrası hizmet | Kapanmış konaklamaya ek hizmet | 409, `HATA: Check-out yapılmış konaklamaya hizmet eklenemez.` | Geçti |
| 3.10 | Puanla ödeme | Puanı olan misafir için puan kullanarak check-out | Ödenen tutar puan kadar azalır, misafirin puanı düşer | Geçti (38750 − 100 = 38650 TL; 100 puan düştü, ödemeden 773 puan kazanıldı) |
| 3.11 | Yüz yüze misafir kaydı | Resepsiyon: `POST /api/resepsiyon/misafirler` | 201; `Kullanici` (rol misafir) ve `Misafir` birlikte eklenir, yanıtta şifre yok | Geçti |
| 3.12 | Tekrarlı misafir kaydı | Aynı e-postayla tekrar kayıt | 409, `Bu e-posta zaten kayıtlı` | Geçti |
| 3.13 | Misafir listesi | Resepsiyon: `GET /api/resepsiyon/misafirler` | Tüm misafirler döner, yeni misafir listede | Geçti |
| 3.14 | Resepsiyon boş oda arama | Resepsiyon: `GET /api/resepsiyon/odalar/bos` (bugün, 2 gece) | Müsait odalar listelenir | Geçti |
| 3.15 | Yüz yüze rezervasyon | Resepsiyon: 3.11'deki misafire rezervasyon (`sp_rezervasyon_olustur`) | 201; rezervasyon o misafir adına, durum `onaylı` | Geçti |
| 3.16 | Olmayan misafire rezervasyon | Resepsiyon: misafir id 99999 | 404, `Misafir bulunamadı` | Geçti |
| 3.17 | Yetkisiz misafir kaydı | Misafir token'ıyla resepsiyon misafir kaydı | 403 | Geçti |
| 3.18 | Tutarda puan bilgisi (puansız) | 3.15'teki rezervasyona check-in, tutar | `misafirPuani` 0, `kullanilabilirPuan` 0 | Geçti |
| 3.19 | Tutarda puan bilgisi | Puanı olan misafirin açık konaklaması, tutar | `misafirPuani` misafirin puanı, `kullanilabilirPuan` = puan ile tutarın küçüğü (1 puan = 1 TL); misafir kullanmak isterse check-out'ta `kullanilacakPuan` gönderilir | Geçti (7960 TL, 80 puan, 80 kullanılabilir) |
| 3.20 | Yüz yüze kayıtta e-posta | 3.11 gibi resepsiyon misafir kaydeder | Misafire onay linkli "Hesabınız oluşturuldu" e-postası gider | Geçti |
| 3.21 | Yüz yüze rezervasyonda e-posta | 3.15 gibi resepsiyon rezervasyon açar | Misafire "Rezervasyonunuz onaylandı" e-postası gider | Geçti |
| 3.22 | Resepsiyon kendi bilgileri (KVKK) | Resepsiyon: `GET /api/resepsiyon/bilgilerim` | 200; ad, soyad, e-posta, rol, görev ve işe giriş tarihi döner; şifre dönmez | Geçti |
| 3.23 | Yönetici kendi bilgileri (KVKK) | Yönetici: `GET /api/resepsiyon/bilgilerim` | 200; yöneticinin kendi personel bilgileri döner | Geçti |
| 3.24 | Misafir personel bilgisi isteyemez | Misafir token'ıyla `GET /api/resepsiyon/bilgilerim` | 403 | Geçti |

## 4. İşlem Logu, View'lar ve Rapor

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 4.1 | **(V)** İşlem logu | 2.2, 2.8 ve 3.7'den sonra `IslemLog` tablosunu sorgula | Rezervasyon INSERT, durum UPDATE ve ödeme INSERT kayıtları vardır | Geçti |
| 4.2 | Günlük giriş/çıkış | Resepsiyon: bugünün listesi (`v_bugun_giris_cikis`) | Bugün girişi ve çıkışı olan misafirler listelenir | Geçti (1 giriş, 1 çıkış) |
| 4.3 | Oda durumu | Resepsiyon: oda durumları (`v_oda_guncel_durum`) | Her oda için güncel durum ve son temizlik tarihi | Geçti (25 oda) |
| 4.4 | Temizlik bitişi | 3.7'de açılan temizlik görevini tamamla | Oda durumu `bos` olur (trigger) | Geçti |
| 4.5 | Aylık rapor | Yönetici: ay ve yıl ile rapor (`sp_aylik_doluluk_gelir_raporu`) | Doluluk oranı ve gelir döner | Geçti (Aralık 2026: doluluk %7,61, gelir 43.220 TL) |

## 5. İndeks Performansı

Ölçüm `Data_base/06_index_performans_testi.sql` ile yapılmıştır; sonuçlar README'deki "İndeks Performans Karşılaştırması" tablosundadır.

## 6. Yönetici İşlemleri (CRUD)

6.1, 6.2, 6.3 ve 6.7 beş kaynağın hepsinde denenmiştir: oda tipi, oda, sezon fiyatı, ek hizmet, personel.

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 6.1 | Listeleme (GET) | Yönetici: kayıtları listele | 200; tüm kayıtlar gelir, personelde şifre alanı yoktur | Geçti |
| 6.2 | Ekleme (POST) | Yeni kayıt ekle | 201; kayıt veritabanına yazılır | Geçti |
| 6.3 | Güncelleme (PUT) | 6.2'deki kaydı değiştir | 200; yeni değerler veritabanına yazılır | Geçti |
| 6.4 | Aynı oda numarası | Var olan oda numarasıyla oda ekle | 409, `Bu değerle bir kayıt zaten var` | Geçti |
| 6.5 | Odayı elle `dolu` yapma | Odanın durumunu `dolu` olarak güncelle | 409, `Odanın 'dolu' durumu sadece check-in ve check-out ile değişir` | Geçti |
| 6.6 | Çakışan sezon fiyatı | Aynı oda tipine çakışan tarihlerle fiyat ekle | 409, `Bu oda tipinin aynı tarihlerde başka bir sezon fiyatı var` | Geçti |
| 6.7 | Silme (DELETE) | 6.2'deki kaydı sil | 204; kayıt veritabanından silinir | Geçti |
| 6.8 | Kullanılan kaydı silme | Rezervasyonu olan odayı sil | 409, `Bu kayıt başka kayıtlarda kullanıldığı için silinemez` | Geçti |
| 6.9 | Kendi hesabını silme | Yönetici kendi personel kaydını siler | 409, `Kendi hesabınızı silemezsiniz` | Geçti |
| 6.10 | Yetkisiz silme | Resepsiyon token'ıyla oda sil | 403 | Geçti |
