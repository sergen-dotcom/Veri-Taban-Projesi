package org.track.data_base_project.repository; // Veritabanı erişim sınıflarının bulunduğu paket.

import lombok.RequiredArgsConstructor; // final alanlar için otomatik constructor oluşturur 
import org.springframework.jdbc.core.ColumnMapRowMapper; // satırı Map'e çevirir
import org.springframework.jdbc.core.ConnectionCallback; // birden fazla JDBC adımını aynı bağlantıda çalıştırır
import org.springframework.jdbc.core.JdbcTemplate; // Doğrudan SQL , CALL prosedür ve VIEW sorguları çalıştırmak için kullanılır
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository; //Springe bu sınıfın veritabanı bileşeni olduğunu bildirir.

import java.sql.CallableStatement; // OUT parametreli prosedür çağrısı
import java.sql.Date; // Java LocalDate tipini SQL DATE tipine dönüştürmek için kullanılır.
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate; //tarih parametreleri için kullanılır.
import java.util.LinkedHashMap;
import java.util.List; // Prosedür ve View lerden dönen satır listelerini tutar
import java.util.Map; //Her bir veritabanı satırını sütun adı

@Repository //saklı prosedürleri  ve görünümleri  çalıştıran özel repository sınıfı
@RequiredArgsConstructor //JdbcTemplate nesnesini constructor üzerinden otomatik enjekte eder
public class StoredProcedureRepository {

    private final JdbcTemplate jdbcTemplate; //Spring Boot un otomatik yapılandırdığı yürütücü

    // DATE -> LocalDate, DATETIME -> LocalDateTime: java.sql.Date JSON'da UTC'ye çevrilip bir gün geri kayıyordu
    private static final RowMapper<Map<String, Object>> SATIR = new ColumnMapRowMapper() {
        @Override
        protected Object getColumnValue(ResultSet rs, int index) throws SQLException {
            Object deger = super.getColumnValue(rs, index);
            if (deger instanceof Date d) return d.toLocalDate();
            if (deger instanceof Timestamp t) return t.toLocalDateTime();
            return deger;
        }
    };

    public List< Map< String, Object >> bosOdalariListele(LocalDate giris, LocalDate cikis, Integer odaTipiId, String olanaklar) {//tarih , oda tipi ve olanak filtresine göre müsait odaları listeler
        String sql = "CALL sp_bos_odalari_listele(?, ?, ?, ?)"; // 04_procedures.sql içindeki prosedür çağrısı.
        return jdbcTemplate.query(sql, SATIR, Date.valueOf(giris), Date.valueOf(cikis), odaTipiId, olanaklar); // Müsait odaları döner.
    }

    // OUT parametreleri aynı bağlantıda okunur; @değişken + ayrı SELECT havuzdan farklı bağlantıya düşüp NULL/başkasının sonucunu okuyabiliyordu
    public Map<String, Object> fiyatTeklifiAl(Integer odaId, LocalDate giris, LocalDate cikis, Integer misafirId, String kampanyaKodu) {//Erken rezervasyon , uzun konaklama, sadakat ve kampanya indirimlerini hesaplar.
        return jdbcTemplate.execute((ConnectionCallback<Map<String, Object>>) baglanti -> {
            try (CallableStatement cs = baglanti.prepareCall("{CALL sp_fiyat_teklifi(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
                cs.setObject(1, odaId);
                cs.setDate(2, Date.valueOf(giris));
                cs.setDate(3, Date.valueOf(cikis));
                cs.setObject(4, misafirId);
                cs.setString(5, kampanyaKodu);
                cs.registerOutParameter(6, Types.DECIMAL);
                cs.registerOutParameter(7, Types.DECIMAL);
                cs.registerOutParameter(8, Types.DECIMAL);
                cs.registerOutParameter(9, Types.INTEGER);
                for (int i = 10; i <= 13; i++) cs.registerOutParameter(i, Types.DECIMAL); // indirim kırılımı
                cs.execute();
                Map<String, Object> sonuc = new LinkedHashMap<>(); // kampanyaId NULL olabilir, Map.of kabul etmez
                sonuc.put("hamFiyat", cs.getBigDecimal(6));
                sonuc.put("indirimOrani", cs.getBigDecimal(7)); // toplam, en fazla %50
                sonuc.put("toplamFiyat", cs.getBigDecimal(8));
                sonuc.put("kampanyaId", cs.getObject(9));
                Map<String, Object> indirimler = new LinkedHashMap<>(); // yüzde olarak tek tek indirimler
                indirimler.put("erkenRezervasyon", cs.getBigDecimal(10));
                indirimler.put("uzunKonaklama", cs.getBigDecimal(11));
                indirimler.put("sadakat", cs.getBigDecimal(12));
                indirimler.put("kampanya", cs.getBigDecimal(13));
                sonuc.put("indirimler", indirimler);
                return sonuc;
            }
        });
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
        return jdbcTemplate.execute((ConnectionCallback<Map<String, Object>>) baglanti -> { // OUT parametreleri aynı bağlantıda okunur
            try (CallableStatement cs = baglanti.prepareCall("{CALL sp_konaklama_tutari_hesapla(?, ?, ?, ?)}")) {
                cs.setInt(1, konaklamaId);
                cs.registerOutParameter(2, Types.DECIMAL);
                cs.registerOutParameter(3, Types.DECIMAL);
                cs.registerOutParameter(4, Types.DECIMAL);
                cs.execute();
                Map<String, Object> sonuc = new LinkedHashMap<>();
                sonuc.put("odaTutari", cs.getBigDecimal(2));
                sonuc.put("hizmetTutari", cs.getBigDecimal(3));
                sonuc.put("toplamTutar", cs.getBigDecimal(4));
                return sonuc;
            }
        });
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
        return jdbcTemplate.query("SELECT * FROM v_bugun_giris_cikis", SATIR); //Bugün girişi/çıkışı olan misafirler
    }

    public List< Map< String, Object >> odaGuncelDurumListesi() {//odaların anlık durumu ve son temizlik zamanlarını çeker
        return jdbcTemplate.query("SELECT * FROM v_oda_guncel_durum ORDER BY oda_no", SATIR); //Oda numarasına göre sıralı döner
    }

    public Map<String, Object> misafirPuanBilgisi(Integer misafirId) {//tek misafirin puanı, sadakat seviyesi ve seviyenin indirim oranı
        return jdbcTemplate.queryForMap("SELECT toplam_puan, seviye, indirim_orani FROM v_misafir_sadakat WHERE misafir_id = ?", misafirId);
    }

    public List< Map< String, Object >> misafirSadakatListesi() {//misafirlerin sadakat seviyelerini çeker.
        return jdbcTemplate.query("SELECT * FROM v_misafir_sadakat ORDER BY toplam_puan DESC", SATIR); // Puana göre sıralı döner.
    }
}
