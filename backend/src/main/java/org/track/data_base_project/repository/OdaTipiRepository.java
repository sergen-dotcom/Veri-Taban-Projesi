package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.OdaTipi;
import java.util.List;
import java.util.Optional;

@Repository //OdaTipi tablosu için veritabanı erişim katmanıdır
public interface OdaTipiRepository extends JpaRepository<OdaTipi, Integer> {

    Optional<OdaTipi> findByAd(String ad);//oda tipi adına göre tekil kayıt getirir örn Standart Oda , Kral Dairesi

    List<OdaTipi> findByKapasiteGreaterThanEqual(Integer kisiSayisi); //girilen kişi sayısını karşılayabilecek kapasitedeki oda tiplerini listeler (kapasite >= kisiSayisi)

}