package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Misafir;
import java.util.List;//Misafir listesini dödürür
import java.util.Optional;

@Repository //Misafir tablosu için veri tabanı erişim katmanıdır.
public interface MisafirRepository extends JpaRepository<Misafir, Integer> {

    Optional<Misafir> findByKullanici_Id(Integer kullaniciId);//giriş yapan Kullanici ID sine göre bağlı misafir profilini getirir

    Optional<Misafir> findByTcPasaport(String tcPasaport);//TC Kimlik veya Pasaport numarasına göre misafir sorgular

    List<Misafir> findAllByOrderByToplamPuanDesc();//sadakat sıralaması için misafirleri toplam puanına göre büyükten küçüğe göre listeler
}