package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;//temel veritabanı işlemlerini örneğin kaydetme, silme , bulma vb. hazır sunar
import org.springframework.stereotype.Repository;//bu sınıfın bir veritabanı erişim katmanı (Repository) olduğunu Spring'e bildirir
import org.track.data_base_project.entity.HizmetEnvanter;//veri tabanı tablosunu temsil eden HizmetEnvanter varlık sınıfını içe aktarır
import java.util.List;//kritik stoktaki ürün listesini döndürmek

@Repository //HizmetEnvanter tablosu için repository arayüzüdür
public interface HizmetEnvanterRepository extends JpaRepository<HizmetEnvanter, Integer> {

    List<HizmetEnvanter> findByStokMiktariLessThanEqual(Integer esikDeger);//stoğu kritik seviyenin altına düşen fiziksel ürünleri listeler 
}