package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Olanak;
import java.util.Optional;

@Repository //Olanak tablosu (Wi-Fi, Jakuzi, Sauna vb.) için veri tabanı erişim katmanı
public interface OlanakRepository extends JpaRepository<Olanak, Integer> {

    Optional<Olanak> findByAd(String ad);//olanak adına göre arama yapar 

    boolean existsByAd(String ad);//aynı isimde bir olanak sistemde zaten tanımlımı kontrol eder
}