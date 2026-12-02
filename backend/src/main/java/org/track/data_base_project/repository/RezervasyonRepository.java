package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Rezervasyon;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Integer> {
    List<Rezervasyon> findByMisafir_Id(Integer misafirId);//belirli bir misafirin tüm rezervasyonlarını getirir

    List<Rezervasyon> findByOda_Id(Integer odaId);//belirli bir odanın rezervasyon geçmişini getirir

    List<Rezervasyon> findByDurum(Rezervasyon.Durum durum);//duruma göre filtreleme beklemede , onaylı vb.

    List<Rezervasyon> findByGirisTarihiAndDurum(LocalDate girisTarihi, Rezervasyon.Durum durum);//bugün giriş yapacak onaylı rezervasyonlar

    // belirli tarih aralığında seçilen oda için çakışan aktif rezervasyon var mı kontrolü
    @Query("SELECT r FROM Rezervasyon r WHERE r.oda.id = :odaId " +//sadece seçilen odaya ait kayıtları seç
           "AND r.durum IN ('beklemede', 'onaylı') " +//iptal edilmemiş, aktif rezervasyonları filtrele
           "AND r.girisTarihi < :cikisTarihi AND r.cikisTarihi > :girisTarihi")//iki tarih aralığının kesişip kesişmediğini kontrol et
    List<Rezervasyon> findCakisanRezervasyonlar(
            @Param("odaId") Integer odaId,
            @Param("girisTarihi") LocalDate girisTarihi,
            @Param("cikisTarihi") LocalDate cikisTarihi
    );
}