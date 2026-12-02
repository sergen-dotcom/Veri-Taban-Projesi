package org.track.data_base_project.repository;//Repository paket tanımı

import org.springframework.data.jpa.repository.JpaRepository;//temel JPA veritabanı işlemlerini sağlar
import org.springframework.data.jpa.repository.Query;//özel SQL sorgularını yazabilmek için kullanıyoruz
import org.springframework.data.repository.query.Param;//sorgu içindeki parametreleri metodlarla eşler
import org.springframework.stereotype.Repository;//bu sınıfın bir veritabanı erişim katmanı olduğunu Spring'e bildirir
import org.track.data_base_project.entity.Kampanya;//veri tabanı tablosunu temsil eden Kampanya varlık sınıfıdır
import java.time.LocalDate;//tarih karşılaştırmaları (başlangıç ve bitiş tarihi) için kullanılır
import java.util.Optional;//Kampanya kodu bulunamazsa güvenli dönüş

@Repository//kampanya tablosu üzerinden veri tabanı sorgularını çalıştıran repositorydir.
public interface KampanyaRepository extends JpaRepository<Kampanya, Integer> {
    Optional<Kampanya>findByKod(String kod);//kod üzerinden sana kampanyayı getirir.

    //tarihi geçmemiş ve hala aktif olan kampanyaları bulur
    @Query("SELECT k FROM Kampanya k WHERE k.kod= :kod AND :bugun BETWEEN k.baslangicTarihi AND k.bitisTarihi AND k.kullanimSayisi < k.kullanimLimiti")
    Optional<Kampanya>findGecerliKampanya(@Param("kod")String kod , @Param("bugun")LocalDate bugun);
}
