package org.track.data_base_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.track.data_base_project.entity.Konaklama;
import java.util.Optional;
import java.util.List;

@Repository 
public interface KonaklamaRepository extends JpaRepository<Konaklama , Integer> {
    Optional<Konaklama>findByRezervasyon_Id(Integer rezervasyonId);//rezervasyon ıdsine göre 1-1 konaklama kaydını getirir

    List<Konaklama>findByGercekCikisIsNull();//otelde hala konaklayan misafirleri listeler
}
