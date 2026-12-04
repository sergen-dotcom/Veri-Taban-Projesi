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
| 1.4 | Misafir kaydı | Yeni e-postayla kayıt | 201, token döner; `Kullanici` + `Misafir` kaydı oluşur | Geçti |
| 1.5 | Tekrarlı e-posta | Aynı e-postayla tekrar kayıt | 409, `Bu e-posta zaten kayıtlı` | Geçti |
| 1.6 | Rol kısıtı | Misafir token'ıyla yönetici ucuna istek | 403 | Geçti |

## 2. Rezervasyon

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 2.1 | Boş oda arama | Misafir: tarih aralığı ve oda tipiyle arama (`sp_bos_odalari_listele`) | O tarihlerde rezervasyonu olmayan odalar listelenir | |
| 2.2 | Rezervasyon oluşturma | Misafir: 2.1'deki bir odaya rezervasyon (`sp_rezervasyon_olustur`) | 201; toplam fiyat her gecenin sezon fiyatı toplanarak hesaplanır | |
| 2.3 | **(V)** Çakışan rezervasyon | 2.2'deki oda ve tarihlerle tekrar rezervasyon | 409, `HATA: Seçilen tarihlerde oda rezerve edilmiştir.` | |
| 2.4 | **(V)** Kısmi çakışma | Aynı odaya, 2.2'nin içine taşan tarihlerle rezervasyon | 409, aynı mesaj | |
| 2.5 | Geçersiz tarih | Çıkış tarihi girişten önce olan rezervasyon | 409, `HATA: Çıkış tarihi giriş tarihinden sonra olmalıdır.` | |
| 2.6 | Kapasite aşımı | Standart odaya 5 kişilik rezervasyon | 409, `HATA: Kisi sayisi odanın maksimum kapasitesini aşamaz.` | |
| 2.7 | Geçersiz kampanya kodu | Süresi dolmuş `YAZ2026` koduyla rezervasyon | 409, `HATA: Kampanya kodu geçersiz, süresi dolmuş veya kullanım limiti dolmuş.` | |
| 2.8 | Rezervasyon iptali | Misafir: 2.2'deki rezervasyonu iptal (`sp_rezervasyon_iptal`) | 200; durum `iptal`, iptal politikasına göre ücret döner | |

## 3. Check-in, Ek Hizmet ve Check-out

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 3.1 | **(V)** Check-in | Resepsiyon: bugün girişi olan rezervasyona check-in | 201; oda durumu `dolu` olur (trigger) | |
| 3.2 | Uygunsuz check-in | İptal edilmiş rezervasyona check-in | 409, `HATA: Rezervasyon check-in için uygun değil (iptal/tamamlanmış ya da tarihi gelmemiş).` | |
| 3.3 | Ek hizmet ekleme | Resepsiyon: 3.1'deki konaklamaya 2 adet ek hizmet | 201; hizmet envanterinden stok 2 düşer (trigger) | |
| 3.4 | Yetersiz stok | 500 adet ek hizmet | 409, `HATA: Envanterde yeterli ürün yok.` | |
| 3.5 | Tutar hesaplama | Konaklama tutarı (`sp_konaklama_tutari_hesapla`) | Oda tutarı + hizmet tutarı = toplam | |
| 3.6 | **(V)** Başarısız check-out (ROLLBACK) | Geçersiz ödeme türüyle (`havale`) check-out (`sp_checkout`) | 409, `HATA: Geçersiz ödeme türü. İşlem geri alındı.`; konaklama hâlâ açık, ödeme kaydı yok, oda hâlâ `dolu` | |
| 3.7 | **(V)** Başarılı check-out | `kart` ile check-out | 200; ödeme kaydedilir, oda `temizlikte`, rezervasyon `tamamlandı`, temizlik görevi açılır | |
| 3.8 | Tekrarlı check-out | Aynı konaklamaya tekrar check-out | 409, `HATA: Konaklama bulunamadı veya check-out zaten yapılmış.` | |
| 3.9 | Check-out sonrası hizmet | Kapanmış konaklamaya ek hizmet | 409, `HATA: Check-out yapılmış konaklamaya hizmet eklenemez.` | |
| 3.10 | Puanla ödeme | Puanı olan misafir için puan kullanarak check-out | Ödenen tutar puan kadar azalır, misafirin puanı düşer | |

## 4. İşlem Logu, View'lar ve Rapor

| # | Senaryo | Adımlar | Beklenen | Sonuç |
|---|---|---|---|---|
| 4.1 | **(V)** İşlem logu | 2.2, 2.8 ve 3.7'den sonra `IslemLog` tablosunu sorgula | Rezervasyon INSERT, durum UPDATE ve ödeme INSERT kayıtları vardır | |
| 4.2 | Günlük giriş/çıkış | Resepsiyon: bugünün listesi (`v_bugun_giris_cikis`) | Bugün girişi ve çıkışı olan misafirler listelenir | |
| 4.3 | Oda durumu | Resepsiyon: oda durumları (`v_oda_guncel_durum`) | Her oda için güncel durum ve son temizlik tarihi | |
| 4.4 | Temizlik bitişi | 3.7'de açılan temizlik görevini tamamla | Oda durumu `bos` olur (trigger) | |
| 4.5 | Aylık rapor | Yönetici: ay ve yıl ile rapor (`sp_aylik_doluluk_gelir_raporu`) | Doluluk oranı ve gelir döner | |

## 5. İndeks Performansı

Ölçüm `Data_base/06_index_performans_testi.sql` ile yapılmıştır; sonuçlar README'deki "İndeks Performans Karşılaştırması" tablosundadır.
