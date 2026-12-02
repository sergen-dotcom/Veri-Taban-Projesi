package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;//temel veritabanı işlemlerini örneğin kaydetme, silme , bulma vb. hazır sunar
import org.springframework.stereotype.Repository;//bu sınıfın bir veritabanı erişim katmanı (Repository) olduğunu Spring'e bildirir.
import org.track.data_base_project.entity.EkHizmet;//veri tabanındaki EkHizmet tablosunu temsil eden varlıktır
import java.util.Optional;//kayıt bulunamadığında NullPointerException hatasını önler

@Repository //EkHizmet tablosu Minibar, Kahvaltı vb. için repository arayüzüdür.
public interface EkHizmetRepository extends JpaRepository<EkHizmet, Integer> {

    Optional<EkHizmet> findByHizmetAdi(String hizmetAdi);//hizmet adına göre arama yapar.
}