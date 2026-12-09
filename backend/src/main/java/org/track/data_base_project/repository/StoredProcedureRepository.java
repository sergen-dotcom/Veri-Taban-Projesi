package org.track.data_base_project.repository; // Veritabanı erişim sınıflarının bulunduğu paket.

import lombok.RequiredArgsConstructor; // final alanlar için otomatik constructor oluşturur 
import org.springframework.jdbc.core.JdbcTemplate; // Doğrudan SQL , CALL prosedür ve VIEW sorguları çalıştırmak için kullanılır
import org.springframework.stereotype.Repository; //Springe bu sınıfın veritabanı bileşeni olduğunu bildirir.

import java.sql.Date; // Java LocalDate tipini SQL DATE tipine dönüştürmek için kullanılır.
import java.time.LocalDate; //tarih parametreleri için kullanılır.
import java.util.List; // Prosedür ve View lerden dönen satır listelerini tutar
import java.util.Map; //Her bir veritabanı satırını sütun adı 

@Repository //saklı prosedürleri  ve görünümleri  çalıştıran özel repository sınıfı
@RequiredArgsConstructor //JdbcTemplate nesnesini constructor üzerinden otomatik enjekte eder
public class StoredProcedureRepository {

    private final JdbcTemplate jdbcTemplate; //Spring Boot un otomatik yapılandırdığı yürütücü

    public List< Map< String, Object >> bosOdalariListele(LocalDate giris, LocalDate cikis, Integer odaTipiId, String olanaklar) {//tarih , oda tipi ve olanak filtresine göre müsait odaları listeler
        String sql = "CALL sp_bos_odalari_listele(?, ?, ?, ?)"; // 04_procedures.sql içindeki prosedür çağrısı.
        return jdbcTemplate.queryForList(sql, Date.valueOf(giris), Date.valueOf(cikis), odaTipiId, olanaklar); // Müsait odaları döner.
    }

    public Map<String, Object> fiyatTeklifiAl(Integer odaId, LocalDate giris, LocalDate cikis, Integer misafirId, String kampanyaKodu) {//Erken rezervasyon , uzun konaklama, sadakat ve kampanya indirimlerini hesaplar.
        jdbcTemplate.update("CALL sp_fiyat_teklifi(?, ?, ?, ?, ?, @ham, @oran, @toplam, @kampanya)", //OUT parametrelerini doldurur
            odaId, Date.valueOf(giris), Date.valueOf(cikis), misafirId, kampanyaKodu);
        return jdbcTemplate.queryForMap( // Oturum değişkenlerinden hesaplanan sonuçları okur
            "SELECT @ham AS hamFiyat, @oran AS indirimOrani, @toplam AS toplamFiyat, @kampanya AS kampanyaId");
    }

    public Map<String, Object> rezervasyonOlustur(Integer misafirId, Integer odaId, LocalDate giris, LocalDate cikis, Integer kisiSayisi, String kampanyaKodu) {//Odayı kilitleyerek çakışmasız rezervasyon oluşturur.
        String sql = "CALL sp_rezervasyon_olustur(?, ?, ?, ?, ?, ?)"; // Veritabanı transaction'ı içinde rezervasyonu açar.
        return jdbcTemplate.queryForMap(sql, misafirId, odaId, Date.valueOf(giris), Date.valueOf(cikis), kisiSayisi, kampanyaKodu);
    }

    public Map<String, Object> rezervasyonIptalEt(Integer rezervasyonId) {//İptal politikasına göre kesinti tutarını hesaplar ve kampanya hakkını iade eder
        String sql = "CALL sp_rezervasyon_iptal(?)"; // İptal ücreti ve kalan gün bilgisini döndürür.
        return jdbcTemplate.queryForMap(sql, rezervasyonId);
    }

    public Map<String, Object> konaklamaTutariHesapla(Integer konaklamaId) {//aktif konaklamanın anlık oda + ek hizmet toplamını getirir
        jdbcTemplate.update("CALL sp_konaklama_tutari_hesapla(?, @oda, @hizmet, @toplam)", konaklamaId); // OUT değişkenlerini hesaplar.
        return jdbcTemplate.queryForMap( // hesaplanan tutarları Map olarak döndürür.
            "SELECT @oda AS odaTutari, @hizmet AS hizmetTutari, @toplam AS toplamTutar");
    }

    public Map<String, Object> checkoutYap(Integer konaklamaId, String odemeTuru, Integer kullanilacakPuan) {//konaklamayı kapatır , puan düşer , ödemeyi alır , odayı temizliğe çeker 
        String sql = "CALL sp_checkout(?, ?, ?)"; //Hata durumunda tüm adımlar veritabanında ROLLBACK edilir
        return jdbcTemplate.queryForMap(sql, konaklamaId, odemeTuru, kullanilacakPuan != null ? kullanilacakPuan : 0);
    }

    public Map<String, Object> aylikDolulukGelirRaporu(Integer yil, Integer ay) {//İstenen yıl ve ay için doluluk yüzdesi ile toplam geliri hesaplar.
        String sql = "CALL sp_aylik_doluluk_gelir_raporu(?, ?)"; // doluluk oranı ve toplam gelir satırını döndürür
        return jdbcTemplate.queryForMap(sql, yil, ay);
    }

    public List< Map< String, Object >> bugunGirisCikisListesi() {//resepsiyonun günlük hareket listesini çeker
        return jdbcTemplate.queryForList("SELECT * FROM v_bugun_giris_cikis"); //Bugün girişi/çıkışı olan misafirler
    }

    public List< Map< String, Object >> odaGuncelDurumListesi() {//odaların anlık durumu ve son temizlik zamanlarını çeker
        return jdbcTemplate.queryForList("SELECT * FROM v_oda_guncel_durum ORDER BY oda_no"); //Oda numarasına göre sıralı döner
    }

    public List< Map< String, Object >> misafirSadakatListesi() {//misafirlerin sadakat seviyelerini çeker.
        return jdbcTemplate.queryForList("SELECT * FROM v_misafir_sadakat ORDER BY toplam_puan DESC"); // Puana göre sıralı döner.
    }
}
