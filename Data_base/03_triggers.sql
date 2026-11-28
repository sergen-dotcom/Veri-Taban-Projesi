USE hotel_management;

DELIMITER //

DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_insert//
CREATE TRIGGER trg_rezervasyon_cakisma_insert
    BEFORE INSERT ON Rezervasyon
    FOR EACH ROW
BEGIN
    DECLARE cakisma_sayisi INT DEFAULT 0;

    IF NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Çıkış tarihi giriş tarihinden sonra olmalıdır.';
    END IF;

    SELECT COUNT(*) INTO cakisma_sayisi
    FROM Rezervasyon
    WHERE oda_id = NEW.oda_id
      AND durum != 'iptal'
      AND NEW.giris_tarihi < cikis_tarihi
      AND NEW.cikis_tarihi > giris_tarihi;

    IF cakisma_sayisi > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Seçilen tarihlerde oda rezerve edilmiştir.';
    END IF;
END //
  -- Çakışan tarihli rezervasyonları ve çıkış <= giriş mantıksızlığını engeller.


DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_update//
CREATE TRIGGER trg_rezervasyon_cakisma_update
    BEFORE UPDATE ON Rezervasyon
    FOR EACH ROW
BEGIN
    DECLARE cakisma_sayisi INT DEFAULT 0;

    IF NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Çıkış tarihi giriş tarihinden sonra olmalıdır.';
    END IF;

    SELECT COUNT(*) INTO cakisma_sayisi
    FROM Rezervasyon
    WHERE oda_id = NEW.oda_id
      AND id != NEW.id
      AND durum != 'iptal'
      AND NEW.giris_tarihi < cikis_tarihi
      AND NEW.cikis_tarihi > giris_tarihi;

    IF cakisma_sayisi > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Seçilen tarihlerde oda rezerve edilmiştir.';
    END IF;
END //
-- Rezervasyon güncellemelerinde tarih çakışmalarını engeller.

DROP TRIGGER IF EXISTS trg_checkin_oda_dolu//
CREATE TRIGGER trg_checkin_oda_dolu
    AFTER INSERT ON Konaklama
    FOR EACH ROW
BEGIN
    DECLARE v_oda_id INT;

    IF NEW.gercek_cikis IS NULL THEN
        SELECT oda_id INTO v_oda_id
        FROM Rezervasyon
        WHERE id = NEW.rezervasyon_id;

        UPDATE Oda
        SET durum = 'dolu'
        WHERE id = v_oda_id;
    END IF;
END //
-- Check-in yapıldığında odayı otomatik 'dolu' durumuna geçirir.



DROP TRIGGER IF EXISTS trg_checkout_oda_temizlik//
CREATE TRIGGER trg_checkout_oda_temizlik
    AFTER UPDATE ON Konaklama
    FOR EACH ROW
BEGIN
    DECLARE v_oda_id INT;

    IF OLD.gercek_cikis IS NULL AND NEW.gercek_cikis IS NOT NULL THEN
        SELECT oda_id INTO v_oda_id
        FROM Rezervasyon
        WHERE id = NEW.rezervasyon_id;

        UPDATE Oda
        SET durum = 'temizlikte'
        WHERE id = v_oda_id;

        INSERT INTO TemizlikGorevleri (oda_id, personel_id, oncelik, durum, atama_zamani)
        VALUES (v_oda_id, NULL, 'Acil', 'Beklemede', NOW());
    END IF;
END //
-- Check-out anında odayı 'temizlikte' yapar ve TemizlikGorevleri tablosuna 'Acil' görev açar.



DROP TRIGGER IF EXISTS trg_rezervasyon_islem_log//
CREATE TRIGGER trg_rezervasyon_islem_log
    AFTER UPDATE ON Rezervasyon
    FOR EACH ROW
BEGIN
    IF OLD.durum != NEW.durum THEN
        INSERT INTO IslemLog (tablo_adi, islem_turu, eski_deger, yeni_deger, zaman_damgasi)
        VALUES (
                   'Rezervasyon',
                   'UPDATE',
                   CONCAT('ID: ', OLD.id, ' | Oda: ', OLD.oda_id, ' | ', OLD.giris_tarihi, ' - ', OLD.cikis_tarihi, ' | Durum: ', OLD.durum),
                   CONCAT('ID: ', NEW.id, ' | Oda: ', NEW.oda_id, ' | ', NEW.giris_tarihi, ' - ', NEW.cikis_tarihi, ' | Durum: ', NEW.durum),
                   NOW()
               );
    END IF;
END //
-- Rezervasyon durum değişikliklerini (onay, iptal, tamamlanma) eski ve yeni değerleriyle IslemLog tablosuna kaydeder.

DROP TRIGGER IF EXISTS trg_hizmet_stok_dusumu//
CREATE TRIGGER trg_hizmet_stok_dusumu
    BEFORE INSERT ON KonaklamaHizmeti
    FOR EACH ROW
BEGIN
    DECLARE v_mevcut_stok INT DEFAULT NULL;

    IF EXISTS (SELECT 1 FROM Konaklama WHERE id = NEW.konaklama_id AND gercek_cikis IS NOT NULL) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Check-out yapılmış konaklamaya hizmet eklenemez.';
    END IF;

    SELECT stok_miktari INTO v_mevcut_stok
    FROM HizmetEnvanter
    WHERE hizmet_id = NEW.ek_hizmet_id;

    IF v_mevcut_stok IS NOT NULL THEN
        IF v_mevcut_stok < NEW.adet THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'HATA: Envanterde yeterli ürün yok.';
        ELSE
            UPDATE HizmetEnvanter
            SET stok_miktari = stok_miktari - NEW.adet
            WHERE hizmet_id = NEW.ek_hizmet_id;
        END IF;
    END IF;
END //
-- Kapanmış konaklamaya hizmet eklenmesini engeller. Fiziksel ürün siparişlerinde envanterden stok düşer; yetersiz stokta işlemi engeller.

DROP TRIGGER IF EXISTS trg_misafir_puan_artir//
CREATE TRIGGER trg_misafir_puan_artir
    AFTER INSERT ON Odeme
    FOR EACH ROW
BEGIN
    DECLARE v_misafir_id INT;
    DECLARE v_eklenecek_puan INT;

    SELECT r.misafir_id INTO v_misafir_id
    FROM Konaklama k
             JOIN Rezervasyon r ON k.rezervasyon_id = r.id
    WHERE k.id = NEW.konaklama_id;

    SET v_eklenecek_puan = FLOOR(NEW.tutar * 0.02);

    IF v_misafir_id IS NOT NULL AND v_eklenecek_puan > 0 THEN
        UPDATE Misafir
        SET toplam_puan = toplam_puan + v_eklenecek_puan
        WHERE id = v_misafir_id;
    END IF;
END //
-- Tahsil edilen ödeme tutarının %2'sini misafirin toplam_puan bakiyesine ekler.


DROP TRIGGER IF EXISTS trg_misafir_puan_kontrol_ve_log//
CREATE TRIGGER trg_misafir_puan_kontrol_ve_log
    BEFORE UPDATE ON Misafir
    FOR EACH ROW
BEGIN
    IF NEW.toplam_puan < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Yetersiz puan.';
    END IF;

    IF NEW.toplam_puan < OLD.toplam_puan THEN
        INSERT INTO IslemLog (tablo_adi, islem_turu, eski_deger, yeni_deger, zaman_damgasi)
        VALUES (
                   'Misafir',
                   'UPDATE',
                   CONCAT('Misafir ID: ', OLD.id, ' | Önceki Puan: ', OLD.toplam_puan),
                   CONCAT('Harcanan Puan: ', (OLD.toplam_puan - NEW.toplam_puan), ' | Kalan Puan: ', NEW.toplam_puan),
                   NOW()
               );
    END IF;
END //
-- Puan bakiyesinin sıfırın altına düşmesini engeller ve harcanan puanları IslemLog'a yazar.


DROP TRIGGER IF EXISTS trg_rezervasyon_kapasite_kontrol//
CREATE TRIGGER trg_rezervasyon_kapasite_kontrol
    BEFORE INSERT ON Rezervasyon
    FOR EACH ROW
BEGIN
    DECLARE v_kapasite INT DEFAULT 0;

    SELECT ot.kapasite INTO v_kapasite
    FROM Oda o
             JOIN OdaTipi ot ON o.oda_tipi_id = ot.id
    WHERE o.id = NEW.oda_id;

    IF NEW.kisi_sayisi > v_kapasite THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Kisi sayisi odanın maksimum kapasitesini aşamaz.';
    END IF;
END //
-- Odanın maksimum kişi kapasitesini aşan rezervasyon denemelerini engeller.


DROP TRIGGER IF EXISTS trg_temizlik_bitti_oda_bos//
CREATE TRIGGER trg_temizlik_bitti_oda_bos
    AFTER UPDATE ON TemizlikGorevleri
    FOR EACH ROW
BEGIN
    IF OLD.durum != 'Tamamlandı' AND NEW.durum = 'Tamamlandı' THEN
        UPDATE Oda
        SET durum = 'bos'
        WHERE id = NEW.oda_id;
    END IF;
END //
-- Temizlik görevi tamamlandığında odayı otomatik 'bos' durumuna çekerek satışa açar.


DROP TRIGGER IF EXISTS trg_odeme_ekleme_log//
CREATE TRIGGER trg_odeme_ekleme_log
    AFTER INSERT ON Odeme
    FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_turu, eski_deger, yeni_deger, zaman_damgasi)
    VALUES (
               'Odeme',
               'INSERT',
               NULL,
               CONCAT('ID: ', NEW.id, ' | Konaklama ID: ', NEW.konaklama_id, ' | Tutar: ', NEW.tutar, ' | Tür: ', NEW.odeme_turu),
               NOW()
           );
END //
-- Alınan her ödemeyi IslemLog tablosuna kaydeder. (Odeme tablosunda AFTER INSERT olarak trg_misafir_puan_artir da var, MySQL 8 aynı olaya birden fazla trigger'a izin veriyor.)


DROP TRIGGER IF EXISTS trg_kampanya_kullanim//
CREATE TRIGGER trg_kampanya_kullanim
    BEFORE INSERT ON Rezervasyon
    FOR EACH ROW
BEGIN
    IF NEW.kampanya_id IS NOT NULL THEN
        UPDATE Kampanya
        SET kullanim_sayisi = kullanim_sayisi + 1
        WHERE id = NEW.kampanya_id
          AND CURDATE() BETWEEN baslangic_tarihi AND bitis_tarihi
          AND kullanim_sayisi < kullanim_limiti;

        IF ROW_COUNT() = 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'HATA: Kampanya kodu geçersiz, süresi dolmuş veya kullanım limiti dolmuş.';
        END IF;
    END IF;
END //
-- Kampanya kodu kullanılan rezervasyonlarda kodun geçerli olduğunu kontrol eder ve kullanım sayısını 1 artırır.
-- Kontrol ve artırma tek UPDATE ile yapılıyor: koşullar sağlanmazsa hiçbir satır güncellenmez (ROW_COUNT() = 0) ve rezervasyon engellenir.


DROP TRIGGER IF EXISTS trg_checkin_kontrol//
CREATE TRIGGER trg_checkin_kontrol
    BEFORE INSERT ON Konaklama
    FOR EACH ROW
BEGIN
    IF NEW.gercek_cikis IS NULL AND NOT EXISTS (
        SELECT 1 FROM Rezervasyon
        WHERE id = NEW.rezervasyon_id
          AND durum IN ('beklemede', 'onaylı')
          AND CURDATE() >= giris_tarihi AND CURDATE() < cikis_tarihi
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'HATA: Rezervasyon check-in için uygun değil (iptal/tamamlanmış ya da tarihi gelmemiş).';
    END IF;
END //
-- Check-in'e yalnızca geçerli (beklemede/onaylı) ve tarihi gelmiş rezervasyonlarda izin verir.


DROP TRIGGER IF EXISTS trg_rezervasyon_ekleme_log//
CREATE TRIGGER trg_rezervasyon_ekleme_log
    AFTER INSERT ON Rezervasyon
    FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_turu, eski_deger, yeni_deger, zaman_damgasi)
    VALUES (
               'Rezervasyon',
               'INSERT',
               NULL,
               CONCAT('ID: ', NEW.id, ' | Misafir: ', NEW.misafir_id, ' | Oda: ', NEW.oda_id,
                      ' | ', NEW.giris_tarihi, ' - ', NEW.cikis_tarihi, ' | Durum: ', NEW.durum),
               NOW()
           );
END //
-- Yeni rezervasyonları IslemLog'a yazar. AFTER INSERT olduğu için çakışma/kapasite trigger'ı engellerse buraya hiç gelinmez.
-- Rezervasyon ve ödeme kayıtları silinmiyor (iptal = durum güncellemesi), bu yüzden DELETE için ayrı log trigger'ı yok.


DELIMITER ;