package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Oda;//veri tabanı tablosunu temsil eden Oda varlık sınıfını içe aktarır.
import java.util.List;//veri tabanı sorgularından birden fazla Oda kaydını liste halinde tutabilmek için List kullandık.
import java.util.Optional;

@Repository//oda tablosu üzerinden veritabanı işlemlerini yürüten reposityorydir
public interface OdaRepository extends JpaRepository<Oda, Integer> {

    Optional<Oda> findByOdaNo(String odaNo);//oda numarasına göre tek oda getirir örneğin 101

    List<Oda> findByDurum(Oda.Durum durum);//odanın durumuna göre listeler bos , dolu , temizlikte vb.

    List<Oda> findByOdaTipi_Id(Integer odaTipiId);//belirli bir oda tipindeki tüm odaları getirir

    List<Oda> findByOdaTipi_IdAndDurum(Integer odaTipiId, Oda.Durum durum);//hem oda tipi hem de durumu tutan odaları listeler (örn: boş standart odalar)
}