package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Personel;
import java.util.List;
import java.util.Optional;

@Repository // Personel tablosu için veritabanı erişim katmanıdır.
public interface PersonelRepository extends JpaRepository<Personel, Integer> {

    Optional<Personel> findByKullanici_Id(Integer kullaniciId);//Giriş yapan Kullanici id sine göre bağlı Personel profilini getirir

    List<Personel> findByGorev(String gorev);//unvana göre personelleri filtreler örn Temizlik Görevlisi , Kıdemli Resepsiyonist
}